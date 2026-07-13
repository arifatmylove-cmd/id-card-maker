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
import com.idcardmaker.databinding.FragmentIdTypeSelectBinding
import com.idcardmaker.databinding.ItemIdTypeBinding
import com.idcardmaker.models.CountryRepository
import com.idcardmaker.models.IdType

class IdTypeSelectFragment : Fragment() {
    private var _binding: FragmentIdTypeSelectBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentIdTypeSelectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val countryCode = arguments?.getString("country_code") ?: return
        val country = CountryRepository.findCountry(countryCode) ?: return

        binding.tvCountryTitle.text = "${country.flag} ${country.name}"
        binding.rvIdTypes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvIdTypes.adapter = IdTypeAdapter(country.idTypes) { idType ->
            val bundle = Bundle().apply {
                putString("country_code", countryCode)
                putString("id_type_id", idType.id)
            }
            findNavController().navigate(R.id.action_idtype_to_details, bundle)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

class IdTypeAdapter(
    private val types: List<IdType>,
    private val onClick: (IdType) -> Unit
) : RecyclerView.Adapter<IdTypeAdapter.VH>() {

    inner class VH(val binding: ItemIdTypeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemIdTypeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = types[position]
        holder.binding.tvIdTypeName.text = t.name
        holder.binding.tvIdTypeDesc.text = t.description
        holder.itemView.setOnClickListener { onClick(t) }
    }

    override fun getItemCount() = types.size
}
