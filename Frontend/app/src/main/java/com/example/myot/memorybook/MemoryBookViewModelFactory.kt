package com.example.myot.memorybook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myot.memorybook.api.MemoryBookApi
// 8/20 오류 수정 완

// MemoryBookViewModelFactory
// - MemoryBookApi를 외부에서 주입받아 MemoryBookViewModel을 생성하는 팩토리 클래스
// - ViewModelProvider에서 ViewModel 생성 시 사용
class MemoryBookViewModelFactory(
    private val memoryBookApi: MemoryBookApi // 생성자 주입 받을 API 인스턴스
) : ViewModelProvider.Factory {

    // ViewModel 인스턴스 생성 함수
    // - modelClass가 MemoryBookViewModel이면 해당 ViewModel 생성
    // - 아니면 예외 발생
    @Suppress("UNCHECKED_CAST") // 타입 안전성 경고 무시
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(MemoryBookViewModel::class.java)) {
            MemoryBookViewModel(memoryBookApi) as T
        } else {
            throw IllegalArgumentException(
                "Unknown ViewModel class: ${modelClass.name}. " +
                        "Expected: ${MemoryBookViewModel::class.java.name}"
            )
        }
    }
}
