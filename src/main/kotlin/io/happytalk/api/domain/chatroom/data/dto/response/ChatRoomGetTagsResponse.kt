package io.happytalk.api.domain.chatroom.data.dto.response

import io.happytalk.api.global.data.BaseListResponse

/**
 * 상담방 태그 목록 조회 응답 DTO
 *
 * happytalk-backend 컨벤션:
 * - BaseListResponse 상속
 * - Response DTO는 {도메인}{메서드}Response 패턴
 */
class ChatRoomGetTagsResponse : BaseListResponse<ChatRoomTagInfo>() {
    companion object {
        fun empty(): ChatRoomGetTagsResponse {
            return ChatRoomGetTagsResponse().apply {
                data = emptyList()
                total = 0
            }
        }

        fun of(tags: List<ChatRoomTagInfo>): ChatRoomGetTagsResponse {
            return ChatRoomGetTagsResponse().apply {
                data = tags
                total = tags.size
            }
        }
    }
}