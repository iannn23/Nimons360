package com.example.ms1_k03_pet.data.repository

import com.example.ms1_k03_pet.data.api.ApiService
import com.example.ms1_k03_pet.data.local.PinnedFamily
import com.example.ms1_k03_pet.data.local.PinnedFamilyDao
import com.example.ms1_k03_pet.data.model.Family
import kotlinx.coroutines.flow.Flow

class FamilyRepository(
    private val api: ApiService,
    private val dao: PinnedFamilyDao
) {
    suspend fun getAllFamilies(token: String) = api.getAllFamilies(token)
    suspend fun getMyFamilies(token: String) = api.getMyFamilies(token)
    suspend fun discoverFamilies(token: String) = api.discoverFamilies(token)
    suspend fun getFamilyDetail(token: String, id: Int) = api.getFamilyDetail(token, id)

    suspend fun createFamily(token: String, name: String, iconUrl: String) =
        api.createFamily(token, mapOf("name" to name, "iconUrl" to iconUrl))

    suspend fun joinFamily(token: String, id: Int, code: String) =
        api.joinFamily(token, mapOf("familyId" to id, "code" to code))

    suspend fun leaveFamily(token: String, id: Int) =
        api.leaveFamily(token, mapOf("familyId" to id))

    fun getPinnedFamilies(): Flow<List<PinnedFamily>> = dao.getAllPinned()

    suspend fun togglePin(family: Family) {
        val isAlreadyPinned = dao.isPinned(family.id)
        val entity = PinnedFamily(family.id, family.name, family.iconUrl ?: "")
        if (isAlreadyPinned) dao.unpinFamily(entity) else dao.pinFamily(entity)
    }
}