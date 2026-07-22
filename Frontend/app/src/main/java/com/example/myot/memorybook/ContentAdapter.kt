package com.example.myot.memorybook

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myot.R
// 8/20 오류 수정 완

// 본문 표시 어댑터
// - Section 리스트를 기반으로 제목/본문을 모두 출력
// - header/paragraph 타입 구분하여 UI 처리
class ContentAdapter(
    private var items: List<Section>,
    private val onToggle: (Section) -> Unit
) : RecyclerView.Adapter<ContentAdapter.ContentViewHolder>() {

    inner class ContentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(R.id.sectionTitle)
        val contentText: TextView = itemView.findViewById(R.id.sectionContent)
        val toggleIcon: ImageView = itemView.findViewById(R.id.arrowIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_section_content, parent, false)
        return ContentViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContentViewHolder, position: Int) {
        val section = items[position]

        // Section 타입에 따라 제목/본문 표시
        if (section.type == "header") {
            holder.titleText.text = section.title
            holder.contentText.text = section.content
        } else {
            holder.titleText.text = ""
            holder.contentText.text = section.content
        }

        // 들여쓰기 (depth 기반)
        val params = holder.titleText.layoutParams as ViewGroup.MarginLayoutParams
        params.marginStart = section.depth * 24
        holder.titleText.layoutParams = params

        // 화살표 아이콘 방향 설정
        holder.toggleIcon.setImageResource(R.drawable.ic_home_extend)
        holder.toggleIcon.rotation = if (section.isExpanded) 0f else -90f

        holder.toggleIcon.setOnClickListener {
            onToggle(section)
        }

        // 내용 보이기/숨기기
        holder.contentText.visibility = if (section.isExpanded) View.VISIBLE else View.GONE
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<Section>) {
        items = newItems
        notifyDataSetChanged()
    }

    fun getCurrentList(): List<Section> = items
}
