"""
人脸识别引擎 - 多引擎动态切换
Tier 1: FaceMind (InsightFace RetinaFace + ArcFace) 精度最高
Tier 2: DeepFace (Facenet512 + ArcFace + SFace 自动降级) 精度较高
Tier 3: Simulation 模拟模式
"""
import base64
import json
import os
import uuid
from io import BytesIO
from typing import Optional

import numpy as np
from PIL import Image

import config


class FaceEngine:
    """多引擎人脸识别，自动选择最佳可用引擎"""

    FACE_THRESHOLD = 0.5   # 人脸检测阈值
    COSINE_THRESHOLD = 0.45  # 余弦距离阈值

    def __init__(self):
        self._known_faces: dict[str, tuple] = {}  # face_id -> (embedding, engine_name)
        self._engine = None       # 'facemind' | 'deepface' | 'sim'
        self._ready = False
        self._init_engine()

    def _init_engine(self):
        """自动检测并加载最佳可用引擎"""
        # Tier 1: FaceMind (InsightFace ArcFace)
        try:
            from facemind.recognizer import facemind_recognizer
            if facemind_recognizer.load():
                self._engine = 'facemind'
                self._ready = True
                print("[INFO] FaceEngine: 使用 FaceMind (ArcFace) 引擎 - 精度最高")
                return
        except Exception as e:
            print(f"[INFO] FaceMind 不可用: {e}")

        # Tier 2: DeepFace SFace
        try:
            from deepface import DeepFace
            DeepFace.represent
            self._engine = 'deepface'
            self._ready = True
            print("[INFO] FaceEngine: 使用 DeepFace (SFace) 引擎 - 精度中等")
            return
        except Exception as e:
            print(f"[INFO] DeepFace 不可用: {e}")

        # Tier 3: 模拟模式
        self._engine = 'sim'
        self._ready = False
        print("[INFO] FaceEngine: 使用模拟模式 - 仅演示用")

    @property
    def engine_name(self) -> str:
        return self._engine

    @property
    def engine_ready(self) -> bool:
        return self._ready

    # ========== 图像解码 ==========

    def _decode_image(self, image_base64: str):
        if image_base64.startswith("data:image"):
            image_base64 = image_base64.split(",", 1)[1]
        missing_padding = len(image_base64) % 4
        if missing_padding:
            image_base64 += "=" * (4 - missing_padding)
        image_data = base64.b64decode(image_base64)
        image = Image.open(BytesIO(image_data))
        if image.mode != "RGB":
            image = image.convert("RGB")
        img = np.array(image)
        # 大图缩小
        h, w = img.shape[:2]
        if max(h, w) > 800:
            scale = 800.0 / max(h, w)
            img = np.array(Image.fromarray(img).resize((int(w * scale), int(h * scale))))
        return img

    # ========== 特征提取 ==========

    def _extract_facemind(self, img) -> Optional[list]:
        from facemind.recognizer import facemind_recognizer
        emb = facemind_recognizer.get_embedding(img)
        return emb.tolist() if emb is not None else None

    def _extract_deepface(self, img) -> Optional[list]:
        from deepface import DeepFace
        # Facenet512: 512维, 精度远高于SFace
        # 回退顺序: Facenet512 → ArcFace → SFace
        models = ['Facenet512', 'ArcFace', 'SFace']
        detectors = ['mediapipe', 'opencv', 'mtcnn']
        for model in models:
            for detector in detectors:
                try:
                    embeddings = DeepFace.represent(
                        img, model_name=model,
                        detector_backend=detector,
                        enforce_detection=False, align=True
                    )
                    if embeddings and len(embeddings) > 0 and "embedding" in embeddings[0]:
                        emb = embeddings[0]["embedding"]
                        print(f"[INFO] DeepFace: {model} + {detector} OK, dim={len(emb)}")
                        return emb
                except Exception:
                    continue
        return None

    def _extract_embedding(self, img) -> Optional[list]:
        if self._engine == 'facemind':
            return self._extract_facemind(img)
        elif self._engine == 'deepface':
            return self._extract_deepface(img)
        return None

    # ========== 距离计算 ==========

    @staticmethod
    def _cosine_distance(a: list, b: list) -> float:
        a, b = np.array(a), np.array(b)
        dot = np.dot(a, b)
        na, nb = np.linalg.norm(a), np.linalg.norm(b)
        if na == 0 or nb == 0:
            return 2.0
        return 1.0 - float(dot / (na * nb))

    # ========== 对外 API ==========

    def detect_faces(self, image_base64: str) -> dict:
        img = self._decode_image(image_base64)
        if self._engine == 'facemind':
            from facemind.recognizer import facemind_recognizer
            faces = facemind_recognizer.detect(img)
            return {"face_count": len(faces), "faces": faces}
        if self._engine == 'deepface':
            try:
                from deepface.commons.functions import extract_faces
                faces = extract_faces(img, detector_backend='opencv', enforce_detection=False)
                result = []
                for i, f in enumerate(faces):
                    h, w = f.shape[:2]
                    result.append({"index": i, "location": {"top": 0, "right": w, "bottom": h, "left": 0}, "width": w, "height": h})
                return {"face_count": len(result), "faces": result}
            except Exception:
                pass
        return {"face_count": 0, "faces": []}

    def register_face(self, image_base64: str, member_id: str) -> dict:
        img = self._decode_image(image_base64)

        if self._engine == 'sim':
            return self._register_sim(member_id)

        embedding = self._extract_embedding(img)
        if embedding is None:
            return {"success": False, "message": "未检测到人脸，请确保光线充足、面部正对摄像头", "data": None}

        face_id = f"face_{member_id}_{uuid.uuid4().hex[:8]}"
        self._known_faces[face_id] = (embedding, self._engine)
        self._save_encoding(face_id, embedding)

        return {"success": True, "message": f"人脸注册成功 [{self._engine}]",
                "data": {"face_id": face_id, "member_id": member_id, "encoding_dim": len(embedding), "engine": self._engine}}

    def search_face(self, image_base64: str) -> dict:
        img = self._decode_image(image_base64)

        if self._engine == 'sim':
            return self._search_sim()

        embedding = self._extract_embedding(img)
        if embedding is None:
            return {"success": False, "message": "未检测到人脸，请正对摄像头", "data": None}

        all_ids = self._load_all_face_ids()
        if not all_ids:
            return {"success": False, "message": "系统中没有人脸数据，请先注册", "data": None}

        best_id, best_dist = None, float("inf")
        for fid in all_ids:
            stored = self._load_encoding(fid)
            if stored is None:
                continue
            d = self._cosine_distance(embedding, stored)
            if d < best_dist:
                best_dist, best_id = d, fid

        if best_id is None or best_dist > self.COSINE_THRESHOLD:
            return {"success": False, "message": f"未找到匹配的人脸 (最佳距离: {best_dist:.3f})", "data": None}

        parts = best_id.split("_")
        member_id = parts[1] if len(parts) >= 2 else "unknown"
        conf = 1.0 - min(best_dist / (self.COSINE_THRESHOLD * 2), 1.0)

        return {"success": True, "message": "匹配成功",
                "data": {"face_id": best_id, "member_id": member_id,
                         "confidence": round(max(conf, 0.01), 4), "distance": round(best_dist, 4),
                         "engine": self._engine}}

    def verify_face(self, image_base64: str, stored_face_id: str):
        img = self._decode_image(image_base64)
        stored = self._load_encoding(stored_face_id)
        if stored is None:
            return False, 0.0, None
        embedding = self._extract_embedding(img)
        if embedding is None:
            return False, 0.0, None
        d = self._cosine_distance(embedding, stored)
        match = d <= self.COSINE_THRESHOLD
        conf = 1.0 - min(d / (self.COSINE_THRESHOLD * 2), 1.0)
        return match, round(max(conf, 0.01), 4), {"distance": round(d, 4)}

    def compare_faces(self, fid1: str, fid2: str) -> dict:
        e1, e2 = self._load_encoding(fid1), self._load_encoding(fid2)
        if e1 is None or e2 is None:
            return {"success": False, "message": "人脸ID不存在", "data": None}
        d = self._cosine_distance(e1, e2)
        return {"success": True, "message": "比对完成",
                "data": {"is_match": d <= self.COSINE_THRESHOLD, "confidence": round(1.0 - d / 2, 4),
                         "distance": round(d, 4)}}

    def delete_face(self, face_id: str) -> bool:
        self._known_faces.pop(face_id, None)
        path = self._get_encoding_path(face_id)
        if os.path.exists(path):
            os.remove(path)
        return True

    def get_engine_info(self) -> dict:
        return {"engine": self._engine, "ready": self._ready,
                "description": {"facemind": "InsightFace RetinaFace + ArcFace (精度最高)",
                                "deepface": "DeepFace Facenet512/ArcFace/SFace 自动降级 (精度较高)",
                                "sim": "模拟模式 (仅演示)"}.get(self._engine, "未知")}

    # ========== 模拟模式 ==========

    def _register_sim(self, member_id: str) -> dict:
        face_id = f"face_{member_id}_{uuid.uuid4().hex[:8]}"
        encoding = [float(i) / 128.0 for i in range(128)]
        self._known_faces[face_id] = (encoding, 'sim')
        self._save_encoding(face_id, encoding)
        return {"success": True, "message": "人脸注册成功（模拟模式）",
                "data": {"face_id": face_id, "member_id": member_id, "encoding_dim": 128, "engine": "sim"}}

    def _search_sim(self) -> dict:
        all_ids = self._load_all_face_ids()
        if not all_ids:
            return {"success": False, "message": "系统中没有人脸数据", "data": None}
        import random
        best_id = random.choice(all_ids)
        parts = best_id.split("_")
        mid = parts[1] if len(parts) >= 2 else "unknown"
        return {"success": True, "message": "匹配成功（模拟模式）",
                "data": {"face_id": best_id, "member_id": mid, "confidence": 0.85, "engine": "sim"}}

    # ========== 持久化 ==========

    def _get_encoding_path(self, face_id: str) -> str:
        d = os.path.join(config.UPLOAD_DIR, "encodings")
        os.makedirs(d, exist_ok=True)
        return os.path.join(d, f"{face_id}.json")

    def _save_encoding(self, face_id: str, encoding: list):
        with open(self._get_encoding_path(face_id), "w") as f:
            json.dump({"face_id": face_id, "encoding": encoding}, f)

    def _load_encoding(self, face_id: str) -> Optional[list]:
        if face_id in self._known_faces:
            return self._known_faces[face_id][0]
        path = self._get_encoding_path(face_id)
        if not os.path.exists(path):
            return None
        with open(path, "r") as f:
            data = json.load(f)
        self._known_faces[face_id] = (data["encoding"], 'unknown')
        return data["encoding"]

    def _load_all_face_ids(self) -> list:
        ids = list(self._known_faces.keys())
        d = os.path.join(config.UPLOAD_DIR, "encodings")
        if os.path.exists(d):
            for fname in os.listdir(d):
                if fname.endswith(".json"):
                    fid = fname.replace(".json", "")
                    if fid not in ids:
                        ids.append(fid)
        return ids


face_engine = FaceEngine()
