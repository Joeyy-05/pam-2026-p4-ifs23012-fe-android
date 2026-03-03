package org.delcom.pam_p4_ifs23012.network.headsets.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseHeadsets(
    val headsets: List<ResponseHeadsetData>
)

@Serializable
data class ResponseHeadset(
    val headset: ResponseHeadsetData
)

@Serializable
data class ResponseHeadsetAdd(
    val headsetId: String
)

@Serializable
data class ResponseHeadsetData(
    val id: String,
    val nama: String,
    val merk: String,
    val deskripsi: String,
    val harga: String,
    val createdAt: String,
    val updatedAt: String
)