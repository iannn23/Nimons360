package com.example.ms1_k03_pet.data.model

data class Family(
    val id: Int,
    val name: String,
    val iconUrl: String,
    val familyCode: String? = null,
    val isMember: Boolean? = null,
    val createdAt: String? = null,
    val members: List<FamilyMember>? = null
)

data class FamilyMember(
    val id: Int? = null,
    val fullName: String,
    val email: String,
    val joinedAt: String? = null
)

data class ApiResponse<T>(
    val data: T
)