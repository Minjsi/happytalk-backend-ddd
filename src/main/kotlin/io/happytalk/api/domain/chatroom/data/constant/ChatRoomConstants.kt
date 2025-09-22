package io.happytalk.api.domain.chatroom.data.constant

/**
 * 상담방 도메인 상수 정의
 */
object ChatRoomConstants {
    const val MAX_TAGS_PER_ROOM = 10
    const val MIN_TAG_NAME_LENGTH = 2
    const val MAX_TAG_NAME_LENGTH = 20
    const val TAG_SEPARATOR = "|"
}

/**
 * 상담방 상태
 */
enum class ChatRoomStatus(val value: String) {
    /** 대기 중 */
    WAITING("W"),

    /** 진행 중 */
    IN_PROGRESS("P"),

    /** 종료 */
    CLOSED("C"),

    /** 취소 */
    CANCELLED("X")
}

/**
 * 태그 타입
 */
enum class ChatRoomTagType(val value: String) {
    /** 상담방 태그 */
    ROOM("R"),

    /** 고객 태그 */
    CUSTOMER("C")
}

/**
 * 태그 작업 결과
 */
sealed class TagOperationResult {
    data class Success(
        val tagIds: String,
        val tagNames: String
    ) : TagOperationResult()

    data class Failed(
        val reason: String
    ) : TagOperationResult()
}