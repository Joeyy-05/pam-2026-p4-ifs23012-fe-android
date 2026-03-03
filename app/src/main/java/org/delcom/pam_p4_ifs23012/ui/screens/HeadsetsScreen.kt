package org.delcom.pam_p4_ifs23012.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23012.R
import org.delcom.pam_p4_ifs23012.helper.ConstHelper
import org.delcom.pam_p4_ifs23012.helper.RouteHelper
import org.delcom.pam_p4_ifs23012.network.headsets.data.ResponseHeadsetData
import org.delcom.pam_p4_ifs23012.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23012.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23012.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetViewModel
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetsUIState
import org.delcom.pam_p4_ifs23012.BuildConfig

@Composable
fun HeadsetsScreen(navController: NavHostController, headsetViewModel: HeadsetViewModel) {
    val uiStateHeadset by headsetViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    var headsets by remember { mutableStateOf<List<ResponseHeadsetData>>(emptyList()) }

    fun fetchHeadsetsData() {
        isLoading = true
        headsetViewModel.getAllHeadsets(searchQuery.text)
    }

    LaunchedEffect(Unit) { fetchHeadsetsData() }

    LaunchedEffect(uiStateHeadset.headsets) {
        if (uiStateHeadset.headsets !is HeadsetsUIState.Loading) {
            isLoading = false
            headsets = if (uiStateHeadset.headsets is HeadsetsUIState.Success) {
                (uiStateHeadset.headsets as HeadsetsUIState.Success).data
            } else {
                emptyList()
            }
        }
    }

    if (isLoading) {
        LoadingUI()
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBarComponent(
            navController = navController,
            title = "Headsets",
            showBackButton = false,
            withSearch = true,
            searchQuery = searchQuery,
            onSearchQueryChange = { query -> searchQuery = query },
            onSearchAction = { fetchHeadsetsData() }
        )

        Box(modifier = Modifier.weight(1f)) {
            HeadsetsUI(headsets = headsets, onOpen = { id -> RouteHelper.to(navController, "headsets/$id") })
            Box(modifier = Modifier.fillMaxSize()) {
                FloatingActionButton(
                    onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.HeadsetsAdd.path) },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Headset")
                }
            }
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun HeadsetsUI(headsets: List<ResponseHeadsetData>, onOpen: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(headsets) { headset ->
            HeadsetItemUI(headset, onOpen)
        }
    }
    if (headsets.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Text(
                text = "Tidak ada data!",
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun HeadsetItemUI(headset: ResponseHeadsetData, onOpen: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { onOpen(headset.id) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            val imgUrl = "${BuildConfig.BASE_URL_PANTS_API}headsets/${headset.id}/image"
            AsyncImage(
                model = imgUrl,
                contentDescription = headset.nama,
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.size(70.dp).clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = headset.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = headset.merk, style = MaterialTheme.typography.bodySmall)
                Text(text = "Rp ${headset.harga}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}