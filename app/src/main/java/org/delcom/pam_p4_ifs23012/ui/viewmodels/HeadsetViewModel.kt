package org.delcom.pam_p4_ifs23012.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23012.network.headsets.data.ResponseHeadsetData
import org.delcom.pam_p4_ifs23012.network.headsets.service.IHeadsetRepository
import javax.inject.Inject

sealed interface HeadsetsUIState {
    data class Success(val data: List<ResponseHeadsetData>) : HeadsetsUIState
    data class Error(val message: String) : HeadsetsUIState
    object Loading : HeadsetsUIState
}

sealed interface HeadsetUIState {
    data class Success(val data: ResponseHeadsetData) : HeadsetUIState
    data class Error(val message: String) : HeadsetUIState
    object Loading : HeadsetUIState
}

sealed interface HeadsetActionUIState {
    data class Success(val message: String) : HeadsetActionUIState
    data class Error(val message: String) : HeadsetActionUIState
    object Loading : HeadsetActionUIState
}

data class UIStateHeadset(
    val headsets: HeadsetsUIState = HeadsetsUIState.Loading,
    var headset: HeadsetUIState = HeadsetUIState.Loading,
    var action: HeadsetActionUIState = HeadsetActionUIState.Loading
)

@HiltViewModel
@Keep
class HeadsetViewModel @Inject constructor(
    private val repository: IHeadsetRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateHeadset())
    val uiState = _uiState.asStateFlow()

    fun getAllHeadsets(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(headsets = HeadsetsUIState.Loading) }
            val result = runCatching { repository.getAllHeadsets(search) }
            _uiState.update { state ->
                result.fold(
                    onSuccess = { res ->
                        if (res.status == "success") state.copy(headsets = HeadsetsUIState.Success(res.data!!.headsets))
                        else state.copy(headsets = HeadsetsUIState.Error(res.message))
                    },
                    onFailure = { err -> state.copy(headsets = HeadsetsUIState.Error(err.message ?: "Unknown error")) }
                )
            }
        }
    }

    fun getHeadsetById(headsetId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(headset = HeadsetUIState.Loading) }
            val result = runCatching { repository.getHeadsetById(headsetId) }
            _uiState.update { state ->
                result.fold(
                    onSuccess = { res ->
                        if (res.status == "success") state.copy(headset = HeadsetUIState.Success(res.data!!.headset))
                        else state.copy(headset = HeadsetUIState.Error(res.message))
                    },
                    onFailure = { err -> state.copy(headset = HeadsetUIState.Error(err.message ?: "Unknown error")) }
                )
            }
        }
    }

    fun postHeadset(nama: RequestBody, merk: RequestBody, deskripsi: RequestBody, harga: RequestBody, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(action = HeadsetActionUIState.Loading) }
            val result = runCatching { repository.postHeadset(nama, merk, deskripsi, harga, file) }
            _uiState.update { state ->
                result.fold(
                    onSuccess = { res ->
                        if (res.status == "success") state.copy(action = HeadsetActionUIState.Success(res.data!!.headsetId))
                        else state.copy(action = HeadsetActionUIState.Error(res.message))
                    },
                    onFailure = { err -> state.copy(action = HeadsetActionUIState.Error(err.message ?: "Unknown error")) }
                )
            }
        }
    }

    fun putHeadset(headsetId: String, nama: RequestBody, merk: RequestBody, deskripsi: RequestBody, harga: RequestBody, file: MultipartBody.Part?) {
        viewModelScope.launch {
            _uiState.update { it.copy(action = HeadsetActionUIState.Loading) }
            val result = runCatching { repository.putHeadset(headsetId, nama, merk, deskripsi, harga, file) }
            _uiState.update { state ->
                result.fold(
                    onSuccess = { res ->
                        if (res.status == "success") state.copy(action = HeadsetActionUIState.Success(res.message))
                        else state.copy(action = HeadsetActionUIState.Error(res.message))
                    },
                    onFailure = { err -> state.copy(action = HeadsetActionUIState.Error(err.message ?: "Unknown error")) }
                )
            }
        }
    }

    fun deleteHeadset(headsetId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(action = HeadsetActionUIState.Loading) }
            val result = runCatching { repository.deleteHeadset(headsetId) }
            _uiState.update { state ->
                result.fold(
                    onSuccess = { res ->
                        if (res.status == "success") state.copy(action = HeadsetActionUIState.Success(res.message))
                        else state.copy(action = HeadsetActionUIState.Error(res.message))
                    },
                    onFailure = { err -> state.copy(action = HeadsetActionUIState.Error(err.message ?: "Unknown error")) }
                )
            }
        }
    }

    // Tambahkan fungsi ini untuk me-reset state aksi
    fun clearAction() {
        _uiState.update { it.copy(action = HeadsetActionUIState.Loading) }
    }
}