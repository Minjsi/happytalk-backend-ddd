package io.happytalk.api.domain.chatroom.data.mapper

import io.happytalk.api.domain.chatroom.data.dto.response.ChatRoomGetTagsResponse
import io.happytalk.api.domain.chatroom.data.dto.response.ChatRoomTagInfo
import io.happytalk.api.domain.chatroom.data.entity.ChatRoomTagRegistEntity
import io.happytalk.api.domain.chatroom.data.model.ChatRoomAggregate
import io.happytalk.api.domain.chatroom.data.value.Tag

/**
 * ChatRoom Mapper
 *
 * happytalk-backend 컨벤션:
 * - 확장 함수 기반 Mapper
 * - toDto(), toEntity() 명명 규칙
 */
object ChatRoomMapper {

    /**
     * Tag Value Object -> DTO 변환
     */
    fun Tag.toDto(chatRoomId: Long? = null): ChatRoomTagInfo {
        return ChatRoomTagInfo(
            tagId = this.id,
            tagName = this.name,
            chatRoomId = chatRoomId
        )
    }

    /**
     * Tag 목록 -> DTO 변환
     */
    fun Set<Tag>.toDto(chatRoomId: Long? = null): List<ChatRoomTagInfo> {
        return this.map { it.toDto(chatRoomId) }
    }

    /**
     * Aggregate -> 태그 목록 응답 DTO 변환
     */
    fun ChatRoomAggregate.toTagsResponse(): ChatRoomGetTagsResponse {
        val tags = this.getTags()
        return ChatRoomGetTagsResponse.of(
            tags.toDto(this.id.value)
        )
    }

    /**
     * TagRegistEntity -> 태그 목록 응답 DTO 변환
     */
    fun ChatRoomTagRegistEntity.toTagsResponse(chatRoomId: Long): ChatRoomGetTagsResponse {
        val tagIds = if (this.getTagIds().isBlank()) emptyList()
            else this.getTagIds().split("|")
        val tagNames = if (this.getTagNames().isBlank()) emptyList()
            else this.getTagNames().split("|")

        val tags = tagIds.zip(tagNames).map { (id, name) ->
            ChatRoomTagInfo(
                tagId = id.toLong(),
                tagName = name,
                chatRoomId = chatRoomId
            )
        }

        return ChatRoomGetTagsResponse.of(tags)
    }
}