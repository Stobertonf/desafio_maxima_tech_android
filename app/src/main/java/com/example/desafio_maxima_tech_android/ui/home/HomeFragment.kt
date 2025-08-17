package com.example.desafio_maxima_tech_android.ui.home

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.desafio_maxima_tech_android.R
import com.example.desafio_maxima_tech_android.databinding.FragmentHomeBinding
import com.example.desafio_maxima_tech_android.ui.customers.Customer
import com.example.desafio_maxima_tech_android.ui.customers.CustomerAdapter
import com.example.desafio_maxima_tech_android.ui.customers.toCustomer
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val vm: HomeViewModel by viewModel()

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        val adapter = CustomerAdapter { customer: Customer ->
            val idLong = customer.id.toLongOrNull()
            if (idLong != null) {
                // ETAPA 4: envia também o customerName via Safe Args
                val action = HomeFragmentDirections.actionHomeToCustomerDetail(
                    customerId = idLong,
                    customerName = customer.name
                )
                findNavController().navigate(action)
            }
        }

        binding.rvClientes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvClientes.adapter = adapter

        binding.swipe.setOnRefreshListener { vm.onPullToRefresh() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collect { st ->
                    binding.swipe.isRefreshing = st.isLoading
                    adapter.submitList(st.clientes.map { it.toCustomer() })

                    binding.root.findViewById<View>(R.id.offlineBanner)?.isVisible = st.isOffline
                    binding.root.findViewById<View>(R.id.emptyState)?.isVisible =
                        !st.isLoading && st.clientes.isEmpty()
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
