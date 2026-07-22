package com.example.myot.memorybook

import com.example.myot.memorybook.api.Content

// 8/20 오류 수정 완
object SectionUtils {
    // Section을 다루기 위한 유틸함수

    // 트리 구조를 평탄화하여 리스트로 변환
    fun flattenSections(sections: List<Section>): List<Section> {
        val flatList = mutableListOf<Section>()
        for (section in sections) {
            flatList.add(section)
            if (section.isExpanded && section.children.isNotEmpty()) {
                flatList.addAll(flattenSections(section.children))
            }
        }
        return flatList
    }

    // Section 리스트를 하나의 문단(문자열)로 변환
    fun convertSectionsToParagraph(sections: List<Section>): String {
        val builder = StringBuilder()
        for (section in sections) {
            val indent = "  ".repeat(section.depth)
            if (section.type == "header") {
                builder.appendLine("$indent• ${section.title}")
                if (section.content.isNotBlank()) {
                    builder.appendLine("$indent  ${section.content}")
                }
            } else { // paragraph
                if (section.content.isNotBlank()) {
                    builder.appendLine("$indent${section.content}")
                }
            }
        }
        return builder.toString().trim()
    }

    // API Content.blocks → Section 리스트 변환
    fun fromContent(content: Content): List<Section> {
        return content.blocks.mapIndexed { index, block ->
            Section(
                title = if (block.type == "header") block.data.text else "",
                content = if (block.type == "paragraph") block.data.text else "",
                depth = 0,
                type = block.type,
                level = block.data.level,
                order = index
            )
        }
    }
}
