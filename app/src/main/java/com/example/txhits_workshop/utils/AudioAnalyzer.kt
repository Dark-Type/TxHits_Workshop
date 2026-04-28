import android.media.audiofx.Visualizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

class AudioAnalyzer {
    private var visualizer: Visualizer? = null
    
    private val _isLoud = MutableStateFlow(false)
    val isLoud: StateFlow<Boolean> = _isLoud.asStateFlow()
    var threshold: Float = 15f

    fun attachToSession(audioSessionId: Int) {
        release()

        try {
            visualizer = Visualizer(audioSessionId).apply {
                captureSize = Visualizer.getCaptureSizeRange()[1]
                setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(
                        visualizer: Visualizer, waveform: ByteArray, samplingRate: Int
                    ) {
                        if (waveform.isEmpty() || waveform.all { it == 0.toByte() }) {
                            _isLoud.value = false
                            return
                        }

                        var amplitude = 0f
                        for (i in waveform.indices) {
                            val unsignedValue = waveform[i].toInt() and 0xFF

                            val centeredValue = unsignedValue.toFloat() - 128f

                            amplitude += abs(centeredValue)
                        }
                        amplitude /= waveform.size

                        _isLoud.value = amplitude > threshold
                    }

                    override fun onFftDataCapture(v: Visualizer, fft: ByteArray, rate: Int) {}
                }, Visualizer.getMaxCaptureRate() / 2, true, false)

                enabled = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun release() {
        visualizer?.enabled = false
        visualizer?.release()
        visualizer = null
        _isLoud.value = false
    }
}