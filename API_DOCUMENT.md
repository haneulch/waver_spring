# Waver API Document

> Base URL: `/waver`
> 
> Authentication: JWT Bearer Token (required for all endpoints unless marked **[Public]**)

---

## Table of Contents

- [Main (인증)](#main-인증)
- [User (유저)](#user-유저)
- [Bucket (버킷리스트)](#bucket-버킷리스트)
- [Category (카테고리)](#category-카테고리)
- [Feed (피드)](#feed-피드)
- [My (마이)](#my-마이)
- [Follow (팔로우)](#follow-팔로우)
- [Comment (댓글)](#comment-댓글)
- [Explore (검색)](#explore-검색)
- [Badge (배지)](#badge-배지)
- [Subscription (구독)](#subscription-구독)
- [Image (이미지)](#image-이미지)
- [Utility (유틸리티)](#utility-유틸리티)

---

## Main (인증)

### POST `/waver/login` [Public]

로그인

**Request Body** (`application/json`)

| Field | Type   | Required | Description     |
|-------|--------|----------|-----------------|
| uid   | String | ✅       | Firebase UID    |

**Response** `200 OK`

| Field         | Type   | Description                        |
|---------------|--------|------------------------------------|
| token         | String | JWT Access Token                   |
| premiumStatus | String | 프리미엄 상태 (`NONE`, `PLUS`, ...) |

**Error Responses**

| Code | Key              | Description    |
|------|------------------|----------------|
| 9000 | WITHDRAWAL_USER  | 탈퇴한 사용자  |

---

## User (유저)

### POST `/waver/user/join` [Public]

회원가입

**Request Body** (`multipart/form-data`)

| Field        | Type   | Required | Description  |
|--------------|--------|----------|--------------|
| profileImage | File   | ❌       | 프로필 이미지 |
| name         | String | ✅       | 닉네임       |
| bio          | String | ❌       | 소개글       |
| uid          | String | ✅       | Firebase UID |

**Response** `200 OK`

| Field         | Type   | Description        |
|---------------|--------|--------------------|
| token         | String | JWT Access Token   |
| premiumStatus | String | 프리미엄 상태 (`NONE`) |

---

### GET `/waver/user/profile`

프로필 조회 (본인 또는 타인)

**Query Parameters**

| Param       | Type | Required | Description                     |
|-------------|------|----------|---------------------------------|
| otherUserId | Long | ❌       | 타인 조회 시 해당 유저 ID 전달   |

**Response** `200 OK` — `ProfileResponse`

| Field       | Type    | Description     |
|-------------|---------|-----------------|
| userId      | Long    | 유저 ID         |
| name        | String  | 닉네임          |
| bio         | String  | 소개글          |
| profileImage| String  | 프로필 이미지 URL|
| isFollowing | Boolean | 팔로우 여부     |

---

### PATCH `/waver/user/profile`

프로필 수정

**Request Body** (`multipart/form-data`)

| Field        | Type   | Required | Description  |
|--------------|--------|----------|--------------|
| profileImage | File   | ❌       | 프로필 이미지 |
| name         | String | ❌       | 닉네임       |
| bio          | String | ❌       | 소개글       |

**Response** `200 OK` (no body)

---

### GET `/waver/user/profile/name` [Public]

프로필 이름 중복 확인

**Query Parameters**

| Param | Type   | Required | Description |
|-------|--------|----------|-------------|
| name  | String | ✅       | 확인할 닉네임 |

**Response** `200 OK` (no body — 사용 가능 시 정상, 중복 시 에러)

---

### GET `/waver/user/check/limit`

웨이버 플러스 제한 확인

**Response** `200 OK`

| Field         | Type   | Description      |
|---------------|--------|------------------|
| premiumStatus | String | 현재 프리미엄 상태 |

---

### POST `/waver/user/withdraw`

회원 탈퇴

**Response** `200 OK` (no body)

---

### POST `/waver/user/status` [Public]

사용자 상태 확인 (탈퇴 계정 포함)

**Request Body** (`application/json`)

| Field | Type   | Required | Description     |
|-------|--------|----------|-----------------|
| email | String | ✅       | 이메일          |
| uid   | String | ✅       | Firebase UID    |

**Response** `200 OK` — `UserStatusResponse`

---

### POST `/waver/user/fcm-token`

FCM 토큰 업데이트

**Request Body** (`text/plain`)

| Body    | Type   | Description    |
|---------|--------|----------------|
| (plain) | String | FCM 디바이스 토큰 |

**Response** `200 OK` (no body)

---

## Bucket (버킷리스트)

### POST `/waver/bucket`

버킷리스트 등록

**Request Body** (`multipart/form-data`)

| Field       | Type    | Required | Description          |
|-------------|---------|----------|----------------------|
| title       | String  | ✅       | 버킷리스트 제목        |
| categoryId  | Long    | ✅       | 카테고리 ID           |
| goalCount   | Integer | ❌       | 목표 달성 횟수         |
| image       | File    | ❌       | 첨부 이미지            |
| exposureStatus | String | ✅       | 일반 버킷은 `PRIVATE`, `PUBLIC`, `FOLLOWER`(맞팔 공개). 함께하기는 `PUBLIC` 또는 `PARTICIPANTS`(작성자와 지정 친구만 공개). 기존 함께하기 요청의 `PRIVATE`·`FOLLOWER`는 `PUBLIC`으로 처리 |
| friendUserIds | String | ❌       | 함께할 친구 ID 목록(쉼표 구분) |

함께하는 친구만 공개하려면 등록·수정 시 `exposureStatus=PARTICIPANTS`와 참여할 친구의 `friendUserIds`를 함께 보냅니다. 편집 화면은 상세 응답의 `exposureStatus`로 초기화해야 합니다. 피드에는 다른 작성자의 참여 버킷이 표시되며, 내 목록과 친구 프로필에는 작성·참여 버킷 중 조회자가 볼 수 있는 항목이 표시됩니다.

**Response** `200 OK` — `BucketDetailResponse`

---

### GET `/waver/bucket`

버킷리스트 목록

**Query Parameters**

| Param      | Type    | Required | Description            |
|------------|---------|----------|------------------------|
| categoryId | Long    | ❌       | 카테고리 필터           |
| status     | String  | ❌       | 상태 필터 (진행중/완료 등)|

**Response** `200 OK` — `BucketResponse`

---

### GET `/waver/bucket/popular`

인기 버킷리스트 조회

**Response** `200 OK` — `GetPopularBucketResponse`

---

### POST `/waver/bucket/{id}`

버킷리스트 수정

**Path Parameters**

| Param | Type | Description   |
|-------|------|---------------|
| id    | Long | 버킷리스트 ID  |

**Request Body** (`multipart/form-data`) — `BucketUpdateRequest` (버킷 등록과 동일 구조)

**Response** `200 OK` — `BucketDetailResponse`

---

### GET `/waver/bucket/{id}`

버킷리스트 상세

**Path Parameters**

| Param | Type | Description   |
|-------|------|---------------|
| id    | Long | 버킷리스트 ID  |

**Response** `200 OK` — `BucketDetailResponse`

---

### DELETE `/waver/bucket/{id}`

버킷리스트 삭제

**Path Parameters**

| Param | Type | Description   |
|-------|------|---------------|
| id    | Long | 버킷리스트 ID  |

**Response** `200 OK` (no body)

---

### GET `/waver/bucket/{id}/achieve`

버킷리스트 달성

**Path Parameters**

| Param | Type | Description   |
|-------|------|---------------|
| id    | Long | 버킷리스트 ID  |

**Response** `200 OK` (no body)

---

### GET `/waver/bucket/{id}/achieve/cancel`

버킷리스트 달성 취소

**Path Parameters**

| Param | Type | Description   |
|-------|------|---------------|
| id    | Long | 버킷리스트 ID  |

**Response** `200 OK` (no body)

---

### GET `/waver/bucket/{id}/reset`

버킷리스트 다시 도전하기

**Path Parameters**

| Param | Type | Description   |
|-------|------|---------------|
| id    | Long | 버킷리스트 ID  |

**Response** `200 OK` (no body)

---

### PATCH `/waver/bucket/{id}/goalCount`

버킷리스트 달성 횟수 수정

**Path Parameters**

| Param | Type | Description   |
|-------|------|---------------|
| id    | Long | 버킷리스트 ID  |

**Request Body** (`application/json`)

| Field     | Type    | Required | Description  |
|-----------|---------|----------|--------------|
| goalCount | Integer | ✅       | 목표 달성 횟수 |

**Response** `200 OK` (no body)

---

## Category (카테고리)

### GET `/waver/category`

카테고리 목록

**Query Parameters**

| Param | Type   | Required | Description   |
|-------|--------|----------|---------------|
| query | String | ❌       | 검색 키워드    |

**Response** `200 OK` — `List<CategoryResponse>`

| Field | Type   | Description  |
|-------|--------|--------------|
| id    | Long   | 카테고리 ID   |
| name  | String | 카테고리 이름  |
| seq   | Integer| 순서         |

---

### POST `/waver/category`

카테고리 추가

**Request Body** (`application/json`)

| Field | Type   | Required | Description  |
|-------|--------|----------|--------------|
| name  | String | ✅       | 카테고리 이름  |

**Response** `200 OK` (no body)

---

### PATCH `/waver/category/{id}`

카테고리 이름 변경

**Path Parameters**

| Param | Type | Description  |
|-------|------|--------------|
| id    | Long | 카테고리 ID   |

**Request Body** (`application/json`)

| Field | Type   | Required | Description      |
|-------|--------|----------|------------------|
| name  | String | ✅       | 변경할 카테고리 이름 |

**Response** `200 OK` (no body)

---

### DELETE `/waver/category/{id}`

카테고리 삭제

**Path Parameters**

| Param | Type | Description  |
|-------|------|--------------|
| id    | Long | 카테고리 ID   |

**Response** `200 OK` (no body)

---

### PATCH `/waver/category/seq`

카테고리 순서 변경

**Request Body** (`application/json`)

| Field       | Type      | Required | Description              |
|-------------|-----------|----------|--------------------------|
| categoryIds | List<Long>| ✅       | 순서대로 정렬된 카테고리 ID 목록 |

**Response** `200 OK` (no body)

---

## Feed (피드)

### GET `/waver/feeds`

피드 목록

**Query Parameters**

| Param   | Type | Required | Description                           |
|---------|------|----------|---------------------------------------|
| nextKey | Long | ❌       | 페이지네이션 커서 (이전 응답의 nextKey 값) |

**Response** `200 OK` — `FeedResponse`

**Error Responses**

| Code | Key               | Description              |
|------|-------------------|--------------------------|
| 8000 | KEYWORD_NOT_FOUND | 저장된 관심 키워드 없음     |

---

### POST `/waver/feeds/keyword`

관심 키워드 저장

**Request Body** (`application/json`)

| Field        | Type        | Required | Description         |
|--------------|-------------|----------|---------------------|
| keywordCodes | List<String>| ✅       | 관심 키워드 코드 목록  |

**Response** `200 OK` (no body)

---

### POST `/waver/feeds/{id}/like`

피드 좋아요 / 취소 (토글)

**Path Parameters**

| Param | Type | Description |
|-------|------|-------------|
| id    | Long | 피드(버킷) ID |

**Response** `200 OK` (no body)

---

### POST `/waver/feeds/{id}/scrap`

피드 스크랩 (복사)

**Path Parameters**

| Param | Type | Description |
|-------|------|-------------|
| id    | Long | 피드(버킷) ID |

**Response** `200 OK` — `FeedCopyResponse`

| Field     | Type | Description       |
|-----------|------|-------------------|
| copiedId  | Long | 복사된 버킷리스트 ID |

---

### POST `/waver/feeds/{id}/report`

피드 신고

**Path Parameters**

| Param | Type | Description |
|-------|------|-------------|
| id    | Long | 피드(버킷) ID |

**Request Body** (`application/json`)

| Field  | Type   | Required | Description |
|--------|--------|----------|-------------|
| reason | String | ✅       | 신고 사유    |

**Response** `200 OK` (no body)

**Error Responses**

| Code | Key       | Description             |
|------|-----------|-------------------------|
| 4040 | NOT_FOUND | 버킷을 찾을 수 없음         |
| 4030 | FORBIDDEN | 자기 버킷 신고 불가          |

---

## My (마이)

### GET `/waver/my`

마이페이지 메인

**Query Parameters**

| Param | Type | Required | Description |
|-------|------|----------|-------------|
| sort | String | ❌ | `CREATED`, `CREATED_DESC`, `UPDATED`, `UPDATED_DESC`, `LIKE_COUNT_DESC`. 기본값 `CREATED_DESC`(최신 등록순) |

버킷 목록은 삭제되지 않은 본인 버킷을 선택한 기준으로 정렬하며, 같은 값은 ID를 같은 방향으로 정렬한다.

**Response** `200 OK` — `MyResponse`

---

### GET `/waver/my/{otherUserId}`

타인 마이페이지 메인

버킷 목록과 개수에는 조회자가 열람할 수 있는 삭제되지 않은 버킷만 포함한다.

**Path Parameters**

| Param       | Type | Description  |
|-------------|------|--------------|
| otherUserId | Long | 조회할 유저 ID |

**Response** `200 OK` — `OtherMyResponse`

---

### GET `/waver/my/push`

푸시 알림 목록. 생성 시각 내림차순으로 반환하고, 같은 시각이면 ID 내림차순으로 정렬한다.
발송된 푸시는 알림 목록에 저장되며, 각 알림의 타입과 메시지를 함께 반환한다.

**Response** `200 OK` — `AlarmResponse`

| Field           | Type   | Description                                             |
|-----------------|--------|---------------------------------------------------------|
| alarms            | Array  | 알림 목록                                               |
| alarms[].type     | String | 알림 타입 (`PushType`)                                  |
| alarms[].message  | String | 알림 메시지                                             |
| alarms[].imgUrl   | String | `FOLLOW` 타입일 때 팔로워 프로필 이미지 URL, 그 외 타입은 `null` |
| alarms[].bucketId | Long   | 버킷 관련 타입(`LIKE`/`COMMENT`/`TOGETHER`/`D_DAY`)일 때 대상 버킷 ID, 그 외 타입은 `null` |

**알림 타입 (`type`)**

| Type     | 발생 시점                          |
|----------|------------------------------------|
| LIKE     | 내 피드(버킷)에 좋아요가 눌린 경우   |
| COMMENT  | 내 버킷에 댓글이 등록된 경우        |
| FOLLOW   | 누군가 나를 팔로우한 경우 (imgUrl 포함) |
| BADGE    | 뱃지를 달성해 획득한 경우          |
| TOGETHER | 함께하는 사람이 버킷을 완성한 경우  |
| NOTICE   | 공지                               |
| EVENT    | 이벤트                             |
| D_DAY    | 디데이가 7일 남은 버킷이 있는 경우   |

---

### GET `/waver/my/info`

내 웨이브 정보

**Response** `200 OK` — `MyWaveInfoResponse`

---

## Follow (팔로우)

### GET `/waver/follow`

팔로우 / 팔로워 목록

**Response** `200 OK` — `GetFollowersResponse`

---

### POST `/waver/follow`

팔로우

**Request Body** (`application/json`)

| Field        | Type | Required | Description     |
|--------------|------|----------|-----------------|
| followUserId | Long | ✅       | 팔로우할 유저 ID  |

**Response** `200 OK` (no body)

---

### POST `/waver/follow/unfollow`

언팔로우

**Request Body** (`application/json`)

| Field        | Type | Required | Description       |
|--------------|------|----------|-------------------|
| followUserId | Long | ✅       | 언팔로우할 유저 ID   |

**Response** `200 OK` (no body)

---

### GET `/waver/follow/mutual`

맞팔 목록

**Query Parameters**

| Param | Type   | Required | Description              |
|-------|--------|----------|--------------------------|
| name  | String | ❌       | 닉네임 검색 (부분 일치)   |

**Response** `200 OK` — `List<FollowElement>`

| Field       | Type    | Description    |
|-------------|---------|----------------|
| id          | Long    | 유저 ID        |
| name        | String  | 닉네임         |
| imgUrl      | String  | 프로필 이미지   |
| mutualFollow| Boolean | 맞팔 여부 (항상 true) |

---

## Comment (댓글)

### POST `/waver/comment`

댓글 등록

**Request Body** (`application/json`)

| Field    | Type   | Required | Description    |
|----------|--------|----------|----------------|
| bucketId | Long   | ✅       | 버킷리스트 ID   |
| content  | String | ✅       | 댓글 내용       |

**Response** `200 OK` (no body)

---

### PATCH `/waver/comment/{id}`

댓글 수정

**Path Parameters**

| Param | Type | Description |
|-------|------|-------------|
| id    | Long | 댓글 ID     |

**Request Body** (`application/json`)

| Field   | Type   | Required | Description  |
|---------|--------|----------|--------------|
| content | String | ✅       | 수정할 댓글 내용 |

**Response** `200 OK` (no body)

---

### DELETE `/waver/comment/{id}`

댓글 삭제

**Path Parameters**

| Param | Type | Description |
|-------|------|-------------|
| id    | Long | 댓글 ID     |

**Response** `200 OK` (no body)

---

### PATCH `/waver/comment/{id}/report`

댓글 신고. 신고한 댓글은 이후 본인에게 미노출되며, 누적 3회 신고되면 모든 사용자에게 미노출(차단) 처리된다. 자기 댓글은 신고할 수 없고(4030), 중복 신고는 무시된다.

**Path Parameters**

| Param | Type | Description |
|-------|------|-------------|
| id    | Long | 댓글 ID     |

**Request Body** (`application/json`)

| Field  | Type   | Required | Description |
|--------|--------|----------|-------------|
| reason | String | ✅       | 신고 사유    |

**Response** `200 OK` (no body)

**Errors**

| Code | Description |
|------|-------------|
| 4040 | NOT_FOUND — 댓글을 찾을 수 없음 |
| 4030 | FORBIDDEN — 자기 댓글은 신고 불가 |

---

### PATCH `/waver/comment/{id}/hide`

댓글 숨기기

**Path Parameters**

| Param | Type | Description |
|-------|------|-------------|
| id    | Long | 댓글 ID     |

**Response** `200 OK` (no body)

---

## Explore (검색)

### GET `/waver/explore`

검색

**Query Parameters**

| Param | Type   | Required | Description |
|-------|--------|----------|-------------|
| query | String | ✅       | 검색어       |

**Response** `200 OK` — `ExploreResponse`

---

### GET `/waver/explore/keywords`

키워드 전체 목록 조회

**Response** `200 OK` — `List<KeywordResponse>`

---

### GET `/waver/explore/searchOptions`

최근 검색어 & 추천 키워드 조회

**Response** `200 OK` — `SearchOptionResponse`

---

### DELETE `/waver/explore/recentSearch/all`

최근 검색어 전체 삭제

**Response** `200 OK` (no body)

---

### DELETE `/waver/explore/recentSearch/{keyword}`

최근 검색어 개별 삭제

**Path Parameters**

| Param   | Type   | Description |
|---------|--------|-------------|
| keyword | String | 삭제할 검색어 |

**Response** `200 OK` (no body)

---

## Badge (배지)

### GET `/waver/badge`

배지 목록 조회

**Response** `200 OK` — `List<BadgeResponse>`

---

### POST `/waver/badge/{badgeId}`

배지 선택

**Path Parameters**

| Param   | Type | Description |
|---------|------|-------------|
| badgeId | Long | 배지 ID     |

**Response** `200 OK` (no body)

---

## Subscription (구독, Waver+)

구글 인앱 구독 시작. 취소 및 상태 변경(갱신/만료 등)은 Play 스토어 조작 → RTDN(Pub/Sub)으로 자동 동기화된다. 별도의 취소 API는 제공하지 않으며, 클라이언트는 사용자를 Play 스토어 구독 관리 화면으로 안내한다.

### POST `/waver/subscription/start`

구독 시작. 구글 결제 완료 후 받은 purchaseToken을 서버가 구글에 검증하고, 통과하면 구독을 등록하고 프리미엄(ACTIVE)을 활성화한다.

**Request Body** (`application/json`)

| Field        | Type   | Required | Description                              |
|--------------|--------|----------|------------------------------------------|
| billingCycle | String | ✅       | 결제 주기 (`BillingCycle` enum)           |
| subscribeId  | String | ✅       | 구글 결제 구매 토큰(purchaseToken)         |

**Response** `200 OK` — `SubscriptionResponse` (id, billingCycle, status, startAt, expiredAt, cancelledAt)

**Errors**

| Code | Description |
|------|-------------|
| 4000 | BAD_REQUEST — 구글 검증 실패(유효하지 않은 토큰/비활성 구독) |

> 구독 취소는 Play 스토어에서 이루어지며 RTDN으로 서버에 반영된다. 서버 취소 API는 없다.

---

## Payment (결제)

### POST `/waver/payments/google/verify`

구글 인앱 일회성 결제 검증. 구매 영수증(purchaseToken)을 구글 서버에 검증한다. 사용자는 토큰(Authorization)에서 식별한다.

**Request Body** (`application/json`)

| Field         | Type   | Required | Description        |
|---------------|--------|----------|--------------------|
| productId     | String | ✅       | 구글 상품 ID        |
| purchaseToken | String | ✅       | 구글 결제 구매 토큰  |

**Response** `200 OK` — 검증 성공 메시지 / `400 Bad Request` — 검증 실패

---

## Image (이미지)

### GET `/waver/image/{*path}` [Public]

이미지 조회

**Path Parameters**

| Param | Type   | Description              |
|-------|--------|--------------------------|
| path  | String | 이미지 파일 경로 (와일드카드) |

**Response** `200 OK` — 이미지 바이너리 (Content-Type: 파일 형식에 따라 자동)

---

## Utility (유틸리티)

### GET `/waver/utility/codes/{groupCode}`

코드 목록 조회

**Path Parameters**

| Param     | Type   | Description                        |
|-----------|--------|------------------------------------|
| groupCode | String | 코드 그룹 코드 (예: `REPORT` — 신고 내용 목록) |

**Response** `200 OK` — `List<CodeResponse>`

| Field | Type   | Description |
|-------|--------|-------------|
| code  | String | 코드 값      |
| name  | String | 코드 이름     |

**Error Responses**

| Code | Key         | Description          |
|------|-------------|----------------------|
| 400  | BAD_REQUEST | 존재하지 않는 그룹 코드 |
