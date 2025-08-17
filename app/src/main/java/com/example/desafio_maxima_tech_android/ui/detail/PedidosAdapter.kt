package com.example.desafio_maxima_tech_android.ui.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio_maxima_tech_android.databinding.ItemPedidoBinding
import com.example.desafio_maxima_tech_android.domain.model.Pedido
import java.text.NumberFormat
import java.util.Locale

class PedidosAdapter :
    ListAdapter<Pedido, PedidosAdapter.VH>(Diff) {

    object Diff : DiffUtil.ItemCallback<Pedido>() {
        override fun areItemsTheSame(oldItem: Pedido, newItem: Pedido) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Pedido, newItem: Pedido) = oldItem == newItem
    }

    inner class VH(private val b: ItemPedidoBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: Pedido) = with(b) {
            tvNumero.text = item.numeroRca
            tvData.text = item.data
            tvValor.text = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
                .format(item.valorTotal)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val inf = LayoutInflater.from(parent.context)
        return VH(ItemPedidoBinding.inflate(inf, parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
