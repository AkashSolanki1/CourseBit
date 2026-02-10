package com.aktech.skillverify.models

data class QuizModel(
    val id : String,
    val title : String,
    val subtitle : String,
    val time : String,
    var questionList:List<QuestionModel>
){
    constructor() : this("", "", "", "", emptyList())
}
 data class QuestionModel(
     val question:String,
     var options:List<String>,
     val correct:String,
 ){
     constructor(): this("", emptyList(),"")
 }
