# android-client-defects 작업 기록

- `context` Waver Android 1.0.2(com.zinc.waver)의 편집 공개범위, 정렬 역순, 알림 화면 종료 결함은 실제 소유 소스에서 수정해야 하며 APK 패치나 서버 계약 변경으로 덮지 않는다.
  - source: Orca 코디네이터 지시 2026-11-30
- `constraint` Waver Android 앱 소스는 이 워크스페이스, 로컬 홈 디렉터리, gh로 접근 가능한 haneulch 저장소 어디에도 없으며 haneulch/waver와 haneulch/berry_bucket은 NestJS 서버다.
- `constraint` Waver Android 1.0.2는 `WriteKt.toUpdateUiModel`에서 편집 초기 공개범위를 `WriteOpenType.PUBLIC`으로 하드코딩하므로, 서버 `BucketUpdateRequest.exposureStatus`(@NotNull)를 선택값으로 바꿔 기존 값을 보존하려 하면 안 되고 클라이언트가 `DetailInfo.exposureStatus`를 매핑해야 한다.
  - evidence: src/main/java/com/mybury/waver/web/message/v1/bucket/BucketUpdateRequest.java
- `constraint` Waver Android 1.0.2의 `MyViewModel.loadSortFilter`와 `CategoryViewModel.loadSortFilter`는 orderType 1을 `CREATED`, 그 외를 `UPDATED`(둘 다 오름차순)로 보내므로, 최신순 역순 문제는 서버 `SortType` 의미를 바꾸지 않고 클라이언트를 `CREATED_DESC`/`UPDATED_DESC`로 고쳐야 한다.
  - evidence: src/main/java/com/mybury/waver/common/code/SortType.java
- `constraint` Waver Android 1.0.2는 Retrofit 응답을 Gson으로 역직렬화하므로 `/waver/my/push`의 `type`이 null·누락·미지원 값이면 non-null Kotlin 필드에 null이 들어가 `AlarmItemViewKt.getClickEvent`에서 NPE가 난다.
  - evidence: src/main/java/com/mybury/waver/web/message/v1/alarm/AlarmResponse.java
