package io.happytalk.api.domain.chatroom.data.entity

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table

/**
 * 상담방/고객에 등록된 태그 Entity (tag_regist 테이블 매핑)
 *
 * DDD Entity:
 * - 고유 식별자 (id)
 * - 상태(필드)와 행동(메서드)을 가짐
 * - 자신의 상태 변경 책임
 */
@Table("tag_regist")
class ChatRoomTagRegistEntity(
    @Id
    @Column("id")
    val id: Long? = null,

    @Column("tag_target")
    val tagTarget: String,

    @Column("tag_type")
    val tagType: String,

    @Column("tag_ids")
    private var tagIds: String,  // var로 변경 (상태 변경 가능)

    @Column("tag_nms")
    private var tagNms: String,  // var로 변경

    @Column("reg_person")
    val regPerson: Int
) {

    companion object {
        private const val SEPARATOR = "|"
        private const val MAX_TAGS = 10
    }

    /**
     * 태그 추가 - Entity가 자신의 상태를 변경
     *
     * @return 성공 여부
     */
    fun addTag(tagId: Long, tagName: String): Boolean {
        val currentIds = if (tagIds.isBlank()) emptyList() else tagIds.split(SEPARATOR)
        val currentNames = if (tagNms.isBlank()) emptyList() else tagNms.split(SEPARATOR)

        // 비즈니스 규칙: 최대 태그 수 제한
        if (currentIds.size >= MAX_TAGS) {
            return false
        }

        // 비즈니스 규칙: 중복 체크
        if (currentIds.contains(tagId.toString())) {
            return false
        }

        // 상태 변경
        tagIds = if (tagIds.isBlank()) {
            tagId.toString()
        } else {
            "$tagIds$SEPARATOR$tagId"
        }

        tagNms = if (tagNms.isBlank()) {
            tagName
        } else {
            "$tagNms$SEPARATOR$tagName"
        }

        return true
    }

    /**
     * 태그 제거 - Entity가 자신의 상태를 변경
     */
    fun removeTag(tagId: Long): Boolean {
        val currentIds = tagIds.split(SEPARATOR).toMutableList()
        val currentNames = tagNms.split(SEPARATOR).toMutableList()

        val index = currentIds.indexOf(tagId.toString())
        if (index == -1) {
            return false
        }

        // 상태 변경
        currentIds.removeAt(index)
        currentNames.removeAt(index)

        tagIds = currentIds.joinToString(SEPARATOR)
        tagNms = currentNames.joinToString(SEPARATOR)

        return true
    }

    /**
     * 모든 태그 교체
     */
    fun replaceTags(newTagIds: List<Long>, newTagNames: List<String>): Boolean {
        if (newTagIds.size != newTagNames.size) {
            return false
        }

        if (newTagIds.size > MAX_TAGS) {
            return false
        }

        // 상태 변경
        tagIds = newTagIds.joinToString(SEPARATOR)
        tagNms = newTagNames.joinToString(SEPARATOR)

        return true
    }

    /**
     * 태그가 비어있는지 확인
     */
    fun isEmpty(): Boolean = tagIds.isBlank()

    /**
     * 현재 태그 개수
     */
    fun getTagCount(): Int =
        if (tagIds.isBlank()) 0 else tagIds.split(SEPARATOR).size

    // Getter (읽기 전용)
    fun getTagIds(): String = tagIds
    fun getTagNames(): String = tagNms
}
