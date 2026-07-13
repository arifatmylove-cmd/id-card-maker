package com.idcardmaker.ui

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.idcardmaker.R
import com.idcardmaker.databinding.FragmentDetailsInputBinding
import com.idcardmaker.models.CountryRepository
import java.util.Calendar

class DetailsInputFragment : Fragment() {
    private var _binding: FragmentDetailsInputBinding? = null
    private val binding get() = _binding!!
    private var selectedPhotoUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedPhotoUri = it
            Glide.with(this).load(it).centerCrop().into(binding.ivPhoto)
            binding.tvPhotoHint.visibility = View.GONE
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetailsInputBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val countryCode = arguments?.getString("country_code") ?: return
        val idTypeId = arguments?.getString("id_type_id") ?: return
        val country = CountryRepository.findCountry(countryCode)
        val idType = CountryRepository.findIdType(countryCode, idTypeId)

        binding.tvFormTitle.text = "${country?.flag ?: ""} ${idType?.name ?: "ID Card"}"
        binding.tvFormSubtitle.text = country?.name ?: ""

        // Photo picker
        binding.cardPhoto.setOnClickListener { pickImage.launch("image/*") }
        binding.btnChangePhoto.setOnClickListener { pickImage.launch("image/*") }

        // Date picker
        binding.etDob.setOnClickListener { showDatePicker() }
        binding.etDob.isFocusable = false

        // Gender chips
        binding.chipMale.setOnClickListener {
            binding.chipMale.isChecked = true
            binding.chipFemale.isChecked = false
        }
        binding.chipFemale.setOnClickListener {
            binding.chipFemale.isChecked = true
            binding.chipMale.isChecked = false
        }

        binding.btnGenerate.setOnClickListener {
            val firstName = binding.etFirstName.text.toString().trim()
            val lastName = binding.etLastName.text.toString().trim()
            val dob = binding.etDob.text.toString().trim()
            val gender = when {
                binding.chipMale.isChecked -> "Male"
                binding.chipFemale.isChecked -> "Female"
                else -> ""
            }

            if (firstName.isBlank()) { binding.etFirstName.error = "Required"; return@setOnClickListener }
            if (lastName.isBlank()) { binding.etLastName.error = "Required"; return@setOnClickListener }
            if (dob.isBlank()) { Toast.makeText(requireContext(), "Please select date of birth", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            if (gender.isBlank()) { Toast.makeText(requireContext(), "Please select gender", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            if (selectedPhotoUri == null) { Toast.makeText(requireContext(), "Please add a photo", Toast.LENGTH_SHORT).show(); return@setOnClickListener }

            val bundle = Bundle().apply {
                putString("country_code", countryCode)
                putString("id_type_id", idTypeId)
                putString("first_name", firstName)
                putString("last_name", lastName)
                putString("dob", dob)
                putString("gender", gender)
                putString("photo_uri", selectedPhotoUri.toString())
            }
            findNavController().navigate(R.id.action_details_to_preview, bundle)
        }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, year, month, day ->
            val formatted = String.format("%02d-%02d-%04d", day, month + 1, year)
            binding.etDob.setText(formatted)
        }, cal.get(Calendar.YEAR) - 25, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
