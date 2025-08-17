// ui/home/HomeFragment.kt (trecho)
class HomeFragment : Fragment(R.layout.fragment_home) {
    private val vm: HomeViewModel by viewModel()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = ClientesAdapter() // seu RecyclerView.Adapter
        binding.recyclerView.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { vm.onPullToRefresh() }

        lifecycleScope.launchWhenStarted {
            vm.state.collect { st ->
                binding.swipeRefresh.isRefreshing = st.isLoading
                adapter.submitList(st.clientes)
                binding.offlineBanner.isVisible = st.isOffline
                binding.emptyState.isVisible = !st.isLoading && st.clientes.isEmpty()
                st.error?.let { /* mostrar Snackbar/Toast */ }
            }
        }
    }
}
