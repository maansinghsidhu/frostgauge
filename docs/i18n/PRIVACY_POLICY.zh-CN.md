# 隐私政策 — FrostGauge

**生效日期：** 2026 年 12 月 27 日  
**开发者：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**联系邮箱：** `maanindersinghsidhu@gmail.com`  
**托管政策链接：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. 离线优先架构
FrostGauge 在您的设备本地执行所有制冷剂压力-温度 (PT) 计算、过热度、过冷度以及充注诊断。您无需创建账户或连接互联网即可使用核心双 manifold 控制台、PT 图表、Glance 小组件或本地服务工单日志。

## 2. 本地存储的数据
服务读数、设备资产标签、首选单位（`°F / PSIG` 或 `°C / bar`）、现场海拔以及收藏的制冷剂均通过 Android Room 和 DataStore Preferences 存储在您的设备本地。

## 3. 可选云同步与 Google 登录 (Pro)
如果您选择在设置中通过 Google 登录以启用多端云备份，FrostGauge 将通过 Google Credential Manager 和 Firebase Identity Platform（`tenantId: frostgauge-63lfy`）进行身份验证，并将同步的服务工单、机组资产以及应用偏好仅存储在您专用的用户 Cloud Firestore 路径（`/users/{uid}/...`）中。

## 4. 可选 AI 铭牌解析器 (Pro)
当您在 AI 铭牌解析器中明确轻触**选择铭牌照片**时，所选图片将通过 Firebase AI Logic（`gemini-2.5-flash`）发送，专用于提取制造商、型号、目标过冷度、制冷剂代码和维修备注。图片不会被出售或用于广告。

## 5. 购买与广告
FrostGauge **不展示任何第三方广告**，也**不包含任何广告追踪 SDK**。Pro 订阅和终身买断均由 Google Play Billing 独家处理。

## 6. 数据删除
您随时可以在应用内删除本地工单和资产，或清除应用存储。如需请求删除云端同步的记录，请发送电子邮件至 `maanindersinghsidhu@gmail.com`。