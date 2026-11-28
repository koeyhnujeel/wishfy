package com.zoonza.wishfy.auth.internal.fake

import com.zoonza.wishfy.auth.internal.application.port.out.AccessTokenProvider

class FakeAccessTokenProvider : AccessTokenProvider {
    override fun generateAccessToken(memberId: Long, role: String): String = "access:$memberId:$role"
}
