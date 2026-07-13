package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawText

class GermanyNationalIdTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FAF8F0") })
        // Gold/olive gradient
        val hH = h * 0.19f
        drawRoundRect(RectF(0f, 0f, w, hH + 4f), 28f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, hH, Color.parseColor("#4A4A1A"), Color.parseColor("#6B6B2A"), Shader.TileMode.CLAMP)
        })
        // Black eagle watermark (simplified)
        val ep = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1A1A1A"); alpha = 60 }
        drawOval(RectF(w * 0.55f, h * 0.15f, w * 0.9f, h * 0.7f), ep)

        drawText(this, "BUNDESREPUBLIK DEUTSCHLAND", w * 0.18f, hH * 0.38f, h * 0.038f, Color.WHITE, bold = true)
        drawText(this, "PERSONALAUSWEIS", w * 0.18f, hH * 0.7f, h * 0.05f, Color.parseColor("#FFD700"), bold = true)

        // German eagle (simplified)
        val eagleP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#333300"); alpha = 200 }
        drawOval(RectF(w * 0.08f, hH * 0.12f, w * 0.14f, hH * 0.52f), eagleP)
        val lw = Path().apply { moveTo(w * 0.08f, hH * 0.3f); lineTo(w * 0.035f, hH * 0.1f); lineTo(w * 0.1f, hH * 0.4f); close() }
        val rw = Path().apply { moveTo(w * 0.14f, hH * 0.3f); lineTo(w * 0.19f, hH * 0.1f); lineTo(w * 0.12f, hH * 0.4f); close() }
        drawPath(lw, eagleP); drawPath(rw, eagleP)

        // Tricolor left strip (black-red-gold)
        drawRect(0f, 0f, w * 0.05f, h * 0.33f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1A1A1A") })
        drawRect(0f, h * 0.33f, w * 0.05f, h * 0.66f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC0000") })
        drawRect(0f, h * 0.66f, w * 0.05f, h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD700") })

        // Photo
        val pL = w * 0.07f; val pT = hH + h * 0.06f; val pW = w * 0.2f; val pH = h * 0.43f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4A4A1A"); style = Paint.Style.STROKE; strokeWidth = 2f })

        // Data
        val dx = w * 0.33f; var dy = hH + h * 0.1f
        val lc = Color.parseColor("#3A3A00"); val vc = Color.parseColor("#0D0D0D")
        fun f(l: String, v: String) {
            drawText(this, l, dx, dy, h * 0.026f, lc)
            dy += h * 0.032f; drawText(this, v, dx, dy, h * 0.044f, vc, bold = true); dy += h * 0.063f
        }
        f("Name", card.lastNameUpper)
        f("Vornamen", card.firstNameUpper)
        f("Geburtsdatum", card.dateOfBirth)
        f("Geschlecht", if (card.gender.lowercase() == "male") "M" else "W")
        f("Nationalität", "DEUTSCH")

        val idNo = card.additionalFields["id_no"] ?: "T220001293"
        drawText(this, "Seriennummer: $idNo", dx, dy, h * 0.032f, lc, bold = true)

        // Bottom black strip
        drawRoundRect(RectF(0f, h * 0.87f, w, h), 0f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1A1A1A") })
        drawText(this, "BUNDESDRUCKEREI — PERSONALAUSWEIS", w / 2f, h * 0.95f, h * 0.026f, Color.WHITE, align = Paint.Align.CENTER)
    }
}
