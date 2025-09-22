package io.happytalk.api.domain.chatroom.data.entity

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table

/**
 * 태그 Entity (tag 테이블 매핑)
 */
@Table("tag")
data class ChatRoomTagEntity(
    @Id
    @Column("id")
    val id: Int? = null,

    @Column("site_id")
    val siteId: Long,

    @Column("tag")
    val tag: String,

    @Column("use")
    val use: String = "Y",

    @Column("favorite")
    val favorite: String = "0"
)