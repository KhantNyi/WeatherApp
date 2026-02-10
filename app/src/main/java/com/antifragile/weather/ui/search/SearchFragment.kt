package com.antifragile.weather.ui.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.antifragile.weather.R
import com.antifragile.weather.databinding.FragmentSearchBinding

class SearchFragment : Fragment() {
    
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: SearchViewModel by viewModels()
    private lateinit var resultsAdapter: SearchResultsAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        setupObservers()
    }
    
    private fun setupUI() {
        resultsAdapter = SearchResultsAdapter { result ->
            val bundle = bundleOf(
                "cityId" to -1L,
                "cityName" to result.name,
                "latitude" to result.latitude.toFloat(),
                "longitude" to result.longitude.toFloat(),
                "country" to result.country,
                "admin1" to result.admin1
            )
            findNavController().navigate(R.id.action_search_to_cityDetail, bundle)
        }
        
        binding.recyclerResults.adapter = resultsAdapter
        
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.editSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.search(s?.toString() ?: "")
            }
        })
        
        binding.editSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.search(binding.editSearch.text.toString())
                true
            } else {
                false
            }
        }
        
        // Focus search field
        binding.editSearch.requestFocus()
    }
    
    private fun setupObservers() {
        viewModel.searchResults.observe(viewLifecycleOwner) { results ->
            resultsAdapter.submitList(results)
            binding.textEmpty.visibility = if (results.isEmpty() && binding.editSearch.text.isNullOrEmpty()) View.VISIBLE else View.GONE
            binding.recyclerResults.visibility = if (results.isNotEmpty()) View.VISIBLE else View.GONE
        }
        
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
