#!/bin/bash

# API测试脚本
BASE_URL="http://localhost:8080/api"

echo "=============================="
echo "AI文案生成小程序 - 接口测试"
echo "======================================="
echo ""

# 检查后端是否运行
echo "1. 检查后端服务..."
if curl -s -o /dev/null -w "%{http_code}" $BASE_URL/auth/login | grep -q "200\|404\|401"; then
    echo "✓ 后端服务正在运行"
else
    echo "✗ 后端服务未运行，请先启动后端"
    echo ""
    echo "启动命令："
    echo "cd backend && mvn spring-boot:run"
    exit 1
fi

echo ""
echo "2. 测试登录接口..."
LOGIN_RESPONSE=$(curl -s -X POST $BASE_URL/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "code": "test-code-123",
    "nickname": "测试用户",
    "avatar": "https://example.com/avatar.jpg"
  }')

echo "响应: $LOGIN_RESPONSE"

# 提取token
TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
    echo "✗ 登录失败，无法获取token"
    echo "注意：需要配置微信小程序的appid和secret"
else
    echo "✓ 登录成功，Token: ${TOKEN:0:20}..."

    echo ""
    echo "3. 测试获取用户信息..."
    curl -s -X GET $BASE_URL/user/info \
      -H "Authorization: Bearer $TOKEN" | jq '.'

    echo ""
    echo "4. 测试获取次数信息..."
    curl -s -X GET $BASE_URL/user/quota \
      -H "Authorization: Bearer $TOKEN" | jq '.'

    echo ""
    echo "5. 测试获取模板列表..."
    curl -s -X GET $BASE_URL/template/list | jq '.'

    echo ""
    echo "6. 测试自定义生成（需要配置通义千问API）..."
    curl -s -X POST $BASE_URL/generation/custom \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d '{
        "inputContent": "写一段关于智能扫地机器人的推广文案",
        "style": "活泼",
        "wordCount": 200
      }' | jq '.'

    echo ""
    echo "7. 测试获取生成记录..."
    curl -s -X GET "$BASE_URL/record/list?page=1&size=10" \
      -H "Authorization: Bearer $TOKEN" | jq '.'
fi

echo ""
echo "==========================="
echo "测试完成"
echo "======================="
