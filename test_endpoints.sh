#!/bin/bash
# Simple curl-based test script for PrimRoseHTTP

BASE_URL="http://localhost:8080"

echo "🔎 Testing PrimRoseHTTP endpoints..."

echo -e "\n➡️  GET /"
curl -i "$BASE_URL/"

echo -e "\n➡️  GET /hello"
curl -i "$BASE_URL/hello"

echo -e "\n➡️  GET /nonexistent"
curl -i "$BASE_URL/nonexistent"
