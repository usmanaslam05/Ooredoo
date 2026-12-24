package com.ooredoo_robot_app.ui.idle

//import android.Manifest
import android.content.Context
//import android.content.pm.PackageManager
//import android.media.AudioFormat
//import android.media.AudioRecord
//import android.media.MediaRecorder
//import android.media.audiofx.AcousticEchoCanceler
//import android.media.audiofx.NoiseSuppressor
import android.util.Log
import android.view.View
import androidx.lifecycle.viewModelScope
import com.csjbot.coshandler.core.CsjRobot
import com.csjbot.coshandler.listener.OnGoRotationListener
//import androidx.core.app.ActivityCompat
//import androidx.lifecycle.viewModelScope
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.http.model.idle.IdlePromotion
import com.ooredoo_robot_app.domain.remote.http.usecase.idle.GetIdlePromotionsDataUseCase
import com.ooredoo_robot_app.domain.remote.http.usecase.idle.GetIdlePromotionsDataUseCase.Params
import com.ooredoo_robot_app.domain.remote.http.usecase.idle.GetIdleVideoUseCase
import com.ooredoo_robot_app.domain.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
//import okio.ByteString.Companion.toByteString
import javax.inject.Inject
//import kotlin.math.sqrt

@HiltViewModel
class IdleScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getIdlePromotionsDataUseCase: GetIdlePromotionsDataUseCase,
    private val getIdleVideoUseCase: GetIdleVideoUseCase,
) : BaseViewModel<BaseUiState>() {
    private val _promotions = MutableStateFlow<List<IdlePromotion>>(emptyList())
    val promotions: StateFlow<List<IdlePromotion>> = _promotions.asStateFlow()

    private val _idleVideo = MutableStateFlow<String>("")
    val idleVideo: StateFlow<String> = _idleVideo.asStateFlow()

    override fun createInitialState() = BaseUiState.Idle

    // =====================================================================
    // Promotions
    // =====================================================================

    fun fetchPromotionData(robotId: String) {
        launch {
            try {
                setState { BaseUiState.Loading }
                /* Call use case for getting promotions data */

                when (val result = getIdlePromotionsDataUseCase(Params(robotId))) {
                    is Result.Error -> {
                        setState { BaseUiState.Error(
                            status = 0,
                            msg = result.error.msg,
                            response = result
                        ) }
                    }
                    is Result.Success<List<IdlePromotion>> -> {
                        _promotions.value = result.data
                        setState { BaseUiState.Success(
                            status = 1,
                            msg = "Success",
                            response = result.data
                        ) }
                    }
                }
            } catch (e: Exception){
                setState {
                    BaseUiState.Error(
                        status = 0,
                        msg = "${e.message}",
                        response = e.cause
                    )
                }
            }
        }
    }

    // =====================================================================
    // Idle Video
    // =====================================================================


    fun getIdleVideo(robotId: String, onResult: (String) -> Unit){
        viewModelScope.launch {
            try {
                setState { BaseUiState.Loading }
                when(val result = getIdleVideoUseCase(
                    GetIdleVideoUseCase.Params(
                        robotId = robotId
                    )
                )){
                    is Result.Error -> {
                        Log.e(TAG,"Video Result: ${result.error}")
                        onResult("")
                        setState { BaseUiState.Error(
                            status = 0,
                            msg = result.error.msg,
                            response = result
                        ) }
                    }
                    is Result.Success<String> -> {
                        Log.d(TAG,"Video Result: ${result.data}")
                        _idleVideo.value = result.data
                        onResult(result.data)
                        setState { BaseUiState.Success(
                            status = 1,
                            msg = "Success",
                            response = result.data
                        ) }
                    }
                }
            } catch (e: Exception){
                Log.e(TAG,"Video Result: $e")
                setState { BaseUiState.Error(
                    status = 0,
                    msg = "${e.message}",
                    response = e.cause
                ) }
            }
        }
    }

    fun turnRight60Degrees(rotation: Int) {
        CsjRobot.getInstance().action.moveAngle(rotation, object : OnGoRotationListener {
            override fun response(i: Int) {
                Log.d(TAG,i.toString())
            }
        })
    }

    companion object{
         val TAG = IdleScreenViewModel::class.java.simpleName
    }

    // =====================================================================
    // Legacy code, kept for reference.
    // The idle microphone service now lives in VoiceCommandViewModel (startAudioListening /
    // stopAudioListening), shared by Idle, Home and All services.
    // =====================================================================

//    private var audioRecord: AudioRecord? = null
//    private var listeningJob: Job? = null

//    private val sampleRate = 16_000
//    private val bufferSize = 2048
//    private val voiceThreshold = 900.0

//    fun startListening() {
//        if (listeningJob?.isActive == true) return

//        listeningJob = viewModelScope.launch(Dispatchers.IO) {

//            val minBuffer = AudioRecord.getMinBufferSize(
//                sampleRate,
//                AudioFormat.CHANNEL_IN_MONO,
//                AudioFormat.ENCODING_PCM_16BIT
//            )

//            if (minBuffer <= 0) return@launch

//            val recorder = if (ActivityCompat.checkSelfPermission(
//                    context,
//                    Manifest.permission.RECORD_AUDIO
//                ) == PackageManager.PERMISSION_GRANTED
//            ) {
//                // TODO: Consider calling
//                //    ActivityCompat#requestPermissions
//                // here to request the missing permissions, and then overriding
//                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//                //                                          int[] grantResults)
//                // to handle the case where the user grants the permission. See the documentation
//                // for ActivityCompat#requestPermissions for more details.
//                AudioRecord(
//                    MediaRecorder.AudioSource.MIC,
//                    sampleRate,
//                    AudioFormat.CHANNEL_IN_MONO,
//                    AudioFormat.ENCODING_PCM_16BIT,
//                    maxOf(bufferSize, minBuffer)
//                )
//            } else {
//                return@launch
//            }


//            audioRecord = recorder

//            try {
//                recorder.startRecording()

//                val buffer = ShortArray(bufferSize)

//                while (isActive) {
//                    val read = recorder.read(buffer, 0, buffer.size)

//                    if (read > 0) {
//                        val rms = calculateRms(buffer, read)

//                        if (rms > voiceThreshold) {
//                            // Voice detected.
//                            // Process or send this audio here.
//                            Log.d("AudioCapture", "Voice detected: $rms")
//                        }
//                    }
//                }
//            } catch (e: Exception) {
//                Log.e("AudioCapture", "Recording error", e)
//            } finally {
//                if (recorder.state == AudioRecord.STATE_INITIALIZED) {
//                    if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
//                        recorder.stop()
//                    }
//                    recorder.release()
//                }

//                audioRecord = null
//            }
//        }
//    }

//    fun stopListening() {
//        listeningJob?.cancel()
//        listeningJob = null

//        // Unblock AudioRecord.read() so the coroutine can finish.
//        audioRecord?.let {
//            try {
//                if (it.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
//                    it.stop()
//                }
//            } catch (e: Exception) {
//                Log.e("AudioCapture", "Error stopping recorder", e)
//            }
//        }
//    }

//    private fun calculateRms(buffer: ShortArray, size: Int): Double {
//        if (size <= 0) return 0.0

//        var sum = 0.0

//        for (i in 0 until size) {
//            val sample = buffer[i].toDouble()
//            sum += sample * sample
//        }

//        return sqrt(sum / size)
//    }


//    fun startStreaming(){
//        launch {
//            if(
//                streamingJob?.isActive == true
//            ) return@launch
//
//            streamingJob = viewModelScope.launch {
//                val sampleRate = 16000 // Standard 16kHz for voice/AI servers
//                val channelConfig = AudioFormat.CHANNEL_IN_MONO
//                val audioFormat = AudioFormat.ENCODING_PCM_16BIT
//
//                val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
//                val bufferSize = maxOf(minBufferSize, 2048)
//
//
//                val audioRecord = if (ActivityCompat.checkSelfPermission(
//                        context,
//                        Manifest.permission.RECORD_AUDIO
//                    ) == PackageManager.PERMISSION_GRANTED
//                ) {
//
//                    AudioRecord(
//                        MediaRecorder.AudioSource.VOICE_COMMUNICATION, // Best for live streaming & echo cancellation
//                        sampleRate,
//                        channelConfig,
//                        audioFormat,
//                        bufferSize
//                    )
//                    // TODO: Consider calling
//                    //    ActivityCompat#requestPermissions
//                    // here to request the missing permissions, and then overriding
//                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//                    //                                          int[] grantResults)
//                    // to handle the case where the user grants the permission. See the documentation
//                    // for ActivityCompat#requestPermissions for more details.
//
//                } else {
//                    return@launch
//                }
//
//
//                // Attach built-in hardware Noise Suppressor & Echo Canceler
//                val noiseSuppressor = if (NoiseSuppressor.isAvailable()) {
//                    NoiseSuppressor.create(audioRecord.audioSessionId)?.apply { enabled = true }
//                } else null
//
//                val echoCanceler = if (AcousticEchoCanceler.isAvailable()) {
//                    AcousticEchoCanceler.create(audioRecord.audioSessionId)?.apply { enabled = true }
//                } else null
//
//                val audioBuffer = ByteArray(bufferSize)
//
//                try {
//                    audioRecord.startRecording()
//
//                    while (isActive && audioRecord.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
//                        val bytesRead = audioRecord.read(audioBuffer, 0, audioBuffer.size)
//                        if (bytesRead > 0) {
//                            // Send raw binary PCM audio packet over WebSocket
//                            val byteString = audioBuffer.toByteString(0, bytesRead)
//
//                            Log.i(TAG, "Byte String: $byteString, Bytes Read: $bytesRead")
//                        }
//                    }
//                } finally {
//                    // Clean up audio hardware when loop stops
//                    audioRecord.stop()
//                    audioRecord.release()
//                    noiseSuppressor?.release()
//                    echoCanceler?.release()
//                }
//            }
//        }
//    }

}
