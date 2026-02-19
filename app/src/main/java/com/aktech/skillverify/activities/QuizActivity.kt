package com.aktech.skillverify.activities

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.aktech.skillverify.R
import com.aktech.skillverify.databinding.ActivityQuizBinding
import com.aktech.skillverify.models.QuestionModel
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.firebase.database.FirebaseDatabase

class QuizActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: ActivityQuizBinding

    private var questionList = mutableListOf<QuestionModel>()
    private var currentQuestionIndex = 0
    private var selectedAnswer = ""
    private var score = 0

    private var courseId = ""
    private var courseName = ""
    private var time = 10

    // ===== AD =====
    private var startInterstitial: InterstitialAd? = null

    // ===== CONTROL FLAGS =====
    private var isDataLoaded = false
    private var isAdFinished = false

    private var adsToShow = 3
    private var currentAdCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔥 GET DATA
        courseId = intent.getStringExtra("COURSE_ID") ?: ""
        courseName = intent.getStringExtra("COURSE_NAME") ?: "Course"
        time = intent.getIntExtra("TIME", 10)

        if (courseId.isEmpty()) {
            Toast.makeText(this, "Invalid course", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        MobileAds.initialize(this)

        // 🔥 SHOW LOADING
        binding.progressBar.visibility = View.VISIBLE

        loadQuestionsFromFirebase()
        loadStartInterstitial()
    }

    // ====================================================
    // 🔥 LOAD QUESTIONS
    // ====================================================
    private fun loadQuestionsFromFirebase() {

        FirebaseDatabase.getInstance().reference
            .child("courses")
            .child(courseId)
            .child("questions")
            .get()
            .addOnSuccessListener { snapshot ->

                questionList.clear()

                for (qSnap in snapshot.children) {
                    val question = qSnap.getValue(QuestionModel::class.java)
                    question?.let { questionList.add(it) }
                }

                if (questionList.isEmpty()) {
                    Toast.makeText(this, "No questions found", Toast.LENGTH_SHORT).show()
                    finish()
                    return@addOnSuccessListener
                }

                // 🔥 Shuffle questions
                questionList.shuffle()

                // 🔥 Shuffle options
                questionList = questionList.map {
                    QuestionModel(
                        question = it.question,
                        options = it.options.shuffled(),
                        correct = it.correct
                    )
                }.toMutableList()

                isDataLoaded = true
                startQuizIfReady()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load quiz", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    // ====================================================
    // 🔥 LOAD START AD
    // ====================================================
    private fun loadStartInterstitial() {

        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            this,
            "ca-app-pub-3940256099942544/1033173712",
            adRequest,
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    startInterstitial = interstitialAd
                    showStartAdIfReady()
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    isAdFinished = true
                    startQuizIfReady()
                }
            }
        )
    }

    private fun showStartAdIfReady() {

        if (startInterstitial != null) {

            startInterstitial?.fullScreenContentCallback =
                object : FullScreenContentCallback() {

                    override fun onAdDismissedFullScreenContent() {
                        isAdFinished = true
                        startQuizIfReady()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        isAdFinished = true
                        startQuizIfReady()
                    }
                }

            startInterstitial?.show(this)

        } else {
            isAdFinished = true
            startQuizIfReady()
        }
    }

    // ====================================================
    // 🔥 START ONLY WHEN READY
    // ====================================================
    private fun startQuizIfReady() {
        if (isDataLoaded && isAdFinished) {
            startQuiz()
        }
    }

    // ====================================================
    // 🚀 START QUIZ
    // ====================================================
    private fun startQuiz() {

        binding.progressBar.visibility = View.GONE

        binding.apply {
            btn0.setOnClickListener(this@QuizActivity)
            btn1.setOnClickListener(this@QuizActivity)
            btn2.setOnClickListener(this@QuizActivity)
            btn3.setOnClickListener(this@QuizActivity)
            nextBtn.setOnClickListener(this@QuizActivity)
        }

        loadQuestion()
        startTimer()
    }

    // ====================================================
    // ⏳ TIMER
    // ====================================================
    private fun startTimer() {

        val totalTimeInMillis = time * 60 * 1000L

        object : CountDownTimer(totalTimeInMillis, 1000L) {

            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                val minutes = seconds / 60
                val remainingSeconds = seconds % 60

                binding.timerIndicatorTextview.text =
                    String.format("%02d:%02d", minutes, remainingSeconds)
            }

            override fun onFinish() {
                finishQuiz()
            }
        }.start()
    }

    // ====================================================
    // 📚 LOAD QUESTION
    // ====================================================
    private fun loadQuestion() {

        selectedAnswer = ""

        if (currentQuestionIndex == questionList.size) {
            finishQuiz()
            return
        }

        val q = questionList[currentQuestionIndex]

        binding.apply {

            questionIndicatorTextview.text =
                "Question ${currentQuestionIndex + 1}/${questionList.size}"

            questionProgressIndicator.progress =
                ((currentQuestionIndex + 1).toFloat() / questionList.size * 100).toInt()

            questionTextview.text = q.question

            btn0.text = q.options[0]
            btn1.text = q.options[1]
            btn2.text = q.options[2]
            btn3.text = q.options[3]
        }
    }

    // ====================================================
    // 🏁 FINISH QUIZ
    // ====================================================
    private fun finishQuiz() {

        val totalQuestions = questionList.size
        val percentage = ((score.toFloat() / totalQuestions) * 100).toInt()

        showSequentialAdsThenOpenResult(percentage, totalQuestions)
    }

    // ====================================================
    // 🔥 ADS AFTER QUIZ
    // ====================================================
    private fun showSequentialAdsThenOpenResult(
        percentage: Int,
        totalQuestions: Int
    ) {

        if (currentAdCount >= adsToShow) {
            openResultScreen(percentage, totalQuestions)
            return
        }

        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            this,
            "ca-app-pub-3940256099942544/1033173712",
            adRequest,
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(interstitialAd: InterstitialAd) {

                    interstitialAd.fullScreenContentCallback =
                        object : FullScreenContentCallback() {

                            override fun onAdDismissedFullScreenContent() {
                                currentAdCount++
                                showSequentialAdsThenOpenResult(
                                    percentage,
                                    totalQuestions
                                )
                            }

                            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                                currentAdCount++
                                showSequentialAdsThenOpenResult(
                                    percentage,
                                    totalQuestions
                                )
                            }
                        }

                    interstitialAd.show(this@QuizActivity)
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    openResultScreen(percentage, totalQuestions)
                }
            }
        )
    }

    private fun openResultScreen(
        percentage: Int,
        totalQuestions: Int
    ) {

        val intent = Intent(this, QuizResultActivity::class.java)
        intent.putExtra("PERCENTAGE", percentage)
        intent.putExtra("SCORE", score)
        intent.putExtra("COURSE_NAME", courseName)
        intent.putExtra("TOTAL", totalQuestions)

        startActivity(intent)
        finish()
    }

    // ====================================================
    // CLICK
    // ====================================================
    override fun onClick(view: View?) {

        binding.apply {
            btn0.setBackgroundColor(getColor(R.color.gray))
            btn1.setBackgroundColor(getColor(R.color.gray))
            btn2.setBackgroundColor(getColor(R.color.gray))
            btn3.setBackgroundColor(getColor(R.color.gray))
        }

        val clickedBtn = view as Button

        if (clickedBtn.id == R.id.next_btn) {

            if (selectedAnswer.isEmpty()) {
                Toast.makeText(this, "Select an answer", Toast.LENGTH_SHORT).show()
                return
            }

            if (selectedAnswer == questionList[currentQuestionIndex].correct) {
                score++
            }

            currentQuestionIndex++
            loadQuestion()

        } else {
            selectedAnswer = clickedBtn.text.toString()
            clickedBtn.setBackgroundColor(getColor(R.color.option_default))
        }
    }
}
