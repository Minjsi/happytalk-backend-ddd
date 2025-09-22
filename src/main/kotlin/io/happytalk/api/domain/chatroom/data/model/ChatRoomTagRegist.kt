package io.happytalk.api.domain.chatroom.data.model

import io.happytalk.api.domain.chatroom.data.constant.ChatRoomConstants
import io.happytalk.api.domain.chatroom.data.constant.ChatRoomTagType
import io.happytalk.api.domain.chatroom.data.value.Tag

/**
 * 상담방 태그 등록 Domain Entity
 *
 * DDD Entity 특징:
 * - 고유 식별자 (tagTarget + tagType)
 * - 상태와 행동을 가짐
 * - 자신의 상태 변경 책임
 */
class ChatRoomTagRegist private constructor(
    val tagTarget: String,
    val tagType: ChatRoomTagType,
    private val tags: MutableSet<Tag>,
    val regPerson: Int
) {

    companion object {
        /**
         * 새로운 태그 등록 생성
         */
        fun create(
            tagTarget: String,
            tagType: ChatRoomTagType,
            regPerson: Int
        ): ChatRoomTagRegist {
            return ChatRoomTagRegist(
                tagTarget = tagTarget,
                tagType = tagType,
                tags = mutableSetOf(),
                regPerson = regPerson
            )
        }

        /**
         * 기존 데이터에서 복원
         */
        fun restore(
            tagTarget: String,
            tagType: ChatRoomTagType,
            tagIds: String,
            tagNms: String,
            regPerson: Int
        ): ChatRoomTagRegist {
            val tags = Tag.fromDelimitedString(tagIds, tagNms)
            return ChatRoomTagRegist(
                tagTarget = tagTarget,
                tagType = tagType,
                tags = tags.toMutableSet(),
                regPerson = regPerson
            )
        }
    }

    // ========== Entity의 행동 (상태 변경 책임) ==========

    /**
     * 태그 추가
     * Entity가 자신의 비즈니스 규칙과 상태 변경을 관리
     */
    fun addTag(tag: Tag): Result<Unit> {
        // 비즈니스 규칙: 최대 태그 수 제한
        if (tags.size >= ChatRoomConstants.MAX_TAGS_PER_ROOM) {
            return Result.failure(
                IllegalStateException("최대 ${ChatRoomConstants.MAX_TAGS_PER_ROOM}개 태그만 가능")
            )
        }

        // 비즈니스 규칙: 중복 방지
        if (tags.any { it.id == tag.id }) {
            return Result.failure(
                IllegalArgumentException("이미 등록된 태그: ${tag.name}")
            )
        }

        tags.add(tag)
        return Result.success(Unit)
    }

    /**
     * 태그 제거
     */
    fun removeTag(tagId: Long): Result<Unit> {
        val tag = tags.find { it.id == tagId }
            ?: return Result.failure(
                IllegalArgumentException("존재하지 않는 태그 ID: $tagId")
            )

        tags.remove(tag)
        return Result.success(Unit)
    }

    /**
     * 모든 태그 교체
     */
    fun replaceTags(newTags: Set<Tag>): Result<Unit> {
        if (newTags.size > ChatRoomConstants.MAX_TAGS_PER_ROOM) {
            return Result.failure(
                IllegalStateException("최대 ${ChatRoomConstants.MAX_TAGS_PER_ROOM}개 태그만 가능")
            )
        }

        tags.clear()
        tags.addAll(newTags)
        return Result.success(Unit)
    }

    /**
     * 태그가 비어있는지 확인
     */
    fun isEmpty(): Boolean = tags.isEmpty()

    /**
     * 태그 개수
     */
    fun getTagCount(): Int = tags.size

    // ========== Getter (읽기 전용) ==========

    fun getTags(): Set<Tag> = tags.toSet()

    fun getTagIds(): String = Tag.toDelimitedIds(tags)

    fun getTagNames(): String = Tag.toDelimitedNames(tags)
}