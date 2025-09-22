package io.happytalk.api.domain.chatroom.data.dto.response

import io.happytalk.api.global.data.BaseResponse

/**
 * 상담방 태그 제거 응답 DTO
 *
 * happytalk-backend 컨벤션:
 * - BaseResponse 상속
 */
class ChatRoomRemoveTagResponse : BaseResponse() {
    companion object {
        fun success(): ChatRoomRemoveTagResponse {
            return ChatRoomRemoveTagResponse().apply {
                message = "태그가 성공적으로 제거되었습니다"
            }
        }

        fun failure(msg: String): ChatRoomRemoveTagResponse {
            return ChatRoomRemoveTagResponse().apply {
                code = org.springframework.http.HttpStatus.BAD_REQUEST
                message = msg
            }
        }
    }
}