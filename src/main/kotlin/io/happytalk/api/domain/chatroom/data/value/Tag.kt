package io.happytalk.api.domain.chatroom.data.value

import io.happytalk.api.domain.chatroom.data.constant.ChatRoomConstants

/**
 * 태그 Value Object
 *
 * 불변 객체로 태그의 비즈니스 규칙을 캡슐화합니다.
 * DDD의 Value Object 패턴을 적용하여 도메인 개념을 표현합니다.
 */
data class Tag(
    val id: Long,
    val name: String
) {
    init {
        require(id > 0) {
            "태그 ID는 양수여야 합니다"
        }
        require(name.trim().isNotEmpty()) {
            "태그명은 필수입니다"
        }
        require(name.length in ChatRoomConstants.MIN_TAG_NAME_LENGTH..ChatRoomConstants.MAX_TAG_NAME_LENGTH) {
            "태그명은 ${ChatRoomConstants.MIN_TAG_NAME_LENGTH}-${ChatRoomConstants.MAX_TAG_NAME_LENGTH}자여야 합니다"
        }
    }

    companion object {
        /**
         * 태그 목록을 파이프(|) 구분자로 연결된 문자열로 변환
         */
        fun toDelimitedIds(tags: Collection<Tag>): String {
            return tags.joinToString(ChatRoomConstants.TAG_SEPARATOR) { it.id.toString() }
        }

        /**
         * 태그 이름 목록을 파이프(|) 구분자로 연결된 문자열로 변환
         */
        fun toDelimitedNames(tags: Collection<Tag>): String {
            return tags.joinToString(ChatRoomConstants.TAG_SEPARATOR) { it.name }
        }

        /**
         * 파이프(|) 구분자로 연결된 문자열을 파싱하여 태그 목록 생성
         */
        fun fromDelimitedString(tagIds: String?, tagNames: String?): Set<Tag> {
            if (tagIds.isNullOrBlank() || tagNames.isNullOrBlank()) {
                return emptySet()
            }

            val ids = tagIds.split(ChatRoomConstants.TAG_SEPARATOR).filter { it.isNotBlank() }
            val names = tagNames.split(ChatRoomConstants.TAG_SEPARATOR).filter { it.isNotBlank() }

            return ids.zip(names).map { (id, name) ->
                Tag(id.toLong(), name)
            }.toSet()
        }
    }
}