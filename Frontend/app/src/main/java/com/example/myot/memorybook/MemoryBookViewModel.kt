package com.example.myot.memorybook

import android.util.Log
import androidx.lifecycle.*
import com.example.myot.memorybook.api.MemoryBookApi
import com.example.myot.memorybook.api.MemoryBookRequest
import com.example.myot.memorybook.api.MemoryBookResponse
import kotlinx.coroutines.launch

// 8/20 오류 수정 완
// 메모리북 뷰모델
// - MemoryBookApi를 외부에서 주입받도록 수정함
class MemoryBookViewModel(
    private val memoryBookApi: MemoryBookApi // 생성자 주입
) : ViewModel() {

    // 메모리북 섹션 데이터
    private val _sectionList = MutableLiveData<List<Section>>()
    val sectionList: LiveData<List<Section>> get() = _sectionList

    // 메모리북 생성 결과 LiveData
    private val _createResult = MutableLiveData<Result<MemoryBookResponse>>()
    val createResult: LiveData<Result<MemoryBookResponse>> get() = _createResult

    init {
        _sectionList.value = emptyList()
    }

    // 전체 섹션 교체
    fun replaceAllSections(newList: List<Section>) {
        _sectionList.value = newList
    }

    // 메모리북 생성 API 호출
    fun createMemoryBook(request: MemoryBookRequest) {
        viewModelScope.launch {
            try {
                val response = memoryBookApi.createMemoryBook(request)

                Log.d("API_RESPONSE", "code: ${response.code()}")
                Log.d("API_RESPONSE", "errorBody: ${response.errorBody()?.string()}")

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!

                    // 성공 응답 저장
                    _createResult.postValue(Result.success(body))

                    // API 응답 → Section 리스트 변환 (SectionUtils 활용)
                    val sections = body.success?.data?.content?.let {
                        SectionUtils.fromContent(it)
                    } ?: emptyList()

                    // ViewModel 데이터 갱신
                    _sectionList.postValue(sections)

                } else {
                    _createResult.postValue(Result.failure(Exception("서버 응답 오류")))
                }
            } catch (e: Exception) {
                _createResult.postValue(Result.failure(e))
            }
        }
    }
}
