package com.example.txhits_workshop.cat_screens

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.txhits_workshop.R
import kotlinx.coroutines.launch

@Composable
fun CatScreenStep1() {
    var isMouthOpen by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }

    val catImageRes = if (isMouthOpen) R.drawable.cat_open else R.drawable.cat_shut

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Уровень 1: Нажми на кота!", style = MaterialTheme.typography.headlineSmall)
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
                    coroutineScope.launch {
                        isMouthOpen = true
                        kotlinx.coroutines.delay(200)
                        isMouthOpen = false
                    }
                }
        )
    }
}