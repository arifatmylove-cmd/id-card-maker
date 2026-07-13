package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard

class UsaStateIdTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap {
        val modified = card.copy(additionalFields = card.additionalFields + mapOf("is_state_id" to "true"))
        return UsaDriversLicenseTemplate().render(modified, width, height).also { bmp ->
            val canvas = Canvas(bmp)
            DrawUtils.drawText(canvas, "IDENTIFICATION CARD", width / 2f, height * 0.25f,
                height * 0.046f, Color.WHITE, bold = true, align = Paint.Align.CENTER)
        }
    }
}
