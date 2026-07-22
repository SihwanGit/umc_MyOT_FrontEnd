package com.example.myot.memorybook

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myot.databinding.ActivityEditMemoryBinding
import com.example.myot.memorybook.SectionUtils.flattenSections
import com.example.myot.memorybook.api.Block
import com.example.myot.memorybook.api.BlockData
import com.example.myot.memorybook.api.Content
import com.example.myot.memorybook.api.MemoryBookRequest
import com.example.myot.memorybook.api.MemoryBookRetrofitClient
import com.google.gson.Gson
// 8/20 오류 수정 완

// 메모리북 수정 화면 액티비티
class EditMemoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditMemoryBinding // 뷰 바인딩
    private lateinit var editAdapter: SectionEditAdapter // 편집용 리사이클러뷰 어댑터
    private lateinit var contentAdapter: ContentAdapter // 본문 어댑터
    private lateinit var tocAdapter: TocAdapter // 목차 어댑터
    private lateinit var viewModel: MemoryBookViewModel // 뷰모델
    private var originalSections: List<Section> = emptyList() // 원래 섹션

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditMemoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ViewModel 생성 (MemoryBookApi를 주입)
        val memoryBookApi = MemoryBookRetrofitClient.memoryBookApi
        val factory = MemoryBookViewModelFactory(memoryBookApi)
        viewModel = ViewModelProvider(this, factory)[MemoryBookViewModel::class.java]

        // 기존 섹션 받아오기
        originalSections = intent.getSerializableExtra("sections") as? List<Section> ?: emptyList()
        val flatList = flattenSections(originalSections)

        // 편집 어댑터 설정
        editAdapter = SectionEditAdapter(flatList.toMutableList())
        binding.editRecycler.apply {
            layoutManager = LinearLayoutManager(this@EditMemoryActivity)
            adapter = editAdapter
        }

        // 본문 어댑터 설정
        contentAdapter = ContentAdapter(emptyList()) { section ->
            section.isExpanded = !section.isExpanded
            contentAdapter.notifyDataSetChanged()
        }

        // 목차 어댑터 설정
        tocAdapter = TocAdapter(emptyList()) { section ->
            // 목차 클릭 시 해당 본문 위치로 스크롤
            val pos = contentAdapter.getCurrentList().indexOf(section)
            if (pos != -1) binding.editRecycler.scrollToPosition(pos)
        }

        // API 응답 관찰
        viewModel.createResult.observe(this) { result ->
            result.onSuccess { response ->
                Toast.makeText(this, "메모리북 생성 성공!", Toast.LENGTH_SHORT).show()

                // ── API 응답을 Section 리스트로 변환 (NPE 방지 + SectionUtils 재사용) ──
                val newSections = response.success?.data?.content?.let {
                    SectionUtils.fromContent(it)
                } ?: emptyList()

                // 본문/목차 UI 업데이트
                contentAdapter.submitList(newSections)
                tocAdapter.submitList(newSections)

            }.onFailure {
                Toast.makeText(this, "에러: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // 저장 버튼 클릭 리스너
        binding.saveButton.setOnClickListener {
            val modifiedList = editAdapter.getModifiedList()

            // 추후 제목 EditText 추가 시 바인딩 처리 필요
            val title = "임시 제목" // 현재는 하드코딩된 임시 제목
            val paragraph = SectionUtils.convertSectionsToParagraph(modifiedList)

            // 새로운 블록 구조 생성 (예: 제목 + 본문)
            val blocks = listOf(
                Block(
                    type = "header",
                    data = BlockData(text = "1. 감상", level = 2)
                ),
                Block(
                    type = "paragraph",
                    data = BlockData(text = paragraph)
                )
            )

            // 서버에 보낼 Request 객체 생성
            val request = MemoryBookRequest(
                targetType = "MUSICAL", // 예시: 뮤지컬
                targetId = 1,           // 예시 ID
                title = title,
                content = Content(blocks) // 블록 구조
            )

            // 디버깅용 JSON 출력
            val requestJson = Gson().toJson(request)
            Log.d("MemoryBookRequest_JSON", requestJson)

            // API 호출
            viewModel.createMemoryBook(request)
        }

        // 새 섹션 추가 버튼 클릭 리스너
        binding.addButton.setOnClickListener {
            val newSection = Section(
                title = "새 항목",
                content = "",
                depth = 0
            )
            editAdapter.addSection(newSection)

            // 추가 후 스크롤 맨 아래로 이동
            binding.editRecycler.post {
                binding.editRecycler.scrollToPosition(editAdapter.itemCount - 1)
            }
        }
    }
}
