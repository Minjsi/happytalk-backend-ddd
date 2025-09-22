# DDD 구현 예제 - Happytalk Backend

## 📋 개요

기존 happytalk-backend의 구조를 유지하면서 DDD(Domain-Driven Design)를 점진적으로 도입하는 실제 구현 예제입니다.

## 🎯 핵심 변경 사항

### Before (기존 구조)
```
- Service에 모든 비즈니스 로직 집중 (100줄 이상 if-else)
- Entity는 단순 데이터 홀더 (Anemic Domain Model)
- 도메인 간 강한 결합
```

### After (DDD 적용)
```
- Domain Model(ChatRoomAggregate)에 비즈니스 로직 응집
- Value Object로 타입 안전성 확보
- Service는 Use Case 조율만 담당
```

## 📁 패키지 구조

```
io.happytalk.api.domain.chatroom/
├── presentation/                   # Presentation Layer
│   └── ChatRoomTagController.kt    # REST API 엔드포인트
├── application/                     # Application Layer
│   └── ChatRoomTagService.kt       # Use Case 조율
├── data/                           # Domain Layer (기존 data 유지)
│   ├── model/                      # 🆕 Rich Domain Model
│   │   └── ChatRoomAggregate.kt    # Aggregate Root
│   ├── value/                      # 🆕 Value Objects
│   │   ├── Tag.kt                  # 태그 Value Object
│   │   └── ChatRoomId.kt           # ID Value Objects
│   ├── entity/                     # DB 매핑 Entity (기존 유지)
│   │   ├── ChatRoomEntity.kt
│   │   └── ChatRoomTagRegistEntity.kt
│   ├── constant/                   # 상수 및 Enum
│   │   └── ChatRoomConstants.kt
│   ├── dto/                        # 요청/응답 DTO
│   │   ├── request/
│   │   └── response/
│   └── mapper/                     # DTO ↔ Domain 변환
│       └── ChatRoomMapper.kt
└── infrastructure/                 # Infrastructure Layer
    ├── ChatRoomRepository.kt       # Repository 구현
    └── ChatRoomTagRepository.kt

```

## 🔑 주요 구현 내용

### 1. Rich Domain Model (ChatRoomAggregate)

```kotlin
class ChatRoomAggregate {
    // 비즈니스 로직이 도메인에 응집
    fun addTag(newTag: Tag): TagOperationResult {
        // 비즈니스 규칙 1: 종료된 상담 체크
        if (status == ChatRoomStatus.CLOSED) {
            return TagOperationResult.Failed("종료된 상담은 수정 불가")
        }

        // 비즈니스 규칙 2: 최대 태그 수 제한
        if (tags.size >= MAX_TAGS_PER_ROOM) {
            return TagOperationResult.Failed("최대 10개까지만 가능")
        }

        // 비즈니스 규칙 3: 중복 방지
        if (tags.any { it.id == newTag.id }) {
            return TagOperationResult.Failed("이미 등록된 태그")
        }

        tags.add(newTag)
        return TagOperationResult.Success(...)
    }
}
```

### 2. Value Object 도입

```kotlin
// 타입 안전성 확보
@JvmInline
value class ChatRoomId(val value: Long) {
    init {
        require(value > 0) { "상담방 ID는 양수여야 합니다" }
    }
}

// 비즈니스 규칙 캡슐화
data class Tag(val id: Long, val name: String) {
    init {
        require(name.length in 2..20) {
            "태그명은 2-20자여야 합니다"
        }
    }
}
```

### 3. Application Service 단순화

```kotlin
@Service
class ChatRoomTagService {
    suspend fun processAddTagToChatRoom(request: ChatRoomAddTagRequest) {
        // 1. Entity 조회
        val entity = repository.selectChatRoomById(...)

        // 2. Domain Model로 변환
        val chatRoom = ChatRoomAggregate.fromEntity(entity)

        // 3. 비즈니스 로직 실행 (Domain에 위임!)
        val result = chatRoom.addTag(newTag)

        // 4. 결과 처리
        when (result) {
            is Success -> repository.save(chatRoom.toEntity())
            is Failed -> throw Exception(result.reason)
        }
    }
}
```

## 🔄 점진적 마이그레이션 전략

### 1단계: 병행 운영
- 기존 API 유지 (`/api/v1/...`)
- 새 DDD API 추가 (`/api/v2/...`)
- `@Deprecated` 어노테이션으로 마이그레이션 유도

### 2단계: Value Object 도입
```kotlin
// 기존
val tagIds: String = "1|2|3"

// 변경
val tags: Set<Tag> = setOf(Tag(1, "긴급"), Tag(2, "VIP"))
```

### 3단계: 비즈니스 로직 이동
```kotlin
// 기존: Service에 100줄 if-else
// 변경: Domain Model로 이동
```

### 4단계: Bounded Context 통합
```kotlin
// 기존: 47개 도메인
// 목표: 10-12개 Context로 통합
```

## 🚀 실행 방법

```bash
# 프로젝트 빌드
./gradlew build

# 테스트 실행
./gradlew test

# 애플리케이션 실행
./gradlew bootRun
```

## 📊 DDD 도입 효과

| 항목 | Before | After |
|------|--------|-------|
| 비즈니스 로직 위치 | Service (100+ 줄) | Domain Model (30줄) |
| 테스트 용이성 | Mock 의존성 높음 | 단위 테스트 쉬움 |
| 코드 재사용성 | 낮음 (Service 중복) | 높음 (Domain 공유) |
| 비즈니스 규칙 파악 | 어려움 (분산) | 쉬움 (응집) |
| 유지보수성 | 어려움 | 개선됨 |

## 🔍 주요 파일 설명

### Domain Model
- `ChatRoomAggregate.kt`: 상담방 Aggregate Root, 비즈니스 로직 포함
- `Tag.kt`: 태그 Value Object, 불변 객체

### Application Service
- `ChatRoomTagService.kt`: Use Case 조율, 트랜잭션 관리

### Infrastructure
- `ChatRoomRepository.kt`: DB 접근 (R2DBC TODO)
- `ChatRoomTagRepository.kt`: 태그 DB 접근

### Presentation
- `ChatRoomTagController.kt`: REST API 엔드포인트

## 📝 TODO

- [ ] R2DBC DatabaseClient 실제 구현
- [ ] 트랜잭션 관리 추가
- [ ] 도메인 이벤트 발행 구현
- [ ] 통합 테스트 작성
- [ ] 다른 도메인으로 확장

## 🎓 학습 포인트

1. **Rich Domain Model**: 비즈니스 로직을 도메인에 응집
2. **Value Object**: 타입 안전성과 비즈니스 규칙 캡슐화
3. **Aggregate Pattern**: 일관성 경계 정의
4. **점진적 마이그레이션**: 기존 구조 유지하며 DDD 도입

## 📚 참고 자료

- Domain-Driven Design by Eric Evans
- Implementing Domain-Driven Design by Vaughn Vernon
- happytalk-backend 기존 코드베이스