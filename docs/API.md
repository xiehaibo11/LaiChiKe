# 来吃客 API 文档

## 基础信息

- **Base URL**: `https://api.laichike.com`
- **API版本**: v1
- **认证方式**: Bearer Token (JWT)
- **数据格式**: JSON
- **字符编码**: UTF-8

## 认证

### 获取访问令牌
```http
POST /auth/login
Content-Type: application/json

{
  "phone": "13800138000",
  "password": "password123"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": "user_id",
      "phone": "13800138000",
      "nickname": "用户昵称",
      "avatar": "头像URL",
      "role": "USER"
    },
    "expiresIn": 604800
  }
}
```

### 携带Token请求
```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## 通用响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "success",
  "data": { /* 响应数据 */ }
}
```

### 错误响应
```json
{
  "code": 400,
  "message": "错误信息",
  "error": "详细错误描述"
}
```

## 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 201 | 创建成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 409 | 资源冲突 |
| 500 | 服务器错误 |

## 用户相关 API

### 用户注册
```http
POST /auth/register
Content-Type: application/json

{
  "phone": "13800138000",
  "password": "password123",
  "verifyCode": "123456",
  "nickname": "用户昵称"
}
```

### 发送验证码
```http
POST /auth/send-verify-code
Content-Type: application/json

{
  "phone": "13800138000",
  "type": "REGISTER" // REGISTER | LOGIN | RESET_PASSWORD
}
```

### 获取用户信息
```http
GET /users/profile
Authorization: Bearer {token}
```

### 更新用户信息
```http
PUT /users/profile
Authorization: Bearer {token}
Content-Type: application/json

{
  "nickname": "新昵称",
  "avatar": "头像URL",
  "gender": "MALE", // MALE | FEMALE | UNKNOWN
  "birthday": "1990-01-01"
}
```

### 重置密码
```http
POST /auth/reset-password
Content-Type: application/json

{
  "phone": "13800138000",
  "verifyCode": "123456",
  "newPassword": "newPassword123"
}
```

## 商家相关 API

### 获取商家列表
```http
GET /merchants?page=1&limit=20&category=美食&lat=39.908823&lng=116.397470&radius=5
```

**参数说明**:
- `page`: 页码（默认1）
- `limit`: 每页数量（默认20，最大100）
- `category`: 分类ID
- `lat`: 纬度
- `lng`: 经度
- `radius`: 搜索半径（km）
- `keyword`: 搜索关键词
- `sortBy`: 排序方式（DISTANCE | RATING | POPULARITY）

**响应**:
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "merchant_id",
        "name": "商家名称",
        "logo": "logo URL",
        "images": ["image1", "image2"],
        "category": {
          "id": "category_id",
          "name": "美食"
        },
        "rating": 4.5,
        "priceRange": "MEDIUM", // LOW | MEDIUM | HIGH
        "address": "商家地址",
        "phone": "联系电话",
        "location": {
          "lat": 39.908823,
          "lng": 116.397470
        },
        "distance": 1.2, // 距离（km）
        "businessHours": {
          "monday": "09:00-22:00",
          "tuesday": "09:00-22:00"
        },
        "features": ["免费WiFi", "可停车"],
        "isActive": true
      }
    ],
    "total": 100,
    "page": 1,
    "limit": 20
  }
}
```

### 获取商家详情
```http
GET /merchants/{merchantId}
```

### 搜索商家
```http
GET /merchants/search?keyword=火锅&lat=39.908823&lng=116.397470
```

### 获取推荐商家
```http
GET /merchants/recommendations?lat=39.908823&lng=116.397470&limit=10
```

## 服务相关 API

### 获取服务分类
```http
GET /categories
```

### 获取商家服务列表
```http
GET /merchants/{merchantId}/services
```

### 获取服务详情
```http
GET /services/{serviceId}
```

### 创建服务（商家端）
```http
POST /merchants/services
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "服务名称",
  "description": "服务描述",
  "price": 99.00,
  "duration": 60, // 分钟
  "images": ["image1", "image2"],
  "isActive": true
}
```

## 订单相关 API

### 创建订单
```http
POST /orders
Authorization: Bearer {token}
Content-Type: application/json

{
  "merchantId": "merchant_id",
  "services": [
    {
      "serviceId": "service_id",
      "quantity": 1,
      "price": 99.00
    }
  ],
  "bookingTime": "2024-01-01T10:00:00Z",
  "contactName": "联系人姓名",
  "contactPhone": "13800138000",
  "remark": "备注信息"
}
```

### 获取订单列表
```http
GET /orders?status=PENDING&page=1&limit=20
Authorization: Bearer {token}
```

**状态说明**:
- `PENDING`: 待支付
- `PAID`: 已支付
- `CONFIRMED`: 已确认
- `IN_PROGRESS`: 进行中
- `COMPLETED`: 已完成
- `CANCELLED`: 已取消
- `REFUNDED`: 已退款

### 获取订单详情
```http
GET /orders/{orderId}
Authorization: Bearer {token}
```

### 取消订单
```http
PUT /orders/{orderId}/cancel
Authorization: Bearer {token}
Content-Type: application/json

{
  "reason": "取消原因"
}
```

### 确认完成（用户端）
```http
PUT /orders/{orderId}/confirm
Authorization: Bearer {token}
```

## 支付相关 API

### 创建支付订单
```http
POST /payments/create
Authorization: Bearer {token}
Content-Type: application/json

{
  "orderId": "order_id",
  "paymentMethod": "WECHAT", // WECHAT | ALIPAY
  "amount": 99.00,
  "subject": "订单支付"
}
```

### 支付回调
```http
POST /payments/callback/wechat
POST /payments/callback/alipay
```

### 查询支付状态
```http
GET /payments/{paymentId}/status
Authorization: Bearer {token}
```

### 申请退款
```http
POST /payments/{paymentId}/refund
Authorization: Bearer {token}
Content-Type: application/json

{
  "reason": "退款原因",
  "amount": 99.00
}
```

## 评价相关 API

### 获取评价列表
```http
GET /reviews?merchantId={merchantId}&page=1&limit=20
```

### 创建评价
```http
POST /reviews
Authorization: Bearer {token}
Content-Type: application/json

{
  "orderId": "order_id",
  "merchantId": "merchant_id",
  "rating": 5,
  "content": "评价内容",
  "images": ["image1", "image2"]
}
```

### 上传评价图片
```http
POST /reviews/upload-image
Authorization: Bearer {token}
Content-Type: multipart/form-data

file: [image file]
```

## 收藏相关 API

### 添加收藏
```http
POST /favorites
Authorization: Bearer {token}
Content-Type: application/json

{
  "merchantId": "merchant_id"
}
```

### 取消收藏
```http
DELETE /favorites/{merchantId}
Authorization: Bearer {token}
```

### 获取收藏列表
```http
GET /favorites?page=1&limit=20
Authorization: Bearer {token}
```

## 位置相关 API

### 获取附近商家
```http
GET /location/nearby?lat=39.908823&lng=116.397470&radius=5
```

### 地址解析
```http
GET /location/geocode?address=北京市朝阳区
```

### 逆地址解析
```http
GET /location/reverse-geocode?lat=39.908823&lng=116.397470
```

## 消息通知 API

### 获取通知列表
```http
GET /notifications?page=1&limit=20&isRead=false
Authorization: Bearer {token}
```

### 标记已读
```http
PUT /notifications/{notificationId}/read
Authorization: Bearer {token}
```

### 批量标记已读
```http
PUT /notifications/mark-all-read
Authorization: Bearer {token}
```

## 管理后台 API

### 商家管理
```http
# 获取商家列表（管理员）
GET /admin/merchants?page=1&limit=20&status=ACTIVE

# 审核商家
PUT /admin/merchants/{merchantId}/approve
Authorization: Bearer {admin_token}
Content-Type: application/json

{
  "status": "APPROVED", // APPROVED | REJECTED
  "reason": "审核意见"
}
```

### 订单管理
```http
# 获取所有订单
GET /admin/orders?status=PENDING&page=1&limit=20

# 退款处理
PUT /admin/orders/{orderId}/refund
Authorization: Bearer {admin_token}
Content-Type: application/json

{
  "refundAmount": 99.00,
  "reason": "退款原因"
}
```

### 数据统计
```http
# 获取仪表板数据
GET /admin/dashboard/stats
Authorization: Bearer {admin_token}

# 响应
{
  "code": 200,
  "data": {
    "totalUsers": 10000,
    "totalMerchants": 500,
    "totalOrders": 50000,
    "totalRevenue": 1000000.00,
    "todayOrders": 100,
    "todayRevenue": 20000.00,
    "monthlyGrowth": 15.5
  }
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 10001 | 参数错误 |
| 10002 | 用户不存在 |
| 10003 | 密码错误 |
| 10004 | 验证码错误 |
| 10005 | 验证码已过期 |
| 10006 | 手机号已注册 |
| 10007 | Token无效 |
| 10008 | Token已过期 |
| 20001 | 商家不存在 |
| 20002 | 商家未营业 |
| 20003 | 服务不可用 |
| 30001 | 订单不存在 |
| 30002 | 订单状态错误 |
| 30003 | 订单已取消 |
| 40001 | 支付失败 |
| 40002 | 支付超时 |
| 40003 | 重复支付 |
| 50001 | 服务器内部错误 |
| 50002 | 数据库错误 |
| 50003 | 第三方服务错误 |

## 限流规则

- 登录接口：5次/分钟
- 发送验证码：1次/分钟
- 普通接口：100次/分钟
- 上传接口：10次/分钟

## SDK和工具

### JavaScript/TypeScript SDK
```bash
npm install laichike-sdk
```

```javascript
import { LaichikeAPI } from 'laichike-sdk'

const api = new LaichikeAPI({
  baseURL: 'https://api.laichike.com',
  token: 'your_token'
})

// 获取商家列表
const merchants = await api.merchants.list({
  lat: 39.908823,
  lng: 116.397470,
  category: '美食'
})
```

### Postman集合
提供完整的Postman API测试集合，包含所有接口的示例请求。

## 更新日志

### v1.2.0 (2024-01-01)
- 新增批量操作接口
- 优化推荐算法
- 增加数据导出功能

### v1.1.0 (2023-12-01)
- 新增商家端API
- 优化订单流程
- 增加评价图片上传

### v1.0.0 (2023-11-01)
- 初始版本发布
- 基础功能完成

---

## 联系我们

- **API文档**: https://docs.laichike.com/api
- **开发者中心**: https://dev.laichike.com
- **技术支持**: api-support@laichike.com
- **问题反馈**: https://github.com/laichike/api/issues