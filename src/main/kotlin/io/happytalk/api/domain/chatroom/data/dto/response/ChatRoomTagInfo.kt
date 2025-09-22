package io.happytalk.api.domain.chatroom.data.dto.response

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * 태그 정보 DTO (리스트용)
 *
 * happytalk-backend 컨벤션에 따라 data 내부 구조
 */
data class ChatRoomTagInfo(
    @JsonProperty("tagId")
    val tagId: Long,

    @JsonProperty("tagName")
    val tagName: String,

    @JsonProperty("chatRoomId")
    val chatRoomId: Long? = null
)