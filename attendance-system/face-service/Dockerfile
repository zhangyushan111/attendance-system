FROM python:3.10-slim

WORKDIR /app

# dlib 编译依赖（face_recognition 依赖 dlib）
RUN apt-get update \
    && apt-get install -y --no-install-recommends build-essential cmake libopenblas-dev liblapack-dev \
    && rm -rf /var/lib/apt/lists/*

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY app.py .

EXPOSE 5000

CMD ["python", "app.py"]
