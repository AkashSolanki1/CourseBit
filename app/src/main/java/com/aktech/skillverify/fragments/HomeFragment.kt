package com.aktech.skillverify.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.aktech.skillverify.adapters.QuizlistAdapter
import com.aktech.skillverify.databinding.FragmentHomeBinding
import com.aktech.skillverify.models.QuizModel
import com.google.firebase.database.FirebaseDatabase
import com.google.android.gms.ads.*

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var adapter: QuizlistAdapter
    private val quizModelList = mutableListOf<QuizModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentHomeBinding.inflate(inflater, container, false)

        MobileAds.initialize(requireContext())
        loadNativeAd()

        setupRecycler()
        getCourses()

        return binding.root
    }

    // ======================
    // Recycler Setup
    // ======================
    private fun setupRecycler() {
        adapter = QuizlistAdapter(quizModelList)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    // ======================
    // Fetch Courses
    // ======================
    private fun getCourses() {

        binding.progressBar.visibility = View.VISIBLE

        FirebaseDatabase.getInstance().reference
            .child("courses")   // 🔥 FIXED
            .get()
            .addOnSuccessListener { snapshot ->

                binding.progressBar.visibility = View.GONE
                quizModelList.clear()

                for (courseSnap in snapshot.children) {

                    val quiz = courseSnap.getValue(QuizModel::class.java)

                    quiz?.let {
                        it.courseId = courseSnap.key ?: ""   // 🔥 IMPORTANT
                        quizModelList.add(it)
                    }
                }

                // Sort courses
                quizModelList.sortBy { it.id.toInt() }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(
                    requireContext(),
                    "Failed to load courses",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // ======================
    // Native Ads
    // ======================
    private fun loadNativeAd() {

        val adLoader = AdLoader.Builder(
            requireContext(),
            "ca-app-pub-3940256099942544/2247696110"
        )
            .forNativeAd { nativeAd ->

                val adView = binding.nativeAdView

                adView.mediaView = binding.adMedia
                adView.headlineView = binding.adHeadline
                adView.callToActionView = binding.adCallToAction

                binding.adHeadline.text = nativeAd.headline

                nativeAd.callToAction?.let {
                    binding.adCallToAction.text = it
                    binding.adCallToAction.visibility = View.VISIBLE
                } ?: run {
                    binding.adCallToAction.visibility = View.GONE
                }

                adView.setNativeAd(nativeAd)
            }
            .build()

        adLoader.loadAd(AdRequest.Builder().build())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.nativeAdView.destroy()
    }
}
