package com.zoonza.wishfy.config.web

import com.zoonza.wishfy.common.web.CurrentMemberId
import org.springframework.core.MethodParameter
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer

/**
 * 인증된 사용자의 이름(액세스 토큰의 subject)을 회원 id로 변환한다.
 *
 * 인증 정보가 없으면 Spring Security 예외를 던진다. 이 예외는 ExceptionTranslationFilter가
 * AuthenticationEntryPoint로 넘기므로, 다른 인증 실패와 같은 401 응답이 나간다.
 */
class CurrentMemberIdArgumentResolver : HandlerMethodArgumentResolver {

    override fun supportsParameter(parameter: MethodParameter): Boolean =
        parameter.hasParameterAnnotation(CurrentMemberId::class.java)

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?
    ): Long {
        val authentication = SecurityContextHolder.getContext().authentication
            ?.takeIf { it.isAuthenticated && it !is AnonymousAuthenticationToken }
            ?: throw AuthenticationCredentialsNotFoundException("인증 정보가 없습니다.")

        return authentication.name.toLong()
    }
}
