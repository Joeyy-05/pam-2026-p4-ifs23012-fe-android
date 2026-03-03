package org.delcom.pam_p4_ifs23012.network.headsets.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23012.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23012.network.headsets.data.ResponseHeadset
import org.delcom.pam_p4_ifs23012.network.headsets.data.ResponseHeadsetAdd
import org.delcom.pam_p4_ifs23012.network.headsets.data.ResponseHeadsets
import retrofit2.http.*

interface HeadsetApiService {
    @GET("headsets")
    suspend fun getAllHeadsets(
        @Query("search") search: String? = null
    ): ResponseMessage<ResponseHeadsets?>

    @Multipart
    @POST("/headsets")
    suspend fun postHeadset(
        @Part("nama") nama: RequestBody,
        @Part("merk") merk: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part file: MultipartBody.Part
    ): ResponseMessage<ResponseHeadsetAdd?>

    @GET("headsets/{headsetId}")
    suspend fun getHeadsetById(
        @Path("headsetId") headsetId: String
    ): ResponseMessage<ResponseHeadset?>

    @Multipart
    @PUT("/headsets/{headsetId}")
    suspend fun putHeadset(
        @Path("headsetId") headsetId: String,
        @Part("nama") nama: RequestBody,
        @Part("merk") merk: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part file: MultipartBody.Part? = null
    ): ResponseMessage<String?>

    @DELETE("headsets/{headsetId}")
    suspend fun deleteHeadset(
        @Path("headsetId") headsetId: String
    ): ResponseMessage<String?>
}