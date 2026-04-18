package com.nimons360.app.data.repository

import com.nimons360.app.data.local.dao.FamilyDao
import com.nimons360.app.data.local.entity.PinnedFamily
import com.nimons360.app.data.remote.api.ApiService
import com.nimons360.app.data.remote.dto.*
import com.nimons360.app.utils.NetworkResult
import kotlinx.coroutines.flow.Flow

class FamilyRepository(
    private val api: ApiService,
    private val dao: FamilyDao
) {

    suspend fun getAllFamilies(page: Int? = null, pageSize: Int? = null): NetworkResult<List<FamilyData>> {
        return try {
            val response = api.getFamilies(page, pageSize)
            NetworkResult.Success(response.data)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to fetch all families")
        }
    }

    suspend fun getMyFamilies(): NetworkResult<List<FamilyData>> {
        return try {
            val response = api.getMyFamilies()
            NetworkResult.Success(response.data)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to fetch your families")
        }
    }

    suspend fun getDiscoverFamilies(page: Int? = null, pageSize: Int? = null): NetworkResult<List<FamilyData>> {
        return try {
            val response = api.discoverFamilies(page, pageSize)
            NetworkResult.Success(response.data)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to fetch discover families")
        }
    }

    suspend fun getFamilyDetail(id: Int): NetworkResult<FamilyData> {
        return try {
            val response = api.getFamilyDetail(id)
            NetworkResult.Success(response.data)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to fetch family detail")
        }
    }

    suspend fun createFamily(name: String, iconUrl: String): NetworkResult<FamilyData> {
        return try {
            val response = api.createFamily(CreateFamilyRequest(name, iconUrl))
            NetworkResult.Success(response.data)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to create family")
        }
    }

    suspend fun joinFamily(familyId: Int, familyCode: String): NetworkResult<Boolean> {
        return try {
            api.joinFamily(JoinFamilyRequest(familyId, familyCode))
            NetworkResult.Success(true)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to join family")
        }
    }

    suspend fun leaveFamily(familyId: Int): NetworkResult<Boolean> {
        return try {
            api.leaveFamily(LeaveFamilyRequest(familyId))
            NetworkResult.Success(true)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to leave family")
        }
    }

    // Room Database Operations
    fun getPinnedFamilies(): Flow<List<PinnedFamily>> = dao.getAllPinned()

    suspend fun togglePin(family: FamilyData) {
        if (dao.isPinned(family.id)) {
            dao.delete(PinnedFamily(family.id, family.name, family.iconUrl))
        } else {
            dao.insert(PinnedFamily(family.id, family.name, family.iconUrl))
        }
    }

    suspend fun isPinned(familyId: Int): Boolean = dao.isPinned(familyId)
}
