package com.zoonza.wishfy.village.internal.fake

import org.springframework.context.ApplicationEventPublisher

/**
 * 발행된 이벤트를 기록만 하는 테스트용 발행기.
 */
class RecordingEventPublisher : ApplicationEventPublisher {
    val events = mutableListOf<Any>()

    override fun publishEvent(event: Any) {
        events.add(event)
    }
}
