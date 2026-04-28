import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri


class AudioPlayerService(private val context: Context) {
    var mediaPlayer: MediaPlayer? = null

    fun loadAndPlay(uri: Uri, onCompletion: () -> Unit): Int? {
        stop()
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(context, uri)
                setOnCompletionListener { onCompletion() }
                prepare()
                start()
            }
            return mediaPlayer?.audioSessionId
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
        } catch (e: Exception) {}
        mediaPlayer?.release()
        mediaPlayer = null
    }
}