package com.idcardmaker.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.idcardmaker.R
import com.idcardmaker.databinding.FragmentCountrySelectBinding
import com.idcardmaker.databinding.ItemCountryBinding
import com.idcardmaker.models.Country
import com.idcardmaker.models.CountryRepository

class CountrySelectFragment : Fragment() {
    private var _binding: FragmentCountrySelectBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCountrySelectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvCountries.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCountries.adapter = CountryAdapter(CountryRepository.countries) { country ->
            val bundle = Bundle().apply { putString("country_code", country.code) }
            findNavController().navigate(R.id.action_country_to_idtype, bundle)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

class CountryAdapter(
    private val countries: List<Country>,
    private val onClick: (Country) -> Unit
) : RecyclerView.Adapter<CountryAdapter.VH>() {

    inner class VH(val binding: ItemCountryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemCountryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = countries[position]
        holder.binding.tvFlag.text = c.flag
        holder.binding.tvCountryName.text = c.name
        holder.binding.tvIdCount.text = "${c.idTypes.size} ID type${if (c.idTypes.size != 1) "s" else ""}"
        holder.itemView.setOnClickListener { onClick(c) }
    }

    override fun getItemCount() = countries.size
}
