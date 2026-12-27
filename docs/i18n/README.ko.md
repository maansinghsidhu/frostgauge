# FrostGauge — 듀얼 매니폴드 HVAC/R 텔레메트리 & PT 콘솔

**FrostGauge** (`com.northfield.frostgauge`)는 Kotlin과 Jetpack Compose로 네이티브 구축된 HVAC/R 서비스 기술자용 상용 안드로이드 현장 텔레메트리 콘솔입니다.

## 주요 기능
- **100% 오프라인 NIST/ASHRAE PT 엔진 (32개 냉매):** A2L 혼합냉매 (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze`), HFC (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), HCFC 개조 냉매 (`R-22`, `R-417A`, `R-438A`), 자연냉매 (`R-290`, `R-600a`, `R-744`, `R-717`)를 고도 보정 기능과 함께 지원합니다.
- **거품점/이슬점 온도 글라이드 분리:** 증기 이슬점에서 과열도를, 액체 거품점에서 과냉각도를 자동 계산합니다.
- **동기화된 듀얼 매니폴드 다이얼 데크:** 충전 상태 진단 아크 (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`)가 포함된 대화형 Compose `Canvas` 압력 게이지입니다.
- **네이티브 안드로이드 슈퍼파워:** 고정된 PT 퀵 스테ッピング을 위한 Glance 홈 위젯 및 상시 옥상 서비스 알림 HUD입니다.
- **서비스 티켓 및 내보내기:** 평문 공유, CSV 내보내기, JSON 백업 및 Pro 브랜드 PDF 점검 리포트를 지원하는 오프라인 Room 데이터베이스입니다.
- **Pro 클라우드 및 AI 기능 (선택 사항):** Gemini 2.5 Flash 응축기 명판 및 고장 코드 사진 인터프리터, 멀티테넌트 Firebase Auth 및 Cloud Firestore 백업입니다.

## 개인정보 보호 및 권한
코어 매니폴드, PT 차트 및 티켓 기록은 광고와 강제 로그인 없이 **100% 오프라인**으로 작동합니다. 선택적 클라우드 동기화 및 AI 명판 스캔은 사용자가 명시적으로 트리거할 때만 실행됩니다. [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md)를 참조하세요.

## 개발자
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`