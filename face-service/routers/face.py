"""
人脸识别 API 路由
"""
from fastapi import APIRouter, HTTPException

from models.schemas import (
    FaceCompareRequest,
    FaceDetectRequest,
    FaceRegisterRequest,
    FaceSearchRequest,
    FaceResponse,
)
from services.two_stage_engine import two_stage_engine

router = APIRouter(prefix="/face", tags=["人脸识别"])


@router.get("/engine")
async def engine_info():
    """获取当前识别引擎信息"""
    return two_stage_engine.get_pipeline_info()


@router.post("/detect", response_model=FaceResponse)
async def detect_faces(req: FaceDetectRequest):
    """检测图片中的人脸"""
    try:
        result = two_stage_engine.detect_faces(req.image_base64)
        return FaceResponse(success=True, message="检测完成", data=result)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/register", response_model=FaceResponse)
async def register_face(req: FaceRegisterRequest):
    """注册人脸"""
    try:
        result = two_stage_engine.register_face(req.image_base64, req.member_id)
        return FaceResponse(
            success=result["success"],
            message=result["message"],
            data=result["data"],
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/compare", response_model=FaceResponse)
async def compare_faces(req: FaceCompareRequest):
    """比对两张人脸"""
    try:
        result = two_stage_engine.compare_faces(req.face_id_1, req.face_id_2)
        return FaceResponse(
            success=result["success"],
            message=result["message"],
            data=result["data"],
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/verify", response_model=FaceResponse)
async def verify_face(req: FaceRegisterRequest):
    """
    验证人脸 (签到场景)
    传入 member_id 和现场抓拍图片，与已注册的人脸比对
    """
    try:
        # 查找该会员已注册的人脸ID（与 engine 使用同一持久化目录）
        all_ids = two_stage_engine._load_all_face_ids()
        face_id = None
        for fid in all_ids:
            data = two_stage_engine._load_encoding(fid)
            if data and data.get("member_id") == req.member_id:
                face_id = fid
                break

        if face_id is None:
            return FaceResponse(
                success=False,
                message="该会员未注册人脸，请先注册",
                data=None,
            )

        is_match, confidence, detail = two_stage_engine.verify_face(req.image_base64, face_id)
        return FaceResponse(
            success=is_match,
            message="验证通过" if is_match else "验证失败，人脸不匹配",
            data={
                "is_match": is_match,
                "confidence": confidence,
                "detail": detail,
            },
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/search", response_model=FaceResponse)
async def search_face(req: FaceSearchRequest):
    """1:N 人脸搜索 - 在所有已注册人脸中搜索最佳匹配"""
    try:
        result = two_stage_engine.search_face(req.image_base64)
        return FaceResponse(
            success=result["success"],
            message=result["message"],
            data=result["data"],
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@router.delete("/{face_id}", response_model=FaceResponse)
async def delete_face(face_id: str):
    """删除注册的人脸"""
    try:
        two_stage_engine.delete_face(face_id)
        return FaceResponse(success=True, message="人脸已删除", data={"face_id": face_id})
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
