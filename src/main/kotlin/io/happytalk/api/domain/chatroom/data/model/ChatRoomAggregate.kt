package io.happytalk.api.domain.chatroom.data.model

import io.happytalk.api.domain.chatroom.data.constant.ChatRoomConstants
import io.happytalk.api.domain.chatroom.data.constant.ChatRoomStatus
import io.happytalk.api.domain.chatroom.data.constant.TagOperationResult
import io.happytalk.api.domain.chatroom.data.entity.ChatRoomTagRegistEntity
import io.happytalk.api.domain.chatroom.data.value.*

/**
 * 상담방 Aggregate Root
 *
 * DDD의 핵심 패턴인 Aggregate를 구현합니다.
 * 비즈니스 로직을 도메인 모델에 응집시켜 Rich Domain Model을 구현합니다.
 *
 * 이전: Service에 비즈니스 로직이 분산 (Anemic Domain Model)
 * 이후: Domain Model에 비즈니스 로직 응집 (Rich Domain Model)
 */
class ChatRoomAggregate private constructor(
    val id: ChatRoomId,
    val siteId: Long,
    val customerId: CustomerId,
    private var counselorId: CounselorId? = null,
    private var status: ChatRoomStatus,
    private val tags: MutableSet<Tag>
) {

    // ========== 비즈니스 로직 (도메인에 응집) ==========

    /**
     * 태그 추가
     *
     * 비즈니스 규칙:
     * 1. 최대 10개까지만 등록 가능
     * 2. 중복 태그 방지
     * 3. 종료된 상담은 수정 불가
     */
    fun addTag(newTag: Tag): TagOperationResult {
        // 비즈니스 규칙 1: 종료된 상담 체크
        if (status == ChatRoomStatus.CLOSED || status == ChatRoomStatus.CANCELLED) {
            return TagOperationResult.Failed("종료되거나 취소된 상담의 태그는 수정할 수 없습니다")
        }

        // 비즈니스 규칙 2: 최대 태그 수 제한
        if (tags.size >= ChatRoomConstants.MAX_TAGS_PER_ROOM) {
            return TagOperationResult.Failed(
                "태그는 최대 ${ChatRoomConstants.MAX_TAGS_PER_ROOM}개까지만 등록 가능합니다"
            )
        }

        // 비즈니스 규칙 3: 중복 태그 방지
        if (tags.any { it.id == newTag.id }) {
            return TagOperationResult.Failed("이미 등록된 태그입니다: ${newTag.name}")
        }

        tags.add(newTag)

        return TagOperationResult.Success(
            tagIds = Tag.toDelimitedIds(tags),
            tagNames = Tag.toDelimitedNames(tags)
        )
    }

    /**
     * 태그 제거
     */
    fun removeTag(tagId: Long): TagOperationResult {
        // 비즈니스 규칙: 종료된 상담 체크
        if (status == ChatRoomStatus.CLOSED || status == ChatRoomStatus.CANCELLED) {
            return TagOperationResult.Failed("종료되거나 취소된 상담의 태그는 수정할 수 없습니다")
        }

        val tagToRemove = tags.find { it.id == tagId }
        if (tagToRemove == null) {
            return TagOperationResult.Failed("존재하지 않는 태그입니다")
        }

        tags.remove(tagToRemove)

        return TagOperationResult.Success(
            tagIds = Tag.toDelimitedIds(tags),
            tagNames = Tag.toDelimitedNames(tags)
        )
    }

    /**
     * 태그 전체 교체
     */
    fun replaceTags(newTags: Set<Tag>): TagOperationResult {
        // 비즈니스 규칙: 종료된 상담 체크
        if (status == ChatRoomStatus.CLOSED || status == ChatRoomStatus.CANCELLED) {
            return TagOperationResult.Failed("종료되거나 취소된 상담의 태그는 수정할 수 없습니다")
        }

        // 비즈니스 규칙: 최대 태그 수 제한
        if (newTags.size > ChatRoomConstants.MAX_TAGS_PER_ROOM) {
            return TagOperationResult.Failed(
                "태그는 최대 ${ChatRoomConstants.MAX_TAGS_PER_ROOM}개까지만 등록 가능합니다"
            )
        }

        tags.clear()
        tags.addAll(newTags)

        return TagOperationResult.Success(
            tagIds = Tag.toDelimitedIds(tags),
            tagNames = Tag.toDelimitedNames(tags)
        )
    }

    /**
     * 상담사 배정
     */
    fun assignCounselor(counselorId: CounselorId): Boolean {
        if (status != ChatRoomStatus.WAITING) {
            return false
        }

        this.counselorId = counselorId
        this.status = ChatRoomStatus.IN_PROGRESS
        return true
    }

    /**
     * 상담 종료
     */
    fun close(): Boolean {
        if (status != ChatRoomStatus.IN_PROGRESS) {
            return false
        }

        status = ChatRoomStatus.CLOSED
        return true
    }

    /**
     * 상담 취소
     */
    fun cancel(): Boolean {
        if (status == ChatRoomStatus.CLOSED) {
            return false
        }

        status = ChatRoomStatus.CANCELLED
        return true
    }

    // ========== Entity 변환 메서드 ==========


    /**
     * TagRegist Entity로 변환
     */
    fun toTagRegistEntity(tagType: String, registrantId: Int): ChatRoomTagRegistEntity? {
        if (tags.isEmpty()) {
            return null
        }

        return ChatRoomTagRegistEntity(
            tagTarget = id.value.toString(),
            tagType = tagType,
            tagIds = Tag.toDelimitedIds(tags),
            tagNms = Tag.toDelimitedNames(tags),
            regPerson = registrantId
        )
    }

    // ========== Getter 메서드 ==========

    fun getTags(): Set<Tag> = tags.toSet()
    fun getStatus(): ChatRoomStatus = status
    fun getCounselorId(): CounselorId? = counselorId
}
