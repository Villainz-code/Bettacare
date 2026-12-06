package com.bettacare.data.model

import androidx.annotation.DrawableRes

data class BettaFish(
    val id: String,
    val name: String,
    val category: String,
    val scientificName: String = "",
    val grade: String = "Grade A+",
    val rating: Double = 4.9,
    val price: Long = 450000,
    val volumeReq: String = "Soliter 3-5L",
    val difficulty: String = "Pemula Ramah",
    val phIdeal: String = "6.5 - 7.5",
    val tempIdeal: String = "26°C - 28°C",
    val dietIdeal: String = "Pelet Pro + Cacing Sutra / Jentik",
    val originDesc: String = "",
    val physicalTraits: String = "",
    val colorPattern: String = "",
    val temperament: String = "",
    val geneticDiagnosis: String = "",
    val isFavorite: Boolean = false,
    val inCollection: Boolean = false,
    val collectionStatus: String? = null,
    @DrawableRes val imageRes: Int? = null
)

data class EducationArticle(
    val id: String,
    val title: String,
    val category: String,
    val readTime: String,
    val summary: String,
    val fullContent: String = "",
    val isAlert: Boolean = false
)

data class UserProfile(
    val username: String = "Aquarist BettaCare",
    val registryId: String = "BC-OFFLINE-2026",
    val memberTier: String = "Aquarist Offline",
    val avatarEmoji: String = "🐠"
)
