# bucket-participants 함께하는 친구만 공개

## 의도

작성자가 함께하기 버킷의 내용을 지정한 친구들과만 공유할 수 있게 한다. 피드, 내 목록, 친구 프로필, 검색과 상세에서 동일한 버킷을 보되 맞팔 관계만 있는 사용자는 열람할 수 없어야 한다.

## 확인한 사실

BucketService는 작성자와 지정 친구를 bucket_member에 동기화한다. BucketRepositoryImpl은 내 버킷 목록에 이 관계를 사용하지만 MyService의 프로필 목록은 작성한 버킷만 포함했다. 로컬 초기화 SQL의 exposure_status 길이는 10자다.

## 합의

### 함께하기 공개 범위 선택

- 바꾸는 것: 함께하기 작성·수정 시 PUBLIC과 PARTICIPANTS를 선택한다.
- 모양: PARTICIPANTS는 작성자와 지정 친구가 볼 수 있다. 친구 프로필은 프로필 주인의 작성·참여 버킷 중 방문자가 볼 수 있는 항목을 반환한다.
- 이유: 기존 참여자 관계로 사용자별 조회가 가능하다. 일반 FOLLOWER는 맞팔 공개를 의미한다.
- 적용 범위: 저장, 상세 및 목록 조회, 프로필, 피드, 검색, 스크랩, API 문서, DB 컬럼 규격.

## 검증

Java 21 Maven 회귀 테스트로 작성·편집과 사용자 관계별 노출을 검사한다. 배포 DB의 DDL은 사용자가 적용한다.

## 범위 밖

Android 소스 저장소가 없어 앱 선택 UI와 수정 APK는 제공할 수 없다.

Java 21에서 ParticipantVisibilityQueryTest 등 독립 회귀 테스트 41건이 통과했다. 쿼리 검증은 MySQL 호환 모드의 메모리 H2를 사용했다. 외부 서비스 설정을 사용하는 WaverApplicationTests와 JwtTokenParserTest는 검증 대상에서 제외했다.
