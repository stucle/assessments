#!/bin/bash

APP_NAME="exchange-rate-currency"
PORT=8008

echo "🔨 Building Docker image: $APP_NAME ..."
docker build -t $APP_NAME .

echo "🚀 Running container on port $PORT ..."
docker run -p $PORT:8008 $APP_NAME
