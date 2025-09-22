# DDD 패키지 구조 전환 분석서

## 1. WHO (누가)
- **주체**: 개발팀
- **대상**: HappyTalk 백엔드 시스템
- **이해관계자**: 개발자, 유지보수 담당자, 신규 입사자

## 2. WHAT (무엇을)

### AS-IS (기존 구조)
```
happytalk-backend/
├── controller/
├── service/
├── repository/
├── dto/
├── entity/
├── config/
└── util/
```
**특징**: 기술 중심의 레이어드 아키텍처 (Technical Layered Architecture)

### TO-BE (DDD 구조)
```
happytalk-backend-ddd/
└── io.happytalk/
    ├── api/
    │   ├── domain/
    │   │   ├── account/
    │   │   │   ├── presentation/
    │   │   │   ├── application/
    │   │   │   ├── data/
    │   │   │   └── infrastructure/
    │   │   ├── chatroom/
    │   │   └── common/
    │   └── global/
    ├── kakao/
    └── scheduler/
```
**특징**: 도메인 중심의 계층형 아키텍처 (Domain-Driven Layered Architecture)

## 3. WHEN (언제)
- **전환 시점**: 현재 진행 중
- **적용 시기**:
  - 시스템 복잡도가 증가하여 기능 간 의존성 파악이 어려울 때
  - 여러 개발자가 동시에 작업 시 충돌이 빈번할 때
  - 비즈니스 로직의 재사용성이 떨어질 때

## 4. WHERE (어디서)
- **적용 범위**:
  - API 도메인 영역 (account, chatroom 등)
  - 외부 연동 영역 (kakao)
  - 배치 처리 영역 (scheduler)
  - 공통 기능 영역 (global)

## 5. WHY (왜)

### 기존 구조의 문제점
1. **비즈니스 로직 분산**
   - Controller, Service, Repository가 기술적으로만 분리
   - 하나의 비즈니스 기능이 여러 패키지에 흩어짐

2. **높은 결합도**
   - 모든 Service가 모든 Repository에 접근 가능
   - 도메인 간 경계가 불명확

3. **낮은 응집도**
   - 관련 없는 기능들이 같은 패키지에 존재
   - 예: UserService와 ChatService가 같은 service 패키지에 위치

### DDD 구조의 이점
1. **도메인 중심 설계**
   - account, chatroom 등 비즈니스 도메인별로 패키지 구성
   - 각 도메인이 독립적인 바운디드 컨텍스트 형성

2. **명확한 계층 분리**
   ```
   presentation (Controller) → application (Service) → data (Domain Model) → infrastructure (Repository)
   ```
   - 각 계층의 역할과 책임이 명확
   - 의존성 방향이 단방향 (외부→내부)

3. **높은 응집도, 낮은 결합도**
   - 관련 기능들이 하나의 도메인 패키지에 모임
   - 도메인 간 직접 참조 최소화

## 6. HOW (어떻게)

### 전환 전략
1. **점진적 마이그레이션**
   - 도메인별로 단계적 전환
   - 기존 코드와 공존 가능한 구조

2. **계층별 책임 분리**
   - **presentation**: REST API 엔드포인트, 요청/응답 처리
   - **application**: 비즈니스 유스케이스 구현, 트랜잭션 관리
   - **data**: 도메인 모델, DTO, 매퍼, 상수
   - **infrastructure**: 외부 시스템 연동, DB 접근

3. **공통 기능 분리**
   - **global**: 전역 설정, 공통 유틸리티
   - **common**: 도메인 간 공유 어댑터, 서비스

### 구체적 개선 사항

#### 1. 도메인 격리 (Domain Isolation)
**AS-IS**
```kotlin
// UserService가 ChatRepository 직접 참조
class UserService {
    @Autowired
    lateinit var chatRepository: ChatRepository
}
```

**TO-BE**
```kotlin
// account 도메인은 chatroom 도메인을 adapter를 통해서만 참조
// account/infrastructure/ChatRoomAdapter.kt
interface ChatRoomAdapter {
    fun getChatRoomsByUserId(userId: Long): List<ChatRoom>
}
```

#### 2. 명확한 데이터 흐름
**AS-IS**
```
Controller → Service → Repository
    ↓           ↓           ↓
   DTO       Entity     Entity
```

**TO-BE**
```
presentation → application → infrastructure
    ↓              ↓              ↓
request/response  domain      entity
    dto           model      + repository
```

#### 3. 테스트 용이성
- 각 도메인이 독립적이어서 단위 테스트 작성 용이
- Mock 객체 생성이 간단 (interface 기반)
- 도메인별 통합 테스트 가능

### 실제 적용 예시

#### Account 도메인 구조
```
account/
├── presentation/
│   └── UserManageController.kt     # REST API
├── application/
│   ├── UserManageService.kt        # 비즈니스 로직
│   └── UserManageSiteLogImpl.kt    # 로그 구현
├── data/
│   ├── dto/
│   │   ├── request/                # API 요청
│   │   └── response/               # API 응답
│   ├── entity/                     # JPA/R2DBC 엔티티
│   ├── mapper/                     # DTO ↔ Entity 변환
│   └── constant/                   # 상수, Enum
└── infrastructure/
    ├── UserManageSiteLogInterface.kt  # 로그 인터페이스
    └── AccountR2dbcRepository.kt      # DB 접근
```

### 기대 효과
1. **유지보수성 향상**: 도메인별로 코드가 모여있어 수정 범위 파악 용이
2. **확장성 개선**: 새로운 도메인 추가 시 기존 코드 영향 최소화
3. **팀 협업 개선**: 도메인별로 담당자 지정 가능
4. **비즈니스 이해도 향상**: 코드 구조가 비즈니스 구조를 반영
5. **재사용성 증대**: 도메인 단위로 모듈화 가능

## 결론
DDD 기반 패키지 구조로의 전환은 단순한 디렉토리 재배치가 아닌, 비즈니스 중심의 사고로 시스템을 재구성하는 과정입니다. 이를 통해 복잡한 비즈니스 로직을 체계적으로 관리하고, 장기적인 유지보수성을 확보할 수 있습니다.