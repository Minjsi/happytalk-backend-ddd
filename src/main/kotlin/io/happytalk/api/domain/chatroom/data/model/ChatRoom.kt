package io.happytalk.api.domain.chatroom.data.model

import io.happytalk.api.domain.chatroom.data.constant.ChatRoomStatus
import io.happytalk.api.domain.chatroom.data.constant.ChatRoomTagType
import io.happytalk.api.domain.chatroom.data.value.*

/**
 * ChatRoom Aggregate Root
 *
 * 책임: 상담방의 핵심 비즈니스 로직 관리
 * - 상담방 상태 관리
 * - 상담사 배정
 * - 태그 등록 관리 (ChatRoomTagRegist를 포함)
 */
class ChatRoom private constructor(
    val id: ChatRoomId,
    val siteId: Long,
    val customerId: CustomerId,
    private var counselorId: CounselorId? = null,
    private var status: ChatRoomStatus,
    private var tagRegist: ChatRoomTagRegist? = null
) {

    companion object {
        /**
         * 새 상담방 생성
         */
        fun create(
            siteId: Long,
            customerId: CustomerId
        ): ChatRoom {
            return ChatRoom(
                id = ChatRoomId.generate(),
                siteId = siteId,
                customerId = customerId,
                counselorId = null,
                status = ChatRoomStatus.WAITING,
                tagRegist = null
            )
        }

        /**
         * 기존 데이터에서 복원
         */
        fun restore(
            id: ChatRoomId,
            siteId: Long,
            customerId: CustomerId,
            counselorId: CounselorId?,
            status: ChatRoomStatus,
            tagRegist: ChatRoomTagRegist?
        ): ChatRoom {
            return ChatRoom(
                id = id,
                siteId = siteId,
                customerId = customerId,
                counselorId = counselorId,
                status = status,
                tagRegist = tagRegist
            )
        }
    }

    // ========== 상담방 비즈니스 로직 ==========

    /**
     * 상담사 배정
     */
    fun assignCounselor(counselorId: CounselorId): Result<Unit> {
        if (status != ChatRoomStatus.WAITING) {
            return Result.failure(
                IllegalStateException("대기 중인 상담만 배정 가능합니다")
            )
        }

        this.counselorId = counselorId
        this.status = ChatRoomStatus.IN_PROGRESS
        return Result.success(Unit)
    }

    /**
     * 상담 종료
     */
    fun close(): Result<Unit> {
        if (status != ChatRoomStatus.IN_PROGRESS) {
            return Result.failure(
                IllegalStateException("진행 중인 상담만 종료 가능합니다")
            )
        }

        status = ChatRoomStatus.CLOSED
        return Result.success(Unit)
    }

    /**
     * 상담 취소
     */
    fun cancel(): Result<Unit> {
        if (status == ChatRoomStatus.CLOSED) {
            return Result.failure(
                IllegalStateException("이미 종료된 상담은 취소할 수 없습니다")
            )
        }

        status = ChatRoomStatus.CANCELLED
        return Result.success(Unit)
    }

    // ========== 태그 관리 (위임) ==========

    /**
     * 태그 추가
     * ChatRoomTagRegist Entity에게 위임
     */
    fun addTag(tag: Tag, managerId: Int): Result<Unit> {
        // 상담방 수준의 비즈니스 규칙
        if (!canModifyTags()) {
            return Result.failure(
                IllegalStateException("종료되거나 취소된 상담은 태그를 수정할 수 없습니다")
            )
        }

        // TagRegist가 없으면 생성
        if (tagRegist == null) {
            tagRegist = ChatRoomTagRegist.create(
                tagTarget = id.value.toString(),
                tagType = ChatRoomTagType.ROOM,
                regPerson = managerId
            )
        }

        // TagRegist Entity에게 태그 추가 위임
        return tagRegist!!.addTag(tag)
    }

    /**
     * 태그 제거
     */
    fun removeTag(tagId: Long): Result<Unit> {
        if (!canModifyTags()) {
            return Result.failure(
                IllegalStateException("종료되거나 취소된 상담은 태그를 수정할 수 없습니다")
            )
        }

        if (tagRegist == null) {
            return Result.failure(
                IllegalStateException("등록된 태그가 없습니다")
            )
        }

        val result = tagRegist!!.removeTag(tagId)

        // 모든 태그가 제거되면 tagRegist도 null로
        if (result.isSuccess && tagRegist!!.isEmpty()) {
            tagRegist = null
        }

        return result
    }

    /**
     * 태그 수정 가능 여부
     */
    private fun canModifyTags(): Boolean {
        return status != ChatRoomStatus.CLOSED && status != ChatRoomStatus.CANCELLED
    }

    // ========== Getter ==========

    fun getStatus(): ChatRoomStatus = status
    fun getCounselorId(): CounselorId? = counselorId
    fun getTagRegist(): ChatRoomTagRegist? = tagRegist
}