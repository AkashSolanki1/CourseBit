package com.aktech.skillverify.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.aktech.skillverify.adapters.QuizlistAdapter
import com.aktech.skillverify.databinding.FragmentHomeBinding
import com.aktech.skillverify.models.QuizModel
import com.google.firebase.database.FirebaseDatabase
import com.google.android.gms.ads.*

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var quizModelList: MutableList<QuizModel>
    private lateinit var adapter: QuizlistAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentHomeBinding.inflate(inflater, container, false)

        MobileAds.initialize(requireContext())
        loadNativeAd()

        quizModelList = mutableListOf()
        getDataFromFirebase()

        return binding.root
    }

    private fun setUpRecyclerView() {
        binding.progressBar.visibility = View.GONE
        adapter = QuizlistAdapter(quizModelList)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun getDataFromFirebase() {
        binding.progressBar.visibility = View.VISIBLE

        FirebaseDatabase.getInstance().reference.get()
            .addOnSuccessListener { snapshot ->
                quizModelList.clear()
                for (child in snapshot.children) {
                    val quiz = child.getValue(QuizModel::class.java)
                    quiz?.let { quizModelList.add(it) }
                }
                setUpRecyclerView()
            }
    }

    private fun loadNativeAd() {

        val adLoader = AdLoader.Builder(
            requireContext(),
            "ca-app-pub-3940256099942544/2247696110"
        )
            .forNativeAd { nativeAd ->

                val adView = binding.nativeAdView

                // Bind views
                adView.mediaView = binding.adMedia
                adView.headlineView = binding.adHeadline
                adView.callToActionView = binding.adCallToAction

                // Populate data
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
}
