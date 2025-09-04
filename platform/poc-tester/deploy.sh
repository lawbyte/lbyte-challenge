#!/bin/bash

# POC-Tester Platform Deployment Script
# This script deploys the secure POC-Tester platform using Docker

set -e

echo "🚀 Deploying POC-Tester Platform"
echo "================================="

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if docker-compose is available
if ! command -v docker-compose > /dev/null 2>&1; then
    echo "❌ docker-compose is not installed. Please install docker-compose and try again."
    exit 1
fi

# Create .env file if it doesn't exist
if [ ! -f .env ]; then
    echo "📝 Creating .env file from template..."
    cp env.example .env
    echo "⚠️  Please edit .env file with your configuration before continuing."
    echo "   At minimum, set SECRET_KEY to a secure random value."
    read -p "Press Enter to continue after editing .env file..."
fi

# Build and start services
echo "🔨 Building and starting services..."
docker-compose down --remove-orphans
docker-compose build --no-cache
docker-compose up -d

# Wait for services to be ready
echo "⏳ Waiting for services to be ready..."
sleep 10

# Check service health
echo "🏥 Checking service health..."
if docker-compose ps | grep -q "Up (healthy)"; then
    echo "✅ Services are healthy"
else
    echo "⚠️  Some services may not be healthy yet. Check logs with: docker-compose logs"
fi

# Display service information
echo ""
echo "📊 Service Information"
echo "====================="
echo "Web Interface: http://localhost:5000"
echo "Device Service: Dynamic port (50000-60000 range)"
echo ""
echo "📋 Useful Commands:"
echo "  View logs: docker-compose logs -f"
echo "  Stop services: docker-compose down"
echo "  Restart services: docker-compose restart"
echo "  Test security: python test_security.py"
echo ""
echo "🔒 Security Features:"
echo "  - Dynamic port allocation"
echo "  - Authentication tokens"
echo "  - No direct service access"
echo "  - Docker-only deployment"
echo ""
echo "✅ Deployment complete!"
