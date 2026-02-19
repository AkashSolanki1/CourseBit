package com.aktech.skillverify.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.aktech.skillverify.activities.QuizActivity
import com.aktech.skillverify.databinding.ItemSearchCourseBinding
import com.aktech.skillverify.models.QuizModel

class SearchCourseAdapter(
    private var list: List<QuizModel>
) : RecyclerView.Adapter<SearchCourseAdapter.VH>() {

    inner class VH(val binding: ItemSearchCourseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSearchCourseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: VH, position: Int) {

        val model = list[position]

        holder.binding.apply {

            courseTitle.text = model.title
            courseSubtitle.text = model.subtitle
            courseTime.text = "${model.time} min"

            root.setOnClickListener {

                val intent = Intent(root.context, QuizActivity::class.java)

                intent.putExtra("COURSE_ID", model.courseId)
                intent.putExtra("COURSE_NAME", model.title)
                intent.putExtra("TIME", model.time)

                root.context.startActivity(intent)
            }
        }
    }

    fun updateList(newList: List<QuizModel>) {
        list = newList
        notifyDataSetChanged()
    }
}
