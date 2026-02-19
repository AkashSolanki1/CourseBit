package com.aktech.skillverify.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.aktech.skillverify.activities.QuizActivity
import com.aktech.skillverify.databinding.QuizItemRecyclerRowBinding
import com.aktech.skillverify.models.QuizModel

class QuizlistAdapter(
    private val quizModelList: List<QuizModel>
) : RecyclerView.Adapter<QuizlistAdapter.MyViewHolder>() {

    class MyViewHolder(
        private val binding: QuizItemRecyclerRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(model: QuizModel) {

            binding.apply {
                quizTitleText.text = model.title
                quizTimeText.text = "${model.time} min"
                quizSubtitleText.text = model.subtitle

                root.setOnClickListener {

                    // 🔥 Pass courseId to QuizActivity
                    val intent = Intent(root.context, QuizActivity::class.java)

                    intent.putExtra("COURSE_ID", model.courseId)
                    intent.putExtra("COURSE_NAME", model.title)
                    intent.putExtra("TIME", model.time)

                    root.context.startActivity(intent)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = QuizItemRecyclerRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyViewHolder(binding)
    }

    override fun getItemCount(): Int = quizModelList.size

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.bind(quizModelList[position])
    }
}
