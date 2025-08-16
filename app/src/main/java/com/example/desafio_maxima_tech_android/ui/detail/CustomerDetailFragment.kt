package com.example.desafio_maxima_tech_android.ui.detail

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.example.desafio_maxima_tech_android.R
import com.example.desafio_maxima_tech_android.databinding.FragmentCustomerDetailBinding

class CustomerDetailFragment : Fragment(R.layout.fragment_customer_detail) {

    private val args: CustomerDetailFragmentArgs by navArgs()
    private var binding: FragmentCustomerDetailBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentCustomerDetailBinding.bind(view).also { binding = it }
        b.tvTitle.text = args.customerName
        b.tvSub.text = "Código: ${args.customerId}"
        b.btnCheckStatus.setOnClickListener {
            // TODO: Call with API/status
        }
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }
}
