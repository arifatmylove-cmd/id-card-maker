package com.idcardmaker.ui

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.idcardmaker.databinding.FragmentPreviewBinding
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.TemplateFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class PreviewFragment : Fragment() {
    private var _binding: FragmentPreviewBinding? = null
    private val binding get() = _binding!!
    private var renderedBitmap: Bitmap? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPreviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val countryCode = arguments?.getString("country_code") ?: return
        val idTypeId   = arguments?.getString("id_type_id") ?: return
        val firstName  = arguments?.getString("first_name") ?: ""
        val lastName   = arguments?.getString("last_name") ?: ""
        val dob        = arguments?.getString("dob") ?: ""
        val gender     = arguments?.getString("gender") ?: ""
        val photoUriStr= arguments?.getString("photo_uri")

        binding.progressBar.visibility = View.VISIBLE
        binding.ivCardPreview.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            val photoBitmap = photoUriStr?.let { uriStr ->
                try {
                    val uri = Uri.parse(uriStr)
                    val stream = requireContext().contentResolver.openInputStream(uri)
                    BitmapFactory.decodeStream(stream)
                } catch (e: Exception) { null }
            }

            val idCard = IdCard(
                countryCode = countryCode,
                idTypeId = idTypeId,
                firstName = firstName,
                lastName = lastName,
                dateOfBirth = dob,
                gender = gender,
                photo = photoBitmap
            )

            val template = TemplateFactory.get(idTypeId)
            val bitmap = template.render(idCard)
            renderedBitmap = bitmap

            withContext(Dispatchers.Main) {
                binding.progressBar.visibility = View.GONE
                binding.ivCardPreview.visibility = View.VISIBLE
                binding.ivCardPreview.setImageBitmap(bitmap)
                binding.btnSave.isEnabled = true
                binding.btnShare.isEnabled = true
            }
        }

        binding.btnSave.isEnabled = false
        binding.btnShare.isEnabled = false

        binding.btnSave.setOnClickListener { saveToGallery() }
        binding.btnShare.setOnClickListener { shareCard() }
        binding.btnNewCard.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun saveToGallery() {
        val bmp = renderedBitmap ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val filename = "IDCard_${System.currentTimeMillis()}.png"
                val stream: OutputStream
                val uri: Uri

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/IDCardMaker")
                    }
                    val resolver = requireContext().contentResolver
                    uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)!!
                    stream = resolver.openOutputStream(uri)!!
                } else {
                    val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "IDCardMaker")
                    dir.mkdirs()
                    val file = File(dir, filename)
                    stream = FileOutputStream(file)
                    uri = Uri.fromFile(file)
                }

                bmp.compress(Bitmap.CompressFormat.PNG, 100, stream)
                stream.close()

                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "✅ ID Card saved to Gallery!", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Save failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun shareCard() {
        val bmp = renderedBitmap ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val cacheDir = File(requireContext().cacheDir, "shared_ids")
                cacheDir.mkdirs()
                val file = File(cacheDir, "id_card_share.png")
                FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

                val shareUri = FileProvider.getUriForFile(
                    requireContext(), "${requireContext().packageName}.provider", file
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, shareUri)
                    putExtra(Intent.EXTRA_TEXT, "My ID Card — Generated with ID Card Maker")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                withContext(Dispatchers.Main) {
                    startActivity(Intent.createChooser(intent, "Share ID Card via"))
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Share failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
