package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QuizAdapter(
    private val quizzes: List<ManageQuizQuestion>,
    private val onEditClick: (ManageQuizQuestion) -> Unit,
    private val onDeleteClick: (ManageQuizQuestion) -> Unit
) : RecyclerView.Adapter<QuizAdapter.QuizViewHolder>() {

    class QuizViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvQuestion: TextView = view.findViewById(R.id.tv_quiz_question)
        val tvAnswer: TextView = view.findViewById(R.id.tv_quiz_answer)
        val btnEdit: ImageView = view.findViewById(R.id.btn_edit_quiz)
        val btnDelete: ImageView = view.findViewById(R.id.btn_delete_quiz)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quiz_manage, parent, false)
        return QuizViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        val quiz = quizzes[position]
        holder.tvQuestion.text = quiz.question
        
        val answerChar = when(quiz.correctAnswerIndex) {
            0 -> "A"
            1 -> "B"
            2 -> "C"
            3 -> "D"
            else -> "?"
        }
        
        // Display correct answer text if available
        val answerText = if (quiz.options.size > quiz.correctAnswerIndex) {
            quiz.options[quiz.correctAnswerIndex]
        } else {
            ""
        }
        
        holder.tvAnswer.text = "Đáp án đúng: $answerChar. $answerText"

        holder.btnEdit.setOnClickListener { onEditClick(quiz) }
        holder.btnDelete.setOnClickListener { onDeleteClick(quiz) }
    }

    override fun getItemCount() = quizzes.size
}