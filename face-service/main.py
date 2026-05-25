"""
人脸识别服务 - FastAPI 主入口
=============================
提供人脸检测、注册、比对、验证等 RESTful API
预留 facemind 开源项目接口
"""
import io
import os
import sys
from contextlib import asynccontextmanager

# Windows 强制 UTF-8，解决 GBK 编码错误
if sys.platform == 'win32':
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
    sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8', errors='replace')

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

import config
from routers import face


@asynccontextmanager
async def lifespan(app: FastAPI):
    """服务启动/关闭时的生命周期管理"""
    os.makedirs(config.UPLOAD_DIR, exist_ok=True)
    os.makedirs(os.path.join(config.UPLOAD_DIR, "encodings"), exist_ok=True)
    print(f"[INFO] 人脸识别服务启动 - {config.HOST}:{config.PORT}")
    print(f"[INFO] facemind 集成状态: {'已启用' if config.FACEMIND_ENABLED else '未启用 (使用face_recognition)'}")
    yield
    print("[INFO] 人脸识别服务关闭")


app = FastAPI(
    title="Sports Club Face Recognition Service",
    description="运动俱乐部管理系统 - 人脸识别服务，基于 face_recognition，预留 facemind 接口",
    version="1.0.0",
    lifespan=lifespan,
)

# CORS 配置（允许 Spring Boot 后端调用）
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 注册路由
app.include_router(face.router)


@app.get("/")
async def root():
    return {
        "service": "Sports Club Face Recognition",
        "version": "1.0.0",
        "facemind_enabled": config.FACEMIND_ENABLED,
    }


@app.get("/health")
async def health_check():
    return {"status": "ok"}


if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host=config.HOST, port=config.PORT, reload=True)
