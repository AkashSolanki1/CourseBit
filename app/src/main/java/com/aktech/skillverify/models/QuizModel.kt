package com.aktech.skillverify.models
data class QuizModel(
    var id: String = "",
    var title: String = "",
    var subtitle: String = "",
    var time: Int = 0,
    var totalQuestions: Int = 0,
    var questions: Map<String, QuestionModel>? = null,
    var courseId: String = ""
)
data class QuestionModel(
    var question: String = "",
    var options: List<String> = emptyList(),
    var correct: String = ""
)
