package com.zoonza.wishfy.village.internal.domain

enum class VillageType {
    PERSONAL,
    OFFICIAL;

    fun allows(visibility: VillageVisibility): Boolean = when (this) {
        PERSONAL -> true
        OFFICIAL -> visibility != VillageVisibility.FRIENDS_ONLY
    }
}
