package org.delcom.pam_p4_ifs23012.network.headsets.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23012.helper.SuspendHelper
import org.delcom.pam_p4_ifs23012.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23012.network.headsets.data.*

class HeadsetRepository(private val headsetApiService: HeadsetApiService) : IHeadsetRepository {
    override suspend fun getAllHeadsets(search: String?): ResponseMessage<ResponseHeadsets?> {
        return SuspendHelper.safeApiCall { headsetApiService.getAllHeadsets(search) }
    }

    override suspend fun postHeadset(nama: RequestBody, merk: RequestBody, deskripsi: RequestBody, harga: RequestBody, file: MultipartBody.Part): ResponseMessage<ResponseHeadsetAdd?> {
        return SuspendHelper.safeApiCall { headsetApiService.postHeadset(nama, merk, deskripsi, harga, file) }
    }

    override suspend fun getHeadsetById(headsetId: String): ResponseMessage<ResponseHeadset?> {
        return SuspendHelper.safeApiCall { headsetApiService.getHeadsetById(headsetId) }
    }

    override suspend fun putHeadset(headsetId: String, nama: RequestBody, merk: RequestBody, deskripsi: RequestBody, harga: RequestBody, file: MultipartBody.Part?): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { headsetApiService.putHeadset(headsetId, nama, merk, deskripsi, harga, file) }
    }

    override suspend fun deleteHeadset(headsetId: String): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { headsetApiService.deleteHeadset(headsetId) }
    }
}