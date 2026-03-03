package org.delcom.pam_p4_ifs23012

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.pam_p4_ifs23012.ui.UIApp
import org.delcom.pam_p4_ifs23012.ui.theme.DelcomTheme
import org.delcom.pam_p4_ifs23012.ui.viewmodels.PlantViewModel
import org.delcom.pam_p4_ifs23012.ui.viewmodels.HeadsetViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Inisialisasi ViewModel untuk Plant
    private val plantViewModel: PlantViewModel by viewModels()

    // Inisialisasi ViewModel baru untuk Headset
    private val headsetViewModel: HeadsetViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DelcomTheme {
                UIApp(
                    // Teruskan kedua ViewModel ke dalam UIApp
                    plantViewModel = plantViewModel,
                    headsetViewModel = headsetViewModel
                )
            }
        }
    }
}