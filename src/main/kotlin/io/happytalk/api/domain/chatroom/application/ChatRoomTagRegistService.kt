package io.happytalk.api.domain.chatroom.application

import io.happytalk.api.domain.chatroom.data.constant.ChatRoomTagType
import io.happytalk.api.domain.chatroom.data.dto.request.ChatRoomAddTagRequest
import io.happytalk.api.domain.chatroom.data.dto.request.ChatRoomRemoveTagRequest
import io.happytalk.api.domain.chatroom.data.dto.response.ChatRoomAddTagResponse
import io.happytalk.api.domain.chatroom.data.dto.response.ChatRoomGetTagsResponse
import io.happytalk.api.domain.chatroom.data.dto.response.ChatRoomRemoveTagResponse
import io.happytalk.api.domain.chatroom.data.entity.ChatRoomTagEntity
import io.happytalk.api.domain.chatroom.data.entity.ChatRoomTagRegistEntity
import io.happytalk.api.domain.chatroom.data.mapper.ChatRoomMapper.toTagsResponse
import io.happytalk.api.domain.chatroom.infrastructure.ChatRoomTagRegistRepository
import io.happytalk.api.domain.chatroom.infrastructure.ChatRoomTagRepository
import org.springframework.stereotype.Service

/**
 * 상담방 태그 Application Service
 *
 * DDD 적용 포인트:
 * 1. 비즈니스 로직은 Domain Model(ChatRoomAggregate)에 위임
 * 2. Service는 Use Case 조율만 담당
 * 3. 트랜잭션 관리 및 외부 시스템 연동
 *
 * happytalk-backend 컨벤션:
 * - processXxx 메서드명 패턴
 */
@Service
class ChatRoomTagRegistService(
    private val tagRepository: ChatRoomTagRepository,
    private val tagRegistRepository: ChatRoomTagRegistRepository
) {

    /**
     * 상담방 태그 목록 조회 (DDD Entity 방식)
     *
     * @param chatRoomId 상담방 ID
     * @return 태그 목록 응답
     */
    suspend fun processGetChatRoomTags(
        chatRoomId: Long
    ): ChatRoomGetTagsResponse {

        // Entity 직접 조회
        val tagRegistEntity = tagRegistRepository.selectTagRegistByTagTargetAndTagType(
            tagTarget = chatRoomId.toString(),
            tagType = ChatRoomTagType.ROOM
        )

        // Entity가 없으면 빈 응답
        if (tagRegistEntity == null) {
            return ChatRoomGetTagsResponse.empty()
        }

        // Entity -> Response 변환
        return tagRegistEntity.toTagsResponse(chatRoomId)
    }

    /**
     * 상담방에 태그 추가 (진짜 DDD 방식)
     *
     * 핵심: Entity가 자신의 상태를 직접 관리
     *
     * @param request 태그 추가 요청
     * @param siteId 사이트 ID
     * @param managerId 매니저 ID
     * @return BaseResponse 형태의 응답
     */
    suspend fun processAddTagToChatRoom(
        request: ChatRoomAddTagRequest,
        siteId: Long,
        managerId: Int
    ): ChatRoomAddTagResponse {

        // 요청온 request tagName에 대해 tag 테이블에서 존재 여부 조회
        val normalizedTagName = request.normalizeTagName()

        // 1. Entity 조회 (DB Entity 직접 사용)
        val tagRegistEntity = tagRegistRepository.selectTagRegistByTagTargetAndTagType(
            tagTarget = request.chatRoomId.toString(),
            tagType = ChatRoomTagType.ROOM
        ) ?: ChatRoomTagRegistEntity(
            tagTarget = request.chatRoomId.toString(),
            tagType = ChatRoomTagType.ROOM.value,
            tagIds = "",
            tagNms = "",
            regPerson = managerId
        )

        // 2. 태그 조회 또는 생성
        val tagEntity: ChatRoomTagEntity

        if (request.tagId != null) {
            // tagId로 조회
            val existing = tagRepository.selectTagById(request.tagId)
            if (existing != null) {
                tagEntity = existing
            } else {
                // 없으면 새로 생성
                tagEntity = ChatRoomTagEntity(
                    siteId = siteId,
                    tag = request.tagName ?: "태그_${request.tagId}",
                    use = "Y",
                    favorite = "0"
                )
                tagEntity.id = tagRepository.insertTag(tagEntity)
            }
        } else {
            // tagName으로 조회
            val existing = tagRepository.selectTagByNameAndSiteId(request.tagName!!, siteId)
            if (existing != null) {
                tagEntity = existing
            } else {
                // 없으면 새로 생성
                tagEntity = ChatRoomTagEntity(
                    siteId = siteId,
                    tag = request.tagName,
                    use = "Y",
                    favorite = "0"
                )
                tagEntity.id = tagRepository.insertTag(tagEntity)
            }
        }

        val tagId = tagEntity.id!!
        val tagName = tagEntity.tag

        // 3. 🎯 Entity가 직접 자신의 상태를 변경!
        val success = tagRegistEntity.addTag(tagId, tagName)

        if (!success) {
            return ChatRoomAddTagResponse.failure("태그 추가 실패: 최대 개수 초과 또는 중복")
        }

        // 4. 변경된 Entity를 저장
        if (tagRegistEntity.id == null) {
            // 신규 생성
            tagRegistRepository.insertTagRegist(tagRegistEntity)
        } else {
            // 기존 수정
            tagRegistRepository.updateTagRegist(tagRegistEntity)
        }

        return ChatRoomAddTagResponse.success(tagId, tagName)
    }

    /**
     * 상담방에서 태그 제거 (진짜 DDD 방식)
     *
     * @param request 태그 제거 요청
     * @return BaseResponse 형태의 응답
     */
    suspend fun processRemoveTagFromChatRoom(
        request: ChatRoomRemoveTagRequest
    ): ChatRoomRemoveTagResponse {

        // 1. Entity 조회
        val tagRegistEntity = tagRegistRepository.selectTagRegistByTagTargetAndTagType(
            tagTarget = request.chatRoomId.toString(),
            tagType = ChatRoomTagType.ROOM
        ) ?: return ChatRoomRemoveTagResponse.failure("등록된 태그가 없습니다")

        // 2. 🎯 Entity가 직접 자신의 상태를 변경!
        val success = tagRegistEntity.removeTag(request.tagId)

        if (!success) {
            return ChatRoomRemoveTagResponse.failure("태그 제거 실패: 존재하지 않는 태그")
        }

        // 3. 변경된 Entity 처리
        if (tagRegistEntity.isEmpty()) {
            // 모든 태그가 제거된 경우 삭제
            tagRegistRepository.deleteTagRegist(
                tagTarget = request.chatRoomId.toString(),
                tagType = ChatRoomTagType.ROOM
            )
        } else {
            // 일부 태그만 제거된 경우 수정
            tagRegistRepository.updateTagRegist(tagRegistEntity)
        }

        return ChatRoomRemoveTagResponse.success()
    }

    /**
     * 기존 방식 (Legacy - 점진적 마이그레이션을 위해 유지)
     *
     * @Deprecated 새 기능은 processAddTagToChatRoom 사용
     */
    @Deprecated("Use processAddTagToChatRoom instead", ReplaceWith("processAddTagToChatRoom"))
    suspend fun processUpdateTagRegistLegacy(
        tagTarget: String,
        tagType: ChatRoomTagType,
        tagId: Long,
        tagName: String,
        siteId: Long,
        managerId: Int
    ): Result<String> {
        // TODO: 기존 100줄 if-else 로직 (점진적 마이그레이션)
        // 당분간 유지하되, 새 기능은 위의 DDD 방식 사용
        return Result.success("Legacy method - to be migrated")
    }
}