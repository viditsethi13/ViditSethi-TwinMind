import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class AudioRecorder(
    private val sampleRate: Int = 16000,
    private val bufferSize: Int = AudioRecord.getMinBufferSize(
        16000,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )
) {

    private var audioRecord: AudioRecord? = null
    private var isRecording = false

    suspend fun startRecording(
        context: Context,
        onData: (ByteArray) -> Unit
    ) = withContext(Dispatchers.IO) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return@withContext
        }

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )

        val record = audioRecord ?: return@withContext
        record.startRecording()
        isRecording = true

        val buffer = ByteArray(bufferSize)
        val outputStream = ByteArrayOutputStream()

        while (isActive && isRecording) {
            val readBytes = record.read(buffer, 0, buffer.size)
            if (readBytes > 0) {
                outputStream.write(buffer, 0, readBytes)
                onData(buffer.copyOf(readBytes))
            }
        }
        outputStream.flush()
    }

    fun stopRecording(): ByteArray {
        isRecording = false
        audioRecord?.apply {
            stop()
            release()
        }
        audioRecord = null

        val outputStream = ByteArrayOutputStream()
        val silentBuffer = ByteArray(bufferSize)
        outputStream.write(silentBuffer, 0, silentBuffer.size)
        return outputStream.toByteArray()
    }
}