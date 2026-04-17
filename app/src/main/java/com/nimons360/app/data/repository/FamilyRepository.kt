package com.nimons360.app.data.repository

import com.nimons360.app.data.remote.api.ApiService
import com.nimons360.app.data.remote.dto.*
import com.nimons360.app.utils.NetworkResult

class FamilyRepository(private val api: ApiService) {

    suspend fun getMyFamilies(): NetworkResult<List<FamilyData>> {
        return try {
            val response = api.getMyFamilies()
            NetworkResult.Success(response.data)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to fetch your families")
        }
    }

    suspend fun getDiscoverFamilies(): NetworkResult<List<FamilyData>> {
        return try {
            val response = api.discoverFamilies()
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
}
