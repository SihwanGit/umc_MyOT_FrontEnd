package com.example.myot.memorybook

import com.example.myot.memorybook.api.Block
import com.example.myot.memorybook.api.BlockData
import java.io.Serializable
import java.util.UUID

// 목차 + 본문 블록을 정의하는 Section 클래스
// - API content.blocks 구조와 호환 가능하도록 type/level 필드를 추가
// - 목차/본문을 동시에 표현 가능
data class Section(
    val id: String = UUID.randomUUID().toString(),     // 고유 ID
    var title: String,                                 // 목차 제목 (header일 경우 제목 텍스트)
    var content: String = "",                          // 본문 내용 (paragraph 등)
    var depth: Int = 0,                                // 계층 깊이 (0: 대제목, 1: 부제목, ...)
    var isExpanded: Boolean = true,                    // 접기/펼치기 상태
    var children: ArrayList<Section> = arrayListOf(),  // 하위 섹션

    // ───── API 호환 필드 ─────────────────────────────
    var type: String = "paragraph",                    // 블록 타입 ("header", "paragraph" 등)
    var level: Int? = null,                             // header일 경우 level (2, 3...)
    var order: Int = 0                                  // 표시 순서
) : Serializable {

    // API의 Block 형태로 변환
    fun toBlock(): Block {
        return Block(
            type = type,
            data = BlockData(
                text = if (type == "header") title else content,
                level = level
            )
        )
    }
}
