# AI 칼로리 기록 앱 기술 정리

## 1. 프로젝트 한 줄 소개

음식 사진을 촬영하면 AI가 음식 종류와 영양 정보를 추정하고, 사용자가 이를 저장해 하루 섭취 칼로리와 주간 리포트를 확인할 수 있는 안드로이드 앱입니다.

## 2. 프로젝트 핵심 기능

1. 온보딩에서 사용자 신체 정보와 목표를 입력
2. 카메라로 음식 사진 촬영
3. OpenAI Vision 기반 분석으로 음식명, 칼로리, 탄수화물, 단백질, 지방 추정
4. 분석 결과를 수정 후 식사 기록으로 저장
5. 홈 화면에서 오늘 섭취 칼로리와 연속 기록 확인
6. 리포트 화면에서 최근 7일 통계와 영양 비율 확인
7. 설정 화면에서 사용자 목표 정보 수정

## 3. 사용 기술 스택

| 구분 | 사용 기술 | 설명 |
|---|---|---|
| 언어 | Kotlin | 안드로이드 앱 전체 구현 언어 |
| 개발 환경 | Android Studio, Gradle Kotlin DSL | 프로젝트 빌드 및 관리 |
| 최소/타깃 SDK | minSdk 24 / targetSdk 35 | Android 7.0 이상 지원 |
| UI | XML Layout, ViewBinding, Material Components | 전통적인 Android View 기반 UI 구성 |
| 아키텍처 | MVVM + Repository + UseCase 분리 | 화면 로직, 비즈니스 로직, 데이터 로직 분리 |
| 비동기 처리 | Kotlin Coroutines | 네트워크/DB 작업 처리 |
| 상태 관리 | LiveData | 화면 상태 관찰 |
| 의존성 주입 | Hilt | ViewModel, Repository, Network, Database 주입 |
| 로컬 저장소 | Room | 식사 기록, 사용자 프로필 저장 |
| 간단 설정 저장 | DataStore Preferences | 온보딩 완료 여부 저장 |
| 네트워크 | Retrofit + OkHttp + Moshi | OpenAI API 호출 및 JSON 직렬화 |
| 이미지 로딩 | Coil | 결과 화면 이미지 표시 |
| 카메라 | CameraX | 음식 사진 촬영 |
| 이미지 처리 | ExifInterface, Bitmap 압축/회전 보정 | AI 분석 전 이미지 최적화 |
| 차트 | MPAndroidChart | 칼로리 및 영양 통계 시각화 |
| 화면 이동 | Navigation Component + BottomNavigationView | 메인 화면 탭 이동 |

## 4. 실제 코드 기준으로 정리한 기술 포인트

### 4-1. Kotlin + 최신 Android 빌드 환경

- `Kotlin 2.0.21`, `AGP 8.7.3` 사용
- `build.gradle.kts`, `libs.versions.toml` 기반 버전 카탈로그 적용
- Java 11 타깃 설정으로 안정적인 빌드 환경 구성

이 프로젝트는 최신 안드로이드 빌드 환경을 기준으로 구성했고, 라이브러리 버전을 한 곳에서 관리해서 유지보수를 쉽게 했습니다.

### 4-2. MVVM 구조 적용

화면은 `Activity/Fragment`, 상태와 로직은 `ViewModel`, 실제 데이터 처리는 `Repository`, 핵심 계산/분석은 `UseCase`로 분리했습니다.

예시:
- `HomeFragment` -> 화면 표시
- `HomeViewModel` -> 오늘 식사, 목표 칼로리, 연속 기록 관리
- `MealRepositoryImpl` -> Room DAO 연결
- `GetWeeklyReportUseCase` -> 7일 통계 계산

UI와 비즈니스 로직을 분리해서 기능 추가나 수정이 쉬운 구조로 만들었습니다.

### 4-3. Hilt를 이용한 의존성 주입

`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`을 사용해 필요한 객체를 자동 주입했습니다.

주입 대상 예시:
- `NetworkModule`: Retrofit, OkHttp, Moshi
- `DatabaseModule`: Room Database, DAO
- `RepositoryModule`: 인터페이스와 구현체 연결

객체 생성 코드를 각 화면에 직접 작성하지 않고, Hilt로 관리해서 결합도를 낮췄습니다.

### 4-4. Room + DataStore로 로컬 데이터 관리

Room에는 아래 데이터를 저장합니다.
- 사용자 프로필
- 식사 기록

DataStore에는 아래 데이터를 저장합니다.
- 온보딩 완료 여부

정형 데이터는 Room에, 간단한 설정값은 DataStore에 저장해서 역할을 나눴습니다.

### 4-5. CameraX + 이미지 전처리

음식 사진 촬영은 CameraX로 구현했습니다.

추가로 AI 분석 전 다음 작업을 수행합니다.
- EXIF 방향 정보 확인
- 이미지 회전 보정
- 긴 변 기준 최대 1024px로 축소
- JPEG 품질 85로 압축
- Base64 인코딩 후 API 전송

원본 이미지를 그대로 보내지 않고, 회전 보정과 용량 최적화를 먼저 수행해서 분석 품질과 전송 효율을 함께 고려했습니다.

### 4-6. OpenAI Vision API 활용

이 앱은 음식 사진을 분석하기 위해 OpenAI API를 사용합니다.

구현 방식:
- Retrofit으로 `chat/completions` 호출
- 이미지와 프롬프트를 함께 전송
- 음식명, 칼로리, 탄수화물, 단백질, 지방을 JSON 형식으로 받음
- 응답 결과를 파싱해 앱 화면에 표시

보안 처리:
- API 키는 코드에 직접 넣지 않고 `local.properties`의 `AI_API_KEY` 값으로 주입
- 기본 Base URL은 `https://api.openai.com/v1`

AI는 단순 채팅이 아니라 이미지 이해 기능을 활용했고, 결과를 바로 저장하지 않고 사용자 검토 단계를 둬서 신뢰성을 높였습니다.

### 4-7. 차트 기반 리포트 시각화

홈 화면:
- 원형 차트로 오늘 섭취 칼로리와 남은 칼로리 표시

리포트 화면:
- 막대 차트로 최근 7일 칼로리 흐름 표시
- 원형 차트로 탄수화물/단백질/지방 비율 표시

발표 포인트:
숫자만 보여주는 대신 차트로 시각화해서 사용자가 자신의 식단 패턴을 직관적으로 이해할 수 있게 했습니다.

## 5. 앱 구조 요약

```text
app
 ┣ data
 ┃ ┣ local
 ┃ ┃ ┣ dao
 ┃ ┃ ┣ entity
 ┃ ┃ ┗ AppDatabase
 ┃ ┣ remote
 ┃ ┃ ┣ dto
 ┃ ┃ ┗ FoodAnalysisApi
 ┃ ┗ repository
 ┣ domain
 ┃ ┣ model
 ┃ ┣ repository
 ┃ ┗ usecase
 ┣ di
 ┣ ui
 ┃ ┣ splash
 ┃ ┣ onboarding
 ┃ ┣ main
 ┃ ┣ home
 ┃ ┣ camera
 ┃ ┣ result
 ┃ ┣ report
 ┃ ┗ settings
 ┗ util
```

## 6. 전체 동작 흐름

```mermaid
flowchart TD
    A["앱 실행"] --> B["Splash"]
    B --> C{"온보딩 완료 여부"}
    C -->|아니오| D["Onboarding"]
    C -->|예| E["MainActivity"]
    D --> E
    E --> F["Home"]
    F --> G["CameraActivity"]
    G --> H["사진 촬영"]
    H --> I["이미지 보정 및 압축"]
    I --> J["OpenAI Vision 분석"]
    J --> K["ResultActivity"]
    K --> L["사용자 확인 후 저장"]
    L --> M["Room DB 저장"]
    M --> F
    E --> N["Report"]
    E --> O["Settings"]
```

## 7. 화면별 구현 방식

### Splash

- 1.5초 대기 후 온보딩 여부 확인
- 처음 실행인지 아닌지 분기 처리

### Onboarding

- 성별, 나이, 키, 몸무게, 활동량, 목표 입력
- 사용자 기본 정보를 저장

### Home

- 오늘 식사 목록 표시
- 섭취 칼로리 합산
- 목표 칼로리 대비 진행률 표시
- 연속 기록 일수 표시

### Camera

- 권한 확인 후 카메라 실행
- 사진 촬영
- 이미지 최적화 후 AI 분석 요청

### Result

- AI 분석 결과 표시
- 음식명/칼로리 수정 가능
- 식사 유형 선택 후 저장

### Report

- 최근 7일 식단 통계 계산
- 평균 칼로리 및 영양소 비율 표시
- 많이 먹은 음식 TOP 3 표시

### Settings

- 사용자 정보 수정
- 목표 칼로리 재계산
