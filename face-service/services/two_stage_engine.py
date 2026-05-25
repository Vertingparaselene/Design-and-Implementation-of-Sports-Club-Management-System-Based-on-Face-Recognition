"""
两级人脸识别流水线 (Two-Stage Face Recognition Pipeline)
=========================================================
创新点: 基于特征空间映射的轻量级-高精度两级人脸识别流水线

Stage 1 (Fast):   dlib HOG 128维 → 线性映射 → SFace 128维空间 → 快速比对
                  若无dlib模型, 回退到 SFace 快速比对
Stage 2 (Accurate): SFace/Facenet512 全精度验证
                  Stage 1 置信度不足时自动触发

适用场景: 极少量注册样本(2~3人), 小型封闭群体验证
特点: Stage 1 快速通过简单人脸(正脸、光照佳),
      Stage 2 兜底复杂情况, 兼顾实时性与鲁棒性
"""
import base64
import json
import os
import uuid
from io import BytesIO
from typing import Optional, Tuple

import numpy as np
from PIL import Image

import config


class TwoStageEngine:
    """
    两级流水线:
      Stage 1: dlib → 线性映射 → SFace空间 (快, ~50ms)
      Stage 2: SFace/Facenet512 全精度 (准, ~500ms)
    """

    # Stage 1 阈值: 余弦距离 < 0.35 视为可靠, 跳过 Stage 2
    STAGE1_THRESHOLD = 0.35
    # Stage 2 阈值: 最终判定
    STAGE2_THRESHOLD = 0.40

    def __init__(self):
        self._known_faces: dict[str, dict] = {}
        # face_id → {
        #   "dlib_enc": list (128),
        #   "sface_enc": list (128) or None,
        #   "fnet512_enc": list (512) or None,
        #   "member_id": str
        # }
        self._mapping_matrix: Optional[np.ndarray] = None  # W: dlib→sface
        self._dlib_available = False
        self._dlib_detector = None
        self._dlib_recognizer = None
        self._init_dlib()

    # ========== 初始化 ==========

    def _init_dlib(self):
        """尝试加载 dlib 模型"""
        try:
            import dlib
            model_path = os.path.expanduser('~/.dlib/dlib_face_recognition_resnet_model_v1.dat')
            self._dlib_detector = dlib.get_frontal_face_detector()
            if os.path.exists(model_path) and os.path.getsize(model_path) > 1000000:
                self._dlib_recognizer = dlib.face_recognition_model_v1(model_path)
                self._dlib_available = True
                print("[INFO] TwoStage: dlib 模型加载成功, Stage 1 启用线性映射")
            else:
                print(f"[INFO] TwoStage: dlib 模型未找到 ({model_path}), Stage 1 使用 SFace 替代")
        except Exception as e:
            print(f"[INFO] TwoStage: dlib 不可用 ({e}), Stage 1 使用 SFace 替代")

    @property
    def pipeline_mode(self) -> str:
        if self._dlib_available:
            return "dlib→SFace Mapping (完整创新流水线)"
        return "SFace→Facenet512 (降级两级流水线)"

    # ========== 特征空间映射学习 ==========

    def learn_mapping(self):
        """
        学习 dlib→SFace 线性映射矩阵 W
        W = argmin ||X_dlib · W - X_sface||² + λ||W||²
        使用 Ridge Regression (L2正则化)
        """
        dlib_vecs = []
        sface_vecs = []

        for fid, data in self._known_faces.items():
            if data.get("dlib_enc") and data.get("sface_enc"):
                dlib_vecs.append(data["dlib_enc"])
                sface_vecs.append(data["sface_enc"])

        if len(dlib_vecs) < 2:
            print(f"[INFO] TwoStage: 样本不足({len(dlib_vecs)}), 保持 dlib 直比")
            self._mapping_matrix = None
            return

        X = np.array(dlib_vecs)  # (n, 128)
        Y = np.array(sface_vecs)  # (n, 128)

        # Ridge Regression: W = (X^T X + λI)^(-1) X^T Y
        lam = 0.1
        n_features = X.shape[1]
        W = np.linalg.solve(X.T @ X + lam * np.eye(n_features), X.T @ Y)
        self._mapping_matrix = W

        # 评估映射质量
        Y_pred = X @ W
        errors = np.linalg.norm(Y - Y_pred, axis=1)
        print(f"[INFO] TwoStage: 映射学习完成, 样本数={len(dlib_vecs)}, "
              f"平均映射误差={np.mean(errors):.4f}")

    # ========== 图像处理 ==========

    def _decode_image(self, image_base64: str) -> np.ndarray:
        if image_base64.startswith("data:image"):
            image_base64 = image_base64.split(",", 1)[1]
        p = len(image_base64) % 4
        if p:
            image_base64 += "=" * (4 - p)
        img = Image.open(BytesIO(base64.b64decode(image_base64)))
        if img.mode != "RGB":
            img = img.convert("RGB")
        arr = np.array(img)
        h, w = arr.shape[:2]
        if max(h, w) > 800:
            s = 800.0 / max(h, w)
            arr = np.array(Image.fromarray(arr).resize((int(w * s), int(h * s))))
        return arr

    # ========== 特征提取 ==========

    def _extract_dlib(self, img: np.ndarray) -> Optional[list]:
        """dlib HOG 人脸检测 + ResNet 128维编码"""
        if not self._dlib_available:
            return None
        try:
            faces = self._dlib_detector(img, 1)
            if len(faces) == 0:
                return None
            # 取最大人脸
            face = max(faces, key=lambda r: r.width() * r.height())
            shape = self._dlib_recognizer.shape_predictor_5_predictor  # not needed
            # dlib face_recognition_model_v1 直接接受 image + rectangle
            encoding = np.array(self._dlib_recognizer.compute_face_descriptor(img, face))
            return encoding.tolist()
        except Exception as e:
            print(f"[WARN] dlib提取失败: {e}")
            return None

    def _extract_deepface(self, img: np.ndarray, model_name: str = "SFace") -> Optional[list]:
        """DeepFace 特征提取 (SFace 128维 / Facenet512 512维)"""
        try:
            from deepface import DeepFace
            for detector in ['mediapipe', 'opencv']:
                try:
                    embeddings = DeepFace.represent(
                        img, model_name=model_name,
                        detector_backend=detector,
                        enforce_detection=False, align=True
                    )
                    if embeddings and len(embeddings) > 0 and "embedding" in embeddings[0]:
                        return embeddings[0]["embedding"]
                except Exception:
                    continue
        except Exception as e:
            print(f"[WARN] DeepFace.{model_name} 失败: {e}")
        return None

    # ========== 距离计算 ==========

    @staticmethod
    def _cosine_distance(a, b) -> float:
        a, b = np.array(a), np.array(b)
        dot = np.dot(a, b)
        na, nb = np.linalg.norm(a), np.linalg.norm(b)
        if na == 0 or nb == 0:
            return 2.0
        return 1.0 - float(dot / (na * nb))

    # ========== Stage 1: 快速映射比对 ==========

    def _stage1_match(self, query_enc: np.ndarray) -> Tuple[Optional[str], float]:
        """
        Stage 1: 快速比对
        - 若dlib可用且W已学习: dlib enc → W → SFace空间 → 比对
        - 若dlib可用但W未学习: dlib enc → 直接比对 dlib_enc
        - 若dlib不可用: SFace enc → 直接比对 sface_enc
        返回: (face_id, distance)
        """
        if self._dlib_available and self._mapping_matrix is not None:
            mapped = query_enc @ self._mapping_matrix
            compare_key = "sface_enc"
        elif self._dlib_available:
            # W 未学习，直接用 dlib 特征比对
            mapped = query_enc
            compare_key = "dlib_enc"
        else:
            mapped = query_enc
            compare_key = "sface_enc"

        best_id, best_dist = None, float("inf")
        for fid, data in self._known_faces.items():
            stored = data.get(compare_key)
            if stored is None:
                continue
            d = self._cosine_distance(mapped, stored)
            if d < best_dist:
                best_dist, best_id = d, fid

        return best_id, best_dist

    # ========== Stage 2: 全精度验证 ==========

    def _stage2_match(self, img: np.ndarray) -> Tuple[Optional[str], float]:
        """
        Stage 2: 全精度验证
        依次尝试 Facenet512 → ArcFace → SFace
        """
        for model in ['Facenet512', 'ArcFace', 'SFace']:
            enc = self._extract_deepface(img, model)
            if enc is None:
                continue

            best_id, best_dist = None, float("inf")
            for fid, data in self._known_faces.items():
                stored = data.get("fnet512_enc") or data.get("sface_enc")
                if stored is None:
                    continue
                d = self._cosine_distance(enc, stored)
                if d < best_dist:
                    best_dist, best_id = d, fid

            if best_id is not None:
                return best_id, best_dist

        return None, 2.0

    # ========== 对外 API ==========

    def register_face(self, image_base64: str, member_id: str) -> dict:
        """注册人脸: 提取dlib+SFace双重编码 + 更新映射矩阵"""
        img = self._decode_image(image_base64)

        # 提取 dlib 编码
        dlib_enc = self._extract_dlib(img)

        # 提取 SFace 编码
        sface_enc = self._extract_deepface(img, "SFace")

        if sface_enc is None and dlib_enc is None:
            return {"success": False, "message": "未检测到人脸", "data": None}

        # 尝试提取 Facenet512 (Stage 2 用)
        fnet512_enc = self._extract_deepface(img, "Facenet512")

        face_id = f"face_{member_id}_{uuid.uuid4().hex[:8]}"
        self._known_faces[face_id] = {
            "dlib_enc": dlib_enc,
            "sface_enc": sface_enc,
            "fnet512_enc": fnet512_enc,
            "member_id": member_id,
        }
        self._save_encoding(face_id)

        # 重新学习 dlib→SFace 映射矩阵
        if dlib_enc is not None:
            self.learn_mapping()

        dims = []
        if dlib_enc: dims.append(f"dlib={len(dlib_enc)}")
        if sface_enc: dims.append(f"SFace={len(sface_enc)}")
        if fnet512_enc: dims.append(f"F512={len(fnet512_enc)}")

        return {"success": True, "message": f"人脸注册成功 [{', '.join(dims)}]",
                "data": {"face_id": face_id, "member_id": member_id, "pipeline": self.pipeline_mode}}

    def search_face(self, image_base64: str) -> dict:
        """
        两级识别流水线核心
        Stage 1: 快速比对 → 若匹配且置信度高, 直接返回
        Stage 2: 若Stage 1失败/低置信, 启动全精度验证
        """
        img = self._decode_image(image_base64)
        all_ids = self._load_all_face_ids()
        if not all_ids:
            return {"success": False, "message": "系统中没有人脸数据", "data": None}

        # ====== Stage 1: 快速比对 ======
        stage = 1
        query_enc = None

        # dlib 可用时用 dlib; 否则用 SFace
        if self._dlib_available:
            query_enc = self._extract_dlib(img)
            engine_used = "dlib"
        else:
            query_enc = self._extract_deepface(img, "SFace")
            engine_used = "SFace"

        if query_enc is not None:
            best_id, best_dist = self._stage1_match(np.array(query_enc))
            confidence = 1.0 - min(best_dist / (self.STAGE1_THRESHOLD * 2), 1.0)

            if best_id is not None and best_dist <= self.STAGE1_THRESHOLD:
                data = self._known_faces.get(best_id, {})
                return {"success": True, "message": f"Stage 1 命中 [{engine_used}]",
                        "data": {"face_id": best_id,
                                 "member_id": data.get("member_id", "unknown"),
                                 "confidence": round(max(confidence, 0.01), 4),
                                 "distance": round(best_dist, 4),
                                 "stage": 1, "engine": engine_used}}

            # Stage 1 未达阈值, 触发 Stage 2
            if best_id is None:
                print(f"[INFO] Stage 1 [{engine_used}]: 无匹配, 触发 Stage 2")
            else:
                print(f"[INFO] Stage 1 [{engine_used}]: d={best_dist:.4f} > "
                      f"阈值{self.STAGE1_THRESHOLD}, 触发 Stage 2")

        # ====== Stage 2: 全精度验证 ======
        stage = 2
        best_id, best_dist = self._stage2_match(img)

        if best_id is not None and best_dist <= self.STAGE2_THRESHOLD:
            data = self._known_faces.get(best_id, {})
            confidence = 1.0 - min(best_dist / (self.STAGE2_THRESHOLD * 2), 1.0)
            return {"success": True, "message": f"Stage 2 命中 [Facenet512]",
                    "data": {"face_id": best_id,
                             "member_id": data.get("member_id", "unknown"),
                             "confidence": round(max(confidence, 0.01), 4),
                             "distance": round(best_dist, 4),
                             "stage": 2, "engine": "Facenet512"}}

        return {"success": False,
                "message": f"未找到匹配的人脸 (Stage1={engine_used}, Stage2=Facenet512)",
                "data": None}

    def detect_faces(self, image_base64: str) -> dict:
        """人脸检测 (兼容旧接口)"""
        img = self._decode_image(image_base64)
        try:
            from deepface.modules.detection import extract_faces
            faces = extract_faces(img, detector_backend='opencv', enforce_detection=False)
            result = []
            for i, f in enumerate(faces):
                h, w = f.shape[:2]
                result.append({"index": i, "bbox": [0, 0, w, h], "width": w, "height": h})
            return {"face_count": len(result), "faces": result}
        except Exception:
            return {"face_count": 0, "faces": []}

    def compare_faces(self, face_id_1: str, face_id_2: str) -> dict:
        """比对两张已注册人脸"""
        d1, d2 = self._load_encoding(face_id_1), self._load_encoding(face_id_2)
        if d1 is None or d2 is None:
            return {"success": False, "message": "人脸ID不存在", "data": None}
        e1 = d1.get("sface_enc") or d1.get("dlib_enc")
        e2 = d2.get("sface_enc") or d2.get("dlib_enc")
        if e1 is None or e2 is None:
            return {"success": False, "message": "编码数据缺失", "data": None}
        d = self._cosine_distance(e1, e2)
        return {"success": True, "message": "比对完成",
                "data": {"is_match": d <= self.STAGE2_THRESHOLD,
                         "confidence": round(1.0 - d / 2, 4), "distance": round(d, 4)}}

    def verify_face(self, image_base64: str, stored_face_id: str):
        """1:1 验证"""
        img = self._decode_image(image_base64)
        stored = self._load_encoding(stored_face_id)
        if stored is None:
            return False, 0.0, None
        sface_enc = stored.get("sface_enc")
        if sface_enc is None:
            return False, 0.0, None
        query_enc = self._extract_deepface(img, "SFace")
        if query_enc is None:
            return False, 0.0, None
        d = self._cosine_distance(query_enc, sface_enc)
        match = d <= self.STAGE2_THRESHOLD
        conf = 1.0 - min(d / (self.STAGE2_THRESHOLD * 2), 1.0)
        return match, round(max(conf, 0.01), 4), {"distance": round(d, 4)}

    def get_pipeline_info(self) -> dict:
        return {
            "pipeline": self.pipeline_mode,
            "registered_faces": len(self._known_faces),
            "dlib_available": self._dlib_available,
            "mapping_learned": self._mapping_matrix is not None,
            "stage1_threshold": self.STAGE1_THRESHOLD,
            "stage2_threshold": self.STAGE2_THRESHOLD,
        }

    # ========== 持久化 ==========

    def _get_enc_dir(self) -> str:
        d = os.path.join(config.UPLOAD_DIR, "encodings_v2")
        os.makedirs(d, exist_ok=True)
        return d

    def _save_encoding(self, face_id: str):
        data = self._known_faces.get(face_id, {})
        path = os.path.join(self._get_enc_dir(), f"{face_id}.json")
        with open(path, "w") as f:
            json.dump({"face_id": face_id, **data}, f)

    def _load_encoding(self, face_id: str) -> Optional[dict]:
        if face_id in self._known_faces:
            return self._known_faces[face_id]
        path = os.path.join(self._get_enc_dir(), f"{face_id}.json")
        if not os.path.exists(path):
            return None
        with open(path, "r") as f:
            data = json.load(f)
        self._known_faces[face_id] = data
        return data

    def _load_all_face_ids(self) -> list:
        ids = list(self._known_faces.keys())
        d = self._get_enc_dir()
        if os.path.exists(d):
            for fname in os.listdir(d):
                if fname.endswith(".json"):
                    fid = fname.replace(".json", "")
                    if fid not in ids:
                        ids.append(fid)
                        self._load_encoding(fid)
        # 从磁盘恢复后重建映射矩阵
        if self._dlib_available and self._mapping_matrix is None and len(ids) >= 1:
            self.learn_mapping()
        return ids

    def delete_face(self, face_id: str) -> bool:
        self._known_faces.pop(face_id, None)
        path = os.path.join(self._get_enc_dir(), f"{face_id}.json")
        if os.path.exists(path):
            os.remove(path)
        return True


# 全局单例
two_stage_engine = TwoStageEngine()
