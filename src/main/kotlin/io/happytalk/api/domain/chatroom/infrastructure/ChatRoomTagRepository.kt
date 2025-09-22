package io.happytalk.api.domain.chatroom.infrastructure

import io.happytalk.api.domain.chatroom.data.entity.ChatRoomTagEntity
import org.springframework.stereotype.Repository

/**
 * 태그 Repository
 */
@Repository
class ChatRoomTagRepository {

    /**
     * 태그 단건 조회
     */
    suspend fun selectTagById(tagId: Long): ChatRoomTagEntity? {
        // TODO: R2DBC DatabaseClient를 사용한 실제 구현
        return null
    }

    /**
     * 사이트별 태그 목록 조회
     */
    suspend fun selectTagsBySiteId(siteId: Long): List<ChatRoomTagEntity> {
        // TODO: R2DBC DatabaseClient를 사용한 실제 구현
        return emptyList()
    }

    /**
     * 태그명으로 조회
     */
    suspend fun selectTagByNameAndSiteId(tagName: String, siteId: Long): ChatRoomTagEntity? {
        // TODO: R2DBC DatabaseClient를 사용한 실제 구현
        // 예시:
        // return databaseClient.sql("""
        //     SELECT * FROM tag
        //     WHERE site_id = :siteId
        //     AND tag = :tagName
        //     AND use = 'Y'
        // """)
        // .bind("siteId", siteId)
        // .bind("tagName", tagName)
        // .mapTo(ChatRoomTagEntity::class.java)
        // .awaitSingleOrNull()

        return null
    }

    /**
     * 태그 등록
     */
    suspend fun insertTag(entity: ChatRoomTagEntity): Int {
        // TODO: R2DBC DatabaseClient를 사용한 실제 구현
        return 1 // 임시 반환값
    }

    /**
     * 태그 수정
     */
    suspend fun updateTag(entity: ChatRoomTagEntity): Int {
        // TODO: R2DBC DatabaseClient를 사용한 실제 구현
        return 1 // 임시 반환값
    }
}