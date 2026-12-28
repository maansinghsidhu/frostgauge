# FrostGauge — 双 manifold HVAC/R 遥测与 PT 控制台

**FrostGauge** (`com.northfield.frostgauge`) 是一款专为 HVAC/R 服务技术人员打造的商用级安卓现场遥测控制台，采用 Kotlin 和 Jetpack Compose 原生构建。

## 核心功能
- **100% 离线 NIST/ASHRAE PT 引擎（32 种制冷剂）：** 支持 A2L 混合物（`R-454B`、`R-32`、`R-454A`、`R-454C`、`R-455A`、`R-1234yf`、`R-1234ze`）、HFC（`R-410A`、`R-404A`、`R-407C`、`R-134a`、`R-448A`、`R-449A`）、HCFC 改造制冷剂（`R-22`、`R-417A`、`R-438A`）以及天然工质（`R-290`、`R-600a`、`R-744`、`R-717`），并带海拔补偿。
- **非共沸泡点/露点温度 Glide 分离：** 自动从蒸汽露点计算过热度，从液体泡点计算过冷度。
- **同步双 manifold 仪表盘：** 带有充注状态诊断弧线（`OPTIMAL`、`UNDERCHARGED`、`OVERCHARGED`、`RESTRICTION`、`LOW_LOAD`）的交互式 Compose `Canvas` 复合压力表。
- **安卓原生超能力：** 用于固定 PT 快速步进的 Glance 主屏幕小组件及常驻屋顶服务通知 HUD。
- **服务工单与导出：** 离线 Room 数据库，支持纯文本派单分享、CSV 导出、JSON 备份及 Pro 品牌 PDF 检查报告。
- **Pro 云端与 AI 功能（可选）：** Gemini 2.5 Flash 冷凝器铭牌与故障代码照片解析器，以及多租户 Firebase Auth 和 Cloud Firestore 备份。

## 隐私与权限
核心 manifold、PT 图表和工单记录在 **100% 离线** 状态下运行，无广告且无强制登录。可选的云同步和 AI 铭牌扫描仅在用户明确触发时运行。请参阅 [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)。

## 开发者
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`