package org.delcom.pam_p4_ifs23012.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23012.R
import org.delcom.pam_p4_ifs23012.helper.*
import org.delcom.pam_p4_ifs23012.network.headsets.data.ResponseHeadsetData
import org.delcom.pam_p4_ifs23012.ui.components.*
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetViewModel
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetUIState
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetActionUIState
import org.delcom.pam_p4_ifs23012.BuildConfig

@Composable
fun HeadsetsDetailScreen(navController: NavHostController, snackbarHost: SnackbarHostState, headsetViewModel: HeadsetViewModel, headsetId: String) {
    val uiStateHeadset by headsetViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var isConfirmDelete by remember { mutableStateOf(false) }
    var headset by remember { mutableStateOf<ResponseHeadsetData?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        headsetViewModel.getHeadsetById(headsetId)
    }

    LaunchedEffect(uiStateHeadset.headset) {
        if (uiStateHeadset.headset is HeadsetUIState.Success) {
            headset = (uiStateHeadset.headset as HeadsetUIState.Success).data
            isLoading = false
        } else if (uiStateHeadset.headset is HeadsetUIState.Error) {
            RouteHelper.back(navController)
        }
    }

    LaunchedEffect(uiStateHeadset.action) {
        if (uiStateHeadset.action is HeadsetActionUIState.Success) {
            isLoading = false
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, "Berhasil dihapus")
            RouteHelper.to(navController, ConstHelper.RouteNames.Headsets.path, true)
            headsetViewModel.clearAction() // Reset status di baris paling akhir
        } else if (uiStateHeadset.action is HeadsetActionUIState.Error) {
            isLoading = false
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, (uiStateHeadset.action as HeadsetActionUIState.Error).message)
            headsetViewModel.clearAction() // Reset status di baris paling akhir
        }
    }

    if (isLoading || headset == null) { LoadingUI(); return }

    val menuItems = listOf(
        TopAppBarMenuItem("Ubah Data", Icons.Filled.Edit, onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.HeadsetsEdit.path.replace("{headsetId}", headset!!.id)) }),
        TopAppBarMenuItem("Hapus Data", Icons.Filled.Delete, onClick = { isConfirmDelete = true }, isDestructive = true)
    )

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController, title = headset!!.nama, showBackButton = true, customMenuItems = menuItems)
        Box(modifier = Modifier.weight(1f)) {
            HeadsetsDetailUI(headset!!)
            BottomDialog(type = BottomDialogType.ERROR, show = isConfirmDelete, onDismiss = { isConfirmDelete = false }, title = "Hapus Data", message = "Yakin hapus?", confirmText = "Hapus", onConfirm = { isLoading = true; headsetViewModel.deleteHeadset(headsetId) }, cancelText = "Batal", destructiveAction = true)
        }
        BottomNavComponent(navController)
    }
}

@Composable
fun HeadsetsDetailUI(headset: ResponseHeadsetData) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        val imgUrl = "${BuildConfig.BASE_URL_PANTS_API}headsets/${headset.id}/image"
        AsyncImage(model = imgUrl, contentDescription = null, placeholder = painterResource(R.drawable.img_placeholder), error = painterResource(R.drawable.img_placeholder), modifier = Modifier.fillMaxWidth().height(250.dp), contentScale = ContentScale.Fit)
        Text(text = headset.nama, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
        Text(text = "Merk: ${headset.merk} | Harga: Rp ${headset.harga}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 16.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Deskripsi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(headset.deskripsi, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}