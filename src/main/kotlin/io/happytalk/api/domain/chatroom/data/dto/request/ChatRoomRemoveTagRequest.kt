package io.happytalk.api.domain.chatroom.data.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

/**
 * 상담방 태그 제거 요청 DTO
 */
data class ChatRoomRemoveTagRequest(
    @field:NotNull(message = "상담방 ID는 필수입니다")
    @field:Positive(message = "상담방 ID는 양수여야 합니다")
    @JsonProperty("chatRoomId")
    val chatRoomId: Long,

    @field:NotNull(message = "태그 ID는 필수입니다")
    @field:Positive(message = "태그 ID는 양수여야 합니다")
    @JsonProperty("tagId")
    val tagId: Long
)