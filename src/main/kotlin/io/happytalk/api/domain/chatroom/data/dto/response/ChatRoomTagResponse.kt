package io.happytalk.api.domain.chatroom.data.dto.response

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * 태그 정보 응답 DTO
 */
data class ChatRoomTagResponse(
    @JsonProperty("tagId")
    val tagId: Long,

    @JsonProperty("tagName")
    val tagName: String
)