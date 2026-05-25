"""
facemind 开源项目接口封装 (预留)
=================================
facemind 是一个开源的人脸识别项目，提供:
- 人脸检测与关键点定位
- 人脸质量评估
- 活体检测
- 人脸搜索与比对

当前为预留接口，后续对接 facemind 时取消注释即可使用。

facemind GitHub: 待补充
"""
from typing import Optional

import httpx

import config


class FacemindClient:
    """facemind API 客户端 (预留)"""

    def __init__(self):
        self.base_url = config.FACEMIND_API_URL
        self.api_key = config.FACEMIND_API_KEY
        self.enabled = config.FACEMIND_ENABLED

    async def detect(self, image_base64: str) -> dict:
        """人脸检测 - facemind 接口"""
        if not self.enabled:
            return {"error": "facemind 未启用"}
        # TODO: 对接 facemind /api/v1/detect
        raise NotImplementedError("facemind 接口待对接")

    async def register(self, image_base64: str, person_id: str) -> dict:
        """人脸注册 - facemind 接口"""
        if not self.enabled:
            return {"error": "facemind 未启用"}
        # TODO: 对接 facemind /api/v1/faces/register
        raise NotImplementedError("facemind 接口待对接")

    async def search(self, image_base64: str, top_k: int = 5) -> dict:
        """人脸搜索 - facemind 接口"""
        if not self.enabled:
            return {"error": "facemind 未启用"}
        # TODO: 对接 facemind /api/v1/faces/search
        raise NotImplementedError("facemind 接口待对接")

    async def delete(self, face_id: str) -> dict:
        """删除人脸 - facemind 接口"""
        if not self.enabled:
            return {"error": "facemind 未启用"}
        # TODO: 对接 facemind /api/v1/faces/{face_id}
        raise NotImplementedError("facemind 接口待对接")

    async def liveness_check(self, image_base64: str) -> dict:
        """活体检测 - facemind 接口"""
        if not self.enabled:
            return {"error": "facemind 未启用"}
        # TODO: 对接 facemind /api/v1/liveness
        raise NotImplementedError("facemind 接口待对接")

    async def quality_check(self, image_base64: str) -> dict:
        """人脸质量评估 - facemind 接口"""
        if not self.enabled:
            return {"error": "facemind 未启用"}
        # TODO: 对接 facemind /api/v1/faces/quality
        raise NotImplementedError("facemind 接口待对接")


# 全局单例
facemind_client = FacemindClient()
