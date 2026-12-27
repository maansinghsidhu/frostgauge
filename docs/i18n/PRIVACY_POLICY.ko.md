# 개인정보 처리방침 — FrostGauge

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**연락처:** `maanindersinghsidhu@gmail.com`  
**호스팅된 정책:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. 오프라인 우선 아키텍처
FrostGauge는 모든 냉매 압력-온도(PT) 계산, 과열도, 과냉각도 및 충전 진단을 기기에서 로컬로 수행합니다. 핵심 듀얼 매니폴드 콘솔, PT 차트, Glance 위젯 또는 로컬 서비스 티켓 로그북을 사용하는 데 계정 생성이나 인터넷 연결이 필요하지 않습니다.

## 2. 기기에 로컬 저장되는 데이터
서비스 측정값, 장비 자산 태그, 선호하는 단위(`°F / PSIG` 또는 `°C / bar`), 현장 고도 및 선호하는 냉매는 Android Room 및 DataStore Preferences를 사용하여 기기에 로컬로 저장됩니다.

## 3. 선택적 클라우드 동기화 및 Google 로그인 (Pro)
멀티디바이스 클라우드 백업을 활성화하기 위해 설정에서 Google 로그인을 선택하면, FrostGauge는 Google Credential Manager 및 Firebase Identity Platform(`tenantId: frostgauge-63lfy`)을 통해 인증하고 동기화된 서비스 티켓, 랙 자산 및 앱 환경설정만 사용자의 비공개 Cloud Firestore 경로(`/users/{uid}/...`)에 저장합니다.

## 4. 선택적 AI 명판 인터프리터 (Pro)
AI 명판 인터프리터에서 **명판 사진 선택**을 명시적으로 탭하면, 선택된 이미지는 제조사, 모델, 목표 과냉각도, 냉매 코드 및 수리 메모를 추출하기 위해서만 Firebase AI Logic(`gemini-2.5-flash`)을 통해 전송됩니다. 이미지는 판매되거나 광고에 사용되지 않습니다.

## 5. 구매 및 광고
FrostGauge는 **제3자 광고를 전혀 표시하지 않으며**, **광고 추적 SDK를 사용하지 않습니다**. Pro 구독 및 평생 이용권은 Google Play Billing을 통해서만 독점 처리됩니다.

## 6. 데이터 삭제
언제든지 앱 내에서 로컬 티켓과 자산을 삭제하거나 앱 저장소를 지울 수 있습니다. 클라우드에 동기화된 기록의 삭제를 요청하려면 `maanindersinghsidhu@gmail.com`으로 이메일을 보내주세요.