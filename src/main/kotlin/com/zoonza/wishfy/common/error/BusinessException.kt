package com.zoonza.wishfy.common.error

/**
 * detail은 로그에만 남는다. 클라이언트에는 errorCode의 메시지만 응답한다.
 */
class BusinessException(
    val errorCode: ErrorCode,
    detail: String? = null
) : RuntimeException(detail ?: errorCode.message) {
}