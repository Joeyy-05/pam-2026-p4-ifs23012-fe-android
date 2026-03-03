package org.delcom.pam_p4_ifs23012.network.headsets.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23012.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23012.network.headsets.data.*

interface IHeadsetRepository {
    suspend fun getAllHeadsets(search: String? = null): ResponseMessage<ResponseHeadsets?>
    suspend fun postHeadset(nama: RequestBody, merk: RequestBody, deskripsi: RequestBody, harga: RequestBody, file: MultipartBody.Part): ResponseMessage<ResponseHeadsetAdd?>
    suspend fun getHeadsetById(headsetId: String): ResponseMessage<ResponseHeadset?>
    suspend fun putHeadset(headsetId: String, nama: RequestBody, merk: RequestBody, deskripsi: RequestBody, harga: RequestBody, file: MultipartBody.Part? = null): ResponseMessage<String?>
    suspend fun deleteHeadset(headsetId: String): ResponseMessage<String?>
}