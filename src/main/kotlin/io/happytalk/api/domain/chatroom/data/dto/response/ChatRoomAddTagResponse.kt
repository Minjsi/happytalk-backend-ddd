package io.happytalk.api.domain.chatroom.data.dto.response

import io.happytalk.api.global.data.BaseSingleResponse

/**
 * 상담방 태그 추가 응답 DTO
 *
 * happytalk-backend 컨벤션:
 * - BaseSingleResponse 상속
 */
class ChatRoomAddTagResponse : BaseSingleResponse<ChatRoomTagResult>() {
    companion object {
        fun success(tagId: Long, tagName: String): ChatRoomAddTagResponse {
            return ChatRoomAddTagResponse().apply {
                data = ChatRoomTagResult(
                    success = true,
                    tagId = tagId,
                    tagName = tagName,
                    message = "태그가 성공적으로 추가되었습니다"
                )
            }
        }

        fun failure(message: String): ChatRoomAddTagResponse {
            return ChatRoomAddTagResponse().apply {
                data = ChatRoomTagResult(
                    success = false,
                    message = message
                )
            }
        }
    }
}

/**
 * 태그 작업 결과
 */
data class ChatRoomTagResult(
    val success: Boolean,
    val tagId: Long? = null,
    val tagName: String? = null,
    val message: String
)