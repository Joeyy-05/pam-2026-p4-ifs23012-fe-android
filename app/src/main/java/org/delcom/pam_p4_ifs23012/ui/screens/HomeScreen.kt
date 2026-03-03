package org.delcom.pam_p4_ifs23012.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import org.delcom.pam_p4_ifs23012.helper.ConstHelper
import org.delcom.pam_p4_ifs23012.helper.RouteHelper
import org.delcom.pam_p4_ifs23012.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23012.ui.components.TopAppBarComponent

@Composable
fun HomeScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        TopAppBarComponent(
            navController = navController,
            title = "Beranda",
            showBackButton = false
        )

        // Content
        Box(
            modifier = Modifier.weight(1f)
        ) {
            HomeUI(navController)
        }

        // Bottom Nav
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun HomeUI(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Ikon Representasi Topik Headset
        Icon(
            imageVector = Icons.Rounded.Headphones,
            contentDescription = "Ikon Headset",
            modifier = Modifier.size(140.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Judul Aplikasi
        Text(
            text = "Selamat Datang di Delcom Headsets!",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground,
            lineHeight = 34.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Deskripsi Aplikasi
        Text(
            text = "Eksplorasi dan kelola berbagai koleksi headset unggulan. Temukan kualitas suara terbaik untuk pengalaman audio dan produktivitas yang tak terlupakan 🎧✨",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Tombol Pintasan ke Halaman Daftar Headset
        Button(
            onClick = {
                RouteHelper.to(navController, ConstHelper.RouteNames.Headsets.path)
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = "Mulai Kelola Headset",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}