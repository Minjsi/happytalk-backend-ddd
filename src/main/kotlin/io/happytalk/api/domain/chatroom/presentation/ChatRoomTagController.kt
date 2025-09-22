package io.happytalk.api.domain.chatroom.presentation

import io.happytalk.api.domain.chatroom.application.ChatRoomTagRegistService
import io.happytalk.api.domain.chatroom.data.dto.request.ChatRoomAddTagRequest
import io.happytalk.api.domain.chatroom.data.dto.request.ChatRoomRemoveTagRequest
import io.happytalk.api.domain.chatroom.data.dto.response.ChatRoomGetTagsResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * 상담방 태그 관리 Controller
 *
 * happytalk-backend 컨벤션:
 * - presentation 패키지에 Controller 배치
 * - REST API 엔드포인트 제공
 */
@RestController
@RequestMapping("/api/v1/chat-rooms")
class ChatRoomTagController(
    private val chatRoomTagService: ChatRoomTagRegistService
) {

    /**
     * 상담방 태그 목록 조회
     *
     * @param chatRoomId 상담방 ID
     * @return 태그 목록
     */
    @GetMapping("/{chatRoomId}/tags")
    suspend fun getChatRoomTags(
        @PathVariable chatRoomId: Long
    ): ResponseEntity<ChatRoomGetTagsResponse> {
        val response = chatRoomTagService.processGetChatRoomTags(chatRoomId)
        return ResponseEntity.ok(response)
    }

    /**
     * 상담방에 태그 추가 (DDD 방식)
     *
     * 기존 API와 별도로 v2 엔드포인트 제공 (점진적 마이그레이션)
     *
     * @param request 태그 추가 요청
     * @return 성공/실패 메시지
     */
    @PostMapping("/v2/tags")
    suspend fun addTagToChatRoom(
        @Valid @RequestBody request: ChatRoomAddTagRequest,
        @RequestHeader("X-Site-Id") siteId: Long,
        @RequestHeader("X-Manager-Id") managerId: Int
    ): Any {

        val result = chatRoomTagService.processAddTagToChatRoom(
            request = request,
            siteId = siteId,
            managerId = managerId
        )

        return if (result.success()) {
            ResponseEntity.ok(
                mapOf(
                    "success" to true,
                    "message" to result.getOrNull()
                )
            )
        } else {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                mapOf(
                    "success" to false,
                    "message" to (result.exceptionOrNull()?.message ?: "알 수 없는 오류")
                )
            )
        }
    }

    /**
     * 상담방에서 태그 제거 (DDD 방식)
     *
     * @param request 태그 제거 요청
     * @return 성공/실패 메시지
     */
    @DeleteMapping("/v2/tags")
    suspend fun removeTagFromChatRoom(
        @Valid @RequestBody request: ChatRoomRemoveTagRequest
    ): Any {

        val result = chatRoomTagService.processRemoveTagFromChatRoom(request)

        return if (result.isSuccess) {
            ResponseEntity.ok(
                mapOf(
                    "success" to true,
                    "message" to result.getOrNull()
                )
            )
        } else {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                mapOf(
                    "success" to false,
                    "message" to (result.exceptionOrNull()?.message ?: "알 수 없는 오류")
                )
            )
        }
    }

    /**
     * 기존 API 엔드포인트 (Legacy - 호환성 유지)
     *
     * @Deprecated 새 기능은 v2 엔드포인트 사용
     */
    @PostMapping("/{chatRoomId}/tags/legacy")
    @Deprecated("Use v2 endpoints", ReplaceWith("/v2/tags"))
    suspend fun addTagLegacy(
        @PathVariable chatRoomId: Long,
        @RequestParam tagName: String,
        @RequestHeader("X-Site-Id") siteId: Long,
        @RequestHeader("X-Manager-Id") managerId: Int
    ): ResponseEntity<Map<String, Any>> {

        // 기존 Service 메서드 호출 (점진적 마이그레이션)
        val result = chatRoomTagService.processUpdateTagRegistLegacy(
            tagTarget = chatRoomId.toString(),
            tagType = io.happytalk.api.domain.chatroom.data.constant.ChatRoomTagType.ROOM,
            tagId = 0L,
            tagName = tagName,
            siteId = siteId,
            managerId = managerId
        )

        return ResponseEntity.ok(
            mapOf(
                "success" to result.isSuccess,
                "message" to "Legacy API - Please migrate to v2"
            )
        )
    }
}