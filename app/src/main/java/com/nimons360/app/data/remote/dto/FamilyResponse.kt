package com.nimons360.app.data.remote.dto

data class FamilyResponse(
    val data: List<FamilyData>
)

data class FamilyDetailResponse(
    val data: FamilyData
)

data class FamilyData(
    val id: Int,
    val name: String,
    val iconUrl: String,
    val familyCode: String? = null,
    val isMember: Boolean? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val members: List<MemberDto>? = null
)

data class MemberDto(
    val id: Int? = null,
    val fullName: String,
    val email: String,
    val joinedAt: String? = null
)

data class JoinFamilyRequest(
    val familyId: Int,
    val familyCode: String
)

data class LeaveFamilyRequest(
    val familyId: Int
)

data class CreateFamilyRequest(
    val name: String,
    val iconUrl: String
)
