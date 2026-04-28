package com.example.txhits_workshop.cat_screens

import com.example.txhits_workshop.viewModels.CatViewModelFinal
import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.txhits_workshop.R

@Composable
fun CatScreenFinal(viewModel: CatViewModelFinal = viewModel()) {
    val isMouthOpen by viewModel.isMouthOpen.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    val currentThreshold by viewModel.threshold.collectAsState()

    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.loadMusic(it) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingAction?.invoke()
            pendingAction = null
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    val catImageRes = if (isMouthOpen) R.drawable.cat_open else R.drawable.cat_shut

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = catImageRes),
            contentDescription = "Cat",
            modifier = Modifier
                .size(300.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    viewModel.popCat()
                }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Управление чувствительностью: ${currentThreshold.toInt()}",
            style = MaterialTheme.typography.bodyLarge
        )

        Slider(
            value = currentThreshold,
            onValueChange = { newValue -> viewModel.updateThreshold(newValue) },
            valueRange = 2f..80f,
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            pendingAction = { viewModel.loadPreloadedMusic() }
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }) {
            Text("Сыграй предустановленную музыку")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = {
                pendingAction = { audioPicker.launch("audio/*") }
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }) {
                Text("Выбери музыку")
            }

            Button(
                onClick = { viewModel.toggleMusic() },
                enabled = isPlaying || isMouthOpen
            ) {
                Text(if (isPlaying) "Стоп" else "Проигрывание")
            }
        }
    }
}