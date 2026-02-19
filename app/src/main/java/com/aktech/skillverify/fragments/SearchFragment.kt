package com.aktech.skillverify.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.aktech.skillverify.adapters.SearchCourseAdapter
import com.aktech.skillverify.databinding.FragmentCoursesBinding
import com.aktech.skillverify.models.QuizModel
import com.google.android.gms.ads.AdRequest
import com.google.firebase.database.FirebaseDatabase

class SearchFragment : Fragment() {

    private lateinit var binding: FragmentCoursesBinding

    private val courseList = mutableListOf<QuizModel>()
    private lateinit var adapter: SearchCourseAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentCoursesBinding.inflate(inflater, container, false)

        setupRecycler()
        loadCourses()
        setupSearch()
        loadBannerAd()
        setupBackButton()

        return binding.root
    }

    // ================= LOAD COURSES =================
    private fun loadCourses() {

        FirebaseDatabase.getInstance().reference
            .child("courses")
            .get()
            .addOnSuccessListener { snapshot ->

                courseList.clear()

                for (child in snapshot.children) {

                    val course = child.getValue(QuizModel::class.java)

                    course?.let {
                        it.courseId = child.key ?: ""
                        courseList.add(it)
                    }
                }

                adapter.updateList(courseList)
            }
    }

    // ================= SEARCH =================
    private fun setupSearch() {

        binding.searchUser.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable?) {

                val query = s.toString().lowercase()

                val filteredList = courseList.filter {
                    it.title.lowercase().contains(query) ||
                            it.subtitle.lowercase().contains(query)
                }

                adapter.updateList(filteredList)
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    // ================= RECYCLER =================
    private fun setupRecycler() {

        adapter = SearchCourseAdapter(emptyList())

        binding.courseRecycler.layoutManager =
            LinearLayoutManager(requireContext())

        binding.courseRecycler.adapter = adapter
    }

    // ================= ADS =================
    private fun loadBannerAd() {
        val adRequest = AdRequest.Builder().build()
        binding.adView.loadAd(adRequest)
    }

    // ================= BACK =================
    private fun setupBackButton() {
        binding.toolbarBackBtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.adView.destroy()
    }
}
