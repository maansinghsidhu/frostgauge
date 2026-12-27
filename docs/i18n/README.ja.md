# FrostGauge — デュアルマニホールド HVAC/R テレメトリー & PTコンソール

**FrostGauge** (`com.northfield.frostgauge`) は、KotlinとJetpack Composeでネイティブに構築された、HVAC/Rサービス技術者向けの商業用Androidフィールドテレメトリーコンソールです。

## 主な機能
- **100%オフライン NIST/ASHRAE PTエンジン (32冷媒):** A2L混合冷媒 (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze`), HFC (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), HCFCレトロフィット (`R-22`, `R-417A`, `R-438A`), 自然冷媒 (`R-290`, `R-600a`, `R-744`, `R-717`) を標高補正付きでサポート。
- **泡点・露点グライド分離:** 蒸気露点から過熱度を、液泡点から過冷却度を自動計算。
- **同期型デュアルマニホールドダイヤル:** 充電状態診断アーク (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`) を備えたインタラクティブな Compose `Canvas` 圧力計。
- **ネイティブAndroidスーパーパワー:** ピン留めPTクイックステッピング用Glanceホームウィジェットおよび常時表示の屋上サービス通知HUD。
- **サービスチケット & エクスポート:** プレテキスト共有、CSV出力、JSONバックアップ、ProブランドPDF点検レポートを備えたオフラインRoomデータベース。
- **Proクラウド & AI機能 (オプション):** Gemini 2.5 Flash 室外機銘板・故障コード写真インタープリター、マルチテナント Firebase Auth & Cloud Firestoreバックアップ。

## プライバシーと権限
コアマニホールド、PTチャート、点検記録は広告や強制サインインなしで **100%オフライン** で動作します。オプショナルなクラウド同期とAI銘板スキャンは、ユーザーが明示的に実行した場合のみ動作します。[PRIVACY_POLICY.ja.md](PRIVACY_POLICY.ja.md) をご覧ください。

## 開発者
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`