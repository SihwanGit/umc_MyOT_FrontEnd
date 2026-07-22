package com.example.myot.memorybook

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myot.R
// 8/20 오류 수정 완

// 목차(TOC: Table of Contents)를 표시하는 어댑터
// - Section 구조에서 type이 "header"인 항목만 표시
// - depth 값에 따라 들여쓰기 적용
class TocAdapter(
    private var items: List<Section>,
    private val onClick: (Section) -> Unit
) : RecyclerView.Adapter<TocAdapter.TocViewHolder>() {

    inner class TocViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(R.id.tocTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TocViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_toc, parent, false)
        return TocViewHolder(view)
    }

    override fun onBindViewHolder(holder: TocViewHolder, position: Int) {
        val section = items[position]

        // header 타입만 제목 표시, paragraph 등은 숨김 처리
        holder.titleText.text = if (section.type == "header") section.title else ""

        // 들여쓰기 (depth에 따라 마진 적용)
        val params = holder.titleText.layoutParams as ViewGroup.MarginLayoutParams
        params.marginStart = section.depth * 24
        holder.titleText.layoutParams = params

        // 클릭 시 onClick 콜백 호출 (예: 본문 스크롤 이동)
        holder.itemView.setOnClickListener {
            onClick(section)
        }
    }

    override fun getItemCount(): Int = items.size

    // 새로운 목차 리스트 갱신
    fun submitList(newItems: List<Section>) {
        // header 타입만 필터링하여 표시
        items = newItems.filter { it.type == "header" }
        notifyDataSetChanged()
    }
}
