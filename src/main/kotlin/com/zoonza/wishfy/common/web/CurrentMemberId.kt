package com.zoonza.wishfy.common.web

/**
 * 컨트롤러 파라미터에 로그인한 회원의 id를 주입한다.
 *
 * 인증 정보가 없으면 401(AUTH-003)로 응답한다.
 */
@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class CurrentMemberId
