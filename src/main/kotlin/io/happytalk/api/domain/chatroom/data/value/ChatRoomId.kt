package io.happytalk.api.domain.chatroom.data.value

import kotlin.random.Random

/**
 * 상담방 ID Value Object
 *
 * inline class를 사용하여 런타임 오버헤드 없이 타입 안전성을 제공합니다.
 */
@JvmInline
value class ChatRoomId(val value: Long) {
    init {
        require(value > 0) {
            "상담방 ID는 양수여야 합니다"
        }
    }

    companion object {
        /**
         * 테스트용 ID 생성
         */
        fun generate(): ChatRoomId {
            return ChatRoomId(Random.nextLong(1, Long.MAX_VALUE))
        }
    }
}

/**
 * 고객 ID Value Object
 */
@JvmInline
value class CustomerId(val value: Long) {
    init {
        require(value > 0) {
            "고객 ID는 양수여야 합니다"
        }
    }
}

/**
 * 상담사 ID Value Object
 */
@JvmInline
value class CounselorId(val value: Long) {
    init {
        require(value > 0) {
            "상담사 ID는 양수여야 합니다"
        }
    }
}

/**
 * 매니저 ID Value Object
 */
@JvmInline
value class ManagerId(val value: Long) {
    init {
        require(value > 0) {
            "매니저 ID는 양수여야 합니다"
        }
    }
}