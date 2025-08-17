package com.example.desafio_maxima_tech_android.ui.users

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.desafio_maxima_tech_android.R
import com.example.desafio_maxima_tech_android.databinding.FragmentUsersBinding
import com.example.desafio_maxima_tech_android.ui.customers.Customer
import com.example.desafio_maxima_tech_android.ui.customers.CustomerAdapter

class UsersFragment : Fragment(R.layout.fragment_users) {

    private var binding: FragmentUsersBinding? = null
    private lateinit var adapter: CustomerAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentUsersBinding.bind(view).also { binding = it }

        adapter = CustomerAdapter { customer ->
            val idLong = customer.id.toLongOrNull()
            if (idLong != null) {
                val action = UsersFragmentDirections
                    .actionUsersToCustomerDetail(
                        customerId = idLong,
                        customerName = customer.name
                    )
                findNavController().navigate(action)
            } else {
                // opcional: tratar ID inválido (Toast/Snackbar)
            }
        }

        b.rvCustomers.layoutManager = LinearLayoutManager(requireContext())
        b.rvCustomers.adapter = adapter
        val items = listOf(
            Customer("40795", "A E D REMEDIOS E PERFUMARIA - EIRLI", "CNPJ 10.766.206/0002-61"),
            Customer("848246", "A F DA SILVA TUCUMA", "CPF 421.800.637-00")
        )
        adapter.submitList(items)
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }
}
