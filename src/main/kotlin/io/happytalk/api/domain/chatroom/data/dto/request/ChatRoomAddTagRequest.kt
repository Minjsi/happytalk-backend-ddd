package io.happytalk.api.domain.chatroom.data.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

/**
 * 상담방 태그 추가 요청 DTO
 *
 * happytalk-backend 컨벤션:
 * - Request DTO는 {도메인}{메서드}Request 패턴
 * - JSON은 카멜케이스 사용
 */
data class ChatRoomAddTagRequest(
    @field:NotNull(message = "상담방 ID는 필수입니다")
    @field:Positive(message = "상담방 ID는 양수여야 합니다")
    @JsonProperty("chatRoomId")
    val chatRoomId: Long,

    @field:NotBlank(message = "태그명은 필수입니다")
    @JsonProperty("tagName")
    val tagName: String,
) {
    /**
     * 태그명 정규화
     * - 앞뒤 공백 제거
     * - '#'로 시작하지 않으면 앞에 '#' 추가
     *
     * @return 정규화된 태그명
     */
    fun normalizeTagName(): String {
        val trimmed = tagName.trim()
        return if (trimmed.startsWith("#")) trimmed else "#$trimmed"
    }
}