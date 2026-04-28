package com.example.txhits_workshop.viewModels

import android.app.Application
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.txhits_workshop.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatViewModelStep2(application: Application) : AndroidViewModel(application) {

    private val _isMouthOpen = MutableStateFlow(false)
    val isMouthOpen: StateFlow<Boolean> = _isMouthOpen.asStateFlow()

    fun popCat() {
        val context = getApplication<Application>()
        
        try {
            MediaPlayer.create(context, R.raw.pop)?.apply {
                setOnCompletionListener { release() }
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        viewModelScope.launch {
            _isMouthOpen.value = true
            delay(200)
            _isMouthOpen.value = false
        }
    }
}