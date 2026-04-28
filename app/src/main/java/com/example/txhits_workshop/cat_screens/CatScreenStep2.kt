package com.example.txhits_workshop.cat_screens

import com.example.txhits_workshop.viewModels.CatViewModelFinal
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.txhits_workshop.R

@Composable
fun CatScreenStep2(viewModel: CatViewModelFinal = viewModel()) {
    val isMouthOpen by viewModel.isMouthOpen.collectAsState()
    val interactionSource = remember { MutableInteractionSource() }

    val catImageRes = if (isMouthOpen) R.drawable.cat_open else R.drawable.cat_shut

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Уровень 2: MVVM + Звук", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(32.dp))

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
    }
}