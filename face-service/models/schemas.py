from pydantic import BaseModel
from typing import Optional


class FaceRegisterRequest(BaseModel):
    """人脸注册请求"""
    member_id: str
    image_base64: str


class FaceDetectRequest(BaseModel):
    """人脸检测请求"""
    image_base64: str


class FaceCompareRequest(BaseModel):
    """人脸比对请求"""
    face_id_1: str
    face_id_2: str


class FaceSearchRequest(BaseModel):
    """人脸搜索请求 (1:N)"""
    image_base64: str


class FaceResponse(BaseModel):
    """通用人脸操作响应"""
    success: bool
    message: str
    data: Optional[dict] = None


class FaceDetectResult(BaseModel):
    """人脸检测结果"""
    face_count: int
    faces: list[dict]


class FaceCompareResult(BaseModel):
    """人脸比对结果"""
    is_match: bool
    confidence: float
    face_id_1: str
    face_id_2: str
