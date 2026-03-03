package org.delcom.pam_p4_ifs23012.ui.screens

// Lakukan import yang sama dengan HeadsetsAddScreen, ditambah:
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23012.R
import org.delcom.pam_p4_ifs23012.helper.*
import org.delcom.pam_p4_ifs23012.helper.ToolsHelper.toRequestBodyText
import org.delcom.pam_p4_ifs23012.helper.ToolsHelper.uriToMultipart
import org.delcom.pam_p4_ifs23012.network.headsets.data.ResponseHeadsetData
import org.delcom.pam_p4_ifs23012.ui.components.*
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetViewModel
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetUIState
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetActionUIState
import org.delcom.pam_p4_ifs23012.BuildConfig

@Composable
fun HeadsetsEditScreen(navController: NavHostController, snackbarHost: SnackbarHostState, headsetViewModel: HeadsetViewModel, headsetId: String) {
    val uiStateHeadset by headsetViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var headset by remember { mutableStateOf<ResponseHeadsetData?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        headsetViewModel.getHeadsetById(headsetId)
    }

    LaunchedEffect(uiStateHeadset.headset) {
        if (uiStateHeadset.headset is HeadsetUIState.Success) {
            headset = (uiStateHeadset.headset as HeadsetUIState.Success).data
            isLoading = false
        }
    }

    LaunchedEffect(uiStateHeadset.action) {
        if (uiStateHeadset.action is HeadsetActionUIState.Success) {
            isLoading = false
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, "Berhasil diperbarui")
            RouteHelper.to(navController, ConstHelper.RouteNames.HeadsetsDetail.path.replace("{headsetId}", headsetId), removeBackStack = true, popUpTo = ConstHelper.RouteNames.HeadsetsDetail.path.replace("{headsetId}", headsetId))
            headsetViewModel.clearAction() // Reset status di baris paling akhir
        } else if (uiStateHeadset.action is HeadsetActionUIState.Error) {
            isLoading = false
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, (uiStateHeadset.action as HeadsetActionUIState.Error).message)
            headsetViewModel.clearAction() // Reset status di baris paling akhir
        }
    }

    if (isLoading || headset == null) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController, title = "Ubah Headset", showBackButton = true)
        Box(modifier = Modifier.weight(1f)) {
            HeadsetsEditUI(headset!!) { context, nama, merk, deskripsi, harga, file ->
                isLoading = true
                val filePart = file?.let { uriToMultipart(context, it, "file") }
                headsetViewModel.putHeadset(headsetId, nama.toRequestBodyText(), merk.toRequestBodyText(), deskripsi.toRequestBodyText(), harga.toRequestBodyText(), filePart)
            }
        }
        BottomNavComponent(navController)
    }
}

@Composable
fun HeadsetsEditUI(headset: ResponseHeadsetData, onSave: (Context, String, String, String, String, Uri?) -> Unit) {
    val context = LocalContext.current
    var dataFile by remember { mutableStateOf<Uri?>(null) }
    var dataNama by remember { mutableStateOf(headset.nama) }
    var dataMerk by remember { mutableStateOf(headset.merk) }
    var dataDeskripsi by remember { mutableStateOf(headset.deskripsi) }
    var dataHarga by remember { mutableStateOf(headset.harga) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> dataFile = uri }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(modifier = Modifier.size(150.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer)
            .clickable { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }.align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center) {
            if (dataFile != null) {
                AsyncImage(model = dataFile, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                val imgUrl = "${BuildConfig.BASE_URL_PANTS_API}headsets/${headset.id}/image"
                AsyncImage(model = imgUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
        }

        OutlinedTextField(value = dataNama, onValueChange = { dataNama = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dataMerk, onValueChange = { dataMerk = it }, label = { Text("Merk") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dataDeskripsi, onValueChange = { dataDeskripsi = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth().height(120.dp), maxLines = 5)
        OutlinedTextField(value = dataHarga, onValueChange = { dataHarga = it }, label = { Text("Harga") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(64.dp))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = { onSave(context, dataNama, dataMerk, dataDeskripsi, dataHarga, dataFile) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) { Icon(Icons.Default.Save, contentDescription = "Simpan") }
    }
}