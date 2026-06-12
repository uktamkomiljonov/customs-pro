#!/bin/bash

echo "🚀 Setting up Customs Pro development environment..."

# Check prerequisites
command -v docker >/dev/null 2>&1 || { echo "❌ Docker is required but not installed."; exit 1; }
command -v docker-compose >/dev/null 2>&1 || { echo "❌ Docker Compose is required but not installed."; exit 1; }

# Get local IP
if [[ "$OSTYPE" == "darwin"* ]]; then
    LOCAL_IP=$(ipconfig getifaddr en0)
elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
    LOCAL_IP=$(hostname -I | awk '{print $1}')
else
    echo "⚠️  Could not detect IP automatically. Please set it manually in app/build.gradle.kts"
    LOCAL_IP="192.168.1.47"
fi

echo "📍 Detected local IP: $LOCAL_IP"

# Start backend services
echo "🐳 Starting Docker services..."
cd backend
docker-compose up -d

echo "⏳ Waiting for services to be healthy..."
sleep 30

# Check service health
docker-compose ps

echo "✅ Backend services are running!"
echo ""
echo "📱 Configure Android app with:"
echo "   BASE_URL = \"http://$LOCAL_IP/api/\""
echo ""
echo "🔑 Keycloak Admin:"
echo "   URL: http://$LOCAL_IP/auth"
echo "   User: admin"
echo "   Pass: admin123"
echo ""
echo "💾 MinIO Console:"
echo "   URL: http://$LOCAL_IP:9001"
echo "   User: minio"
echo "   Pass: minio12345"
echo ""
echo "🎉 Setup complete! Run './gradlew installDebug' to install the app."