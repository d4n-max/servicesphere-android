package com.servicesphere.handyman

object BusinessSpecialization {
    const val HANDYMAN_MAINTENANCE = "HANDYMAN_MAINTENANCE"
    const val GENERAL_FIELD_SERVICE = "GENERAL_FIELD_SERVICE"
    fun isHandyman(value: String?) = value == HANDYMAN_MAINTENANCE
}
