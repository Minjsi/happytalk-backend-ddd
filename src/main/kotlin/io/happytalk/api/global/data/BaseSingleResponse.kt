package io.happytalk.api.global.data

/**
 * 공통 응답 객체 (happytalk-backend 스타일)
 */
open class BaseSingleResponse<T> {
    var code: Any? = null

    var timestamp: Long = System.currentTimeMillis().floorDiv(1000)

    var message: String? = null

    var data: T? = null
}
