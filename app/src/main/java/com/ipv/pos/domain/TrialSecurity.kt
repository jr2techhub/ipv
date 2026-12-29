package com.ipv.pos.domain

import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.data.db.SchemaMetaEntity

class TrialSecurity(private val db: IpvDatabase) {
    companion object {
        const val TRIAL_DAYS = 14L
        const val TRIAL_DURATION_MS = TRIAL_DAYS * 24L * 60L * 60L * 1000L
    }

    suspend fun getOrInitFirstBoot(): Long {
        val dao = db.systemDao()
        dao.meta("first_boot_at")?.toLongOrNull()?.let { return it }
        val now = System.currentTimeMillis()
        dao.upsertMeta(SchemaMetaEntity("first_boot_at", now.toString()))
        return now
    }

    suspend fun checkTrialStatus(nowMs: Long, hasValidPremiumLicense: Boolean): TrialStatus {
        if (hasValidPremiumLicense) return TrialStatus.LicensedPremium

        val firstBoot = getOrInitFirstBoot()
        if (nowMs < firstBoot) {
            return TrialStatus.ClockTampered // System clock set backwards

        }

        val elapsed = nowMs - firstBoot
        val remainingMs = TRIAL_DURATION_MS - elapsed

        return if (remainingMs > 0) {
            TrialStatus.InTrial(remainingDays = (remainingMs / (24 * 60 * 60 * 1000L)).toInt() + 1)
        } else {
            TrialStatus.TrialExpired
        }
    }
}

sealed interface TrialStatus {
    data class InTrial(val remainingDays: Int) : TrialStatus
    data object TrialExpired : TrialStatus
    data object ClockTampered : TrialStatus
    data object LicensedPremium : TrialStatus
}
