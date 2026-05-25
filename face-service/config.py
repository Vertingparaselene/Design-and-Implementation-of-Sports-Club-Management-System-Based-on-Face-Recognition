import os

# 人脸识别配置
FACE_RECOGNITION_MODEL = "hog"          # hog / cnn
FACE_TOLERANCE = 0.5                     # 人脸比对容差 (0-1, 越小越严格)
FACE_QUALITY_THRESHOLD = 0.6             # 人脸质量最低阈值

# facemind 接口预留配置
FACEMIND_ENABLED = os.getenv("FACEMIND_ENABLED", "false").lower() == "true"
FACEMIND_API_URL = os.getenv("FACEMIND_API_URL", "http://localhost:9000")
FACEMIND_API_KEY = os.getenv("FACEMIND_API_KEY", "")

# 图片存储
UPLOAD_DIR = os.path.join(os.path.dirname(__file__), "uploads")
MAX_IMAGE_SIZE = 10 * 1024 * 1024        # 10MB

# 服务配置
HOST = os.getenv("FACE_SERVICE_HOST", "0.0.0.0")
PORT = int(os.getenv("FACE_SERVICE_PORT", "8000"))
