package com.example.desafio_maxima_tech_android.ui.users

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
import com.example.desafio_maxima_tech_android.databinding.FragmentUsersBinding
import com.example.desafio_maxima_tech_android.ui.customers.Customer
import com.example.desafio_maxima_tech_android.ui.customers.CustomerAdapter
import com.example.desafio_maxima_tech_android.ui.customers.toCustomer
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class UsersFragment : Fragment(R.layout.fragment_users) {

    private val vm: UsersViewModel by viewModel()

    private var _binding: FragmentUsersBinding? = null
    private val binding get() = _binding!!

    private val adapter by lazy {
        CustomerAdapter { customer: Customer ->
            val idLong = customer.id.toLongOrNull()
            if (idLong != null) {
                val action = UsersFragmentDirections.actionUsersToCustomerDetail(
                    customerId = idLong,
                    customerName = customer.name
                )
                findNavController().navigate(action)
            } else {
                // TODO: mostrar feedback de ID invalido (Snackbar/Toast) se fizer sentido
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentUsersBinding.bind(view)

        binding.rvCustomers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
            adapter = this@UsersFragment.adapter
        }

        // Se tiver SwipeRefresh no XML (ex.: binding.swipeUsers), ligue-o:
        // binding.swipeUsers.setOnRefreshListener { vm.onPullToRefresh() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collectLatest { st ->
                    // binding.swipeUsers.isRefreshing = st.isLoading
                    adapter.submitList(st.clientes.map { it.toCustomer() })

                    // Exemplos, caso tenha no layout:
                    // binding.emptyState.isVisible = !st.isLoading && st.clientes.isEmpty()
                    // binding.offlineBanner.isVisible = st.isOffline
                    // binding.errorView.isVisible = st.error != null
                }
            }
        }
    }

    override fun onDestroyView() {
        // Evita memory leak do RecyclerView/Adapter
        binding.rvCustomers.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
