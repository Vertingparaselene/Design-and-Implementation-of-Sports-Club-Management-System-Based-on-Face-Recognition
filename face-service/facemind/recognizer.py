"""
FaceMind 人脸识别器
基于 InsightFace ArcFace (RetinaFace检测 + ArcFace识别)
对应开源项目: https://github.com/Justin-ljw/FaceMind
"""
import os
from typing import Optional

import numpy as np


class FaceMindRecognizer:
    """FaceMind ArcFace 识别器，精度最高"""

    def __init__(self):
        self._detector = None
        self._recognizer = None
        self._ready = False

    @property
    def ready(self) -> bool:
        return self._ready

    def load(self) -> bool:
        """加载 FaceMind 模型 (RetinaFace + ArcFace)"""
        try:
            import insightface

            # 人脸检测: RetinaFace
            self._detector = insightface.model_zoo.get_model(
                'retinaface_r50_v1'
            )
            self._detector.prepare(ctx_id=-1)  # CPU

            # 人脸识别: ArcFace
            self._recognizer = insightface.model_zoo.get_model(
                'arcface_r100_v1'
            )
            self._recognizer.prepare(ctx_id=-1)  # CPU

            self._ready = True
            print("[INFO] FaceMind (RetinaFace + ArcFace) 加载成功")
            return True
        except Exception as e:
            print(f"[WARN] FaceMind 加载失败: {e}")
            self._ready = False
            return False

    def detect(self, img: np.ndarray) -> list:
        """检测人脸，返回 bbox + landmarks"""
        if not self._ready:
            return []
        try:
            bboxes, landmarks = self._detector.detect(img, threshold=0.5)
            if bboxes is None or len(bboxes) == 0:
                return []
            results = []
            for i, bbox in enumerate(bboxes):
                x1, y1, x2, y2, score = bbox
                results.append({
                    "bbox": [int(x1), int(y1), int(x2), int(y2)],
                    "score": float(score),
                    "landmarks": landmarks[i].tolist() if landmarks is not None else None
                })
            return results
        except Exception as e:
            print(f"[WARN] FaceMind 检测失败: {e}")
            return []

    def get_embedding(self, img: np.ndarray) -> Optional[np.ndarray]:
        """提取 ArcFace 512维特征向量"""
        if not self._ready:
            return None
        try:
            faces = self.detect(img)
            if not faces:
                return None
            # 取检测到的第一张人脸
            bbox = faces[0]["bbox"]
            embedding = self._recognizer.get(img, bbox)
            return embedding
        except Exception as e:
            print(f"[WARN] FaceMind 特征提取失败: {e}")
            return None

    @staticmethod
    def cosine_distance(a, b) -> float:
        """余弦距离 (0=完全相同, 2=完全相反)"""
        a, b = np.array(a), np.array(b)
        dot = np.dot(a, b)
        norm_a, norm_b = np.linalg.norm(a), np.linalg.norm(b)
        if norm_a == 0 or norm_b == 0:
            return 2.0
        return 1.0 - float(dot / (norm_a * norm_b))


# 全局单例
facemind_recognizer = FaceMindRecognizer()
