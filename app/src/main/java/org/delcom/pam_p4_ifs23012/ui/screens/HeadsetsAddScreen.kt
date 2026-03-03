package org.delcom.pam_p4_ifs23012.ui.screens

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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23012.R
import org.delcom.pam_p4_ifs23012.helper.*
import org.delcom.pam_p4_ifs23012.helper.ToolsHelper.toRequestBodyText
import org.delcom.pam_p4_ifs23012.helper.ToolsHelper.uriToMultipart
import org.delcom.pam_p4_ifs23012.ui.components.*
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetViewModel
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetActionUIState

@Composable
fun HeadsetsAddScreen(navController: NavHostController, snackbarHost: SnackbarHostState, headsetViewModel: HeadsetViewModel) {
    val uiStateHeadset by headsetViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(uiStateHeadset.action) {
        when (val state = uiStateHeadset.action) {
            is HeadsetActionUIState.Success -> {
                isLoading = false // Tutup loading pertama kali
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, "Data berhasil ditambahkan")
                RouteHelper.to(navController, ConstHelper.RouteNames.Headsets.path, true)
                headsetViewModel.clearAction() // Reset status di baris paling akhir
            }
            is HeadsetActionUIState.Error -> {
                isLoading = false
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                headsetViewModel.clearAction() // Reset status di baris paling akhir
            }
            else -> {}
        }
    }

    if (isLoading) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController = navController, title = "Tambah Headset", showBackButton = true)
        Box(modifier = Modifier.weight(1f)) {
            HeadsetsAddUI { context, nama, merk, deskripsi, harga, file ->
                isLoading = true
                headsetViewModel.postHeadset(
                    nama.toRequestBodyText(), merk.toRequestBodyText(),
                    deskripsi.toRequestBodyText(), harga.toRequestBodyText(),
                    uriToMultipart(context, file, "file")
                )
            }
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun HeadsetsAddUI(onSave: (Context, String, String, String, String, Uri) -> Unit) {
    val context = LocalContext.current
    val alertState = remember { mutableStateOf(AlertState()) }
    var dataFile by remember { mutableStateOf<Uri?>(null) }
    var dataNama by remember { mutableStateOf("") }
    var dataMerk by remember { mutableStateOf("") }
    var dataDeskripsi by remember { mutableStateOf("") }
    var dataHarga by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> dataFile = uri }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(modifier = Modifier.size(150.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer)
            .clickable { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }.align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center) {
            if (dataFile != null) AsyncImage(model = dataFile, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Text("Pilih Gambar", color = MaterialTheme.colorScheme.onPrimaryContainer)
        }

        OutlinedTextField(value = dataNama, onValueChange = { dataNama = it }, label = { Text("Nama Headset") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dataMerk, onValueChange = { dataMerk = it }, label = { Text("Merk") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dataDeskripsi, onValueChange = { dataDeskripsi = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth().height(120.dp), maxLines = 5)
        OutlinedTextField(value = dataHarga, onValueChange = { dataHarga = it }, label = { Text("Harga") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(64.dp))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = {
                if (dataFile == null || dataNama.isEmpty() || dataMerk.isEmpty() || dataDeskripsi.isEmpty() || dataHarga.isEmpty()) {
                    AlertHelper.show(alertState, AlertType.ERROR, "Semua data wajib diisi!")
                } else {
                    onSave(context, dataNama, dataMerk, dataDeskripsi, dataHarga, dataFile!!)
                }
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) { Icon(Icons.Default.Save, contentDescription = "Simpan") }
    }

    if (alertState.value.isVisible) {
        AlertDialog(onDismissRequest = { AlertHelper.dismiss(alertState) }, confirmButton = { TextButton(onClick = { AlertHelper.dismiss(alertState) }) { Text("OK") } }, title = { Text(alertState.value.type.title) }, text = { Text(alertState.value.message) })
    }
}