package com.example.quizapp.utils

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes
import com.example.quizapp.R

// 사운드 리소스 ID 정의
object SoundResources {
    // res/raw 폴더에 파일이 있다면 R 클래스에서 자동 생성됩니다.
    val CORRECT = R.raw.correct_sound
    val INCORRECT = R.raw.incorrect_sound
}

// 싱글톤으로 사운드 관리를 위한 클래스
class SoundManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    // 특정 사운드 파일을 재생하는 함수
    fun playSound(@RawRes resourceId: Int) {
        stopSound()

        mediaPlayer = MediaPlayer.create(context, resourceId).apply {
            setOnCompletionListener {
                it.release()
                mediaPlayer = null
            }
            start()
        }
    }

    // 재생 중인 사운드를 중지하고 해제
    fun stopSound() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        mediaPlayer = null
    }

    // Activity 종료 시 호출하여 메모리 누수 방지
    fun release() {
        stopSound()
    }
}