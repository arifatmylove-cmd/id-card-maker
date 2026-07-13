package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawText

/** France Carte Nationale d'Identité – tricolor, RF emblem */
class FranceNationalIdTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F0F4FF") })

        // Tricolor vertical left strip
        drawRect(0f, 0f, w * 0.055f, h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#002395") })
        drawRoundRect(RectF(w - w * 0.055f, 0f, w, h), 0f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#ED2939") })

        // Header
        val hH = h * 0.18f
        drawRect(w * 0.055f, 0f, w - w * 0.055f, hH, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, 0f, Color.parseColor("#002395"), Color.parseColor("#003DA5"), Shader.TileMode.CLAMP)
        })
        drawText(this, "RÉPUBLIQUE FRANÇAISE", w / 2f, hH * 0.42f, h * 0.042f, Color.WHITE, bold = true, align = Paint.Align.CENTER)
        drawText(this, "CARTE NATIONALE D'IDENTITÉ", w / 2f, hH * 0.78f, h * 0.034f, Color.parseColor("#FFD700"), bold = true, align = Paint.Align.CENTER)

        // Marianne RF watermark
        val wPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C0C8E0"); alpha = 80 }
        drawOval(RectF(w * 0.6f, h * 0.2f, w * 0.95f, h * 0.75f), wPaint)
        drawText(this, "RF", w * 0.775f, h * 0.52f, h * 0.14f, Color.parseColor("#002395"), bold = true, align = Paint.Align.CENTER)

        // Photo
        val pL = w * 0.07f; val pT = hH + h * 0.06f; val pW = w * 0.2f; val pH = h * 0.44f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#002395"); style = Paint.Style.STROKE; strokeWidth = 2f })

        // Data
        val dx = w * 0.33f; var dy = hH + h * 0.1f
        val lc = Color.parseColor("#002395"); val vc = Color.parseColor("#0D0D0D")
        fun f(l: String, v: String) {
            drawText(this, l, dx, dy, h * 0.027f, lc)
            dy += h * 0.033f; drawText(this, v, dx, dy, h * 0.046f, vc, bold = true); dy += h * 0.065f
        }
        f("Nom de famille", card.lastNameUpper)
        f("Prénoms", card.firstNameUpper)
        f("Date de naissance", card.dateOfBirth)
        f("Sexe", if (card.gender.lowercase() == "male") "M" else "F")

        val idNo = card.additionalFields["id_no"] ?: "123456789012"
        drawText(this, "N° national d'identité: $idNo", dx, dy, h * 0.033f, lc, bold = true)
        dy += h * 0.06f
        drawText(this, "Nationalité: FRANÇAISE", dx, dy, h * 0.033f, lc)

        // Signature line
        val sigY = h * 0.78f
        drawLine(w * 0.07f, sigY, w * 0.45f, sigY, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#002395"); strokeWidth = 1f })
        drawText(this, "Signature du titulaire", w * 0.07f, sigY + h * 0.04f, h * 0.025f, lc)

        // MRZ
        val mrzY = h * 0.83f
        drawRect(w * 0.055f, mrzY, w - w * 0.055f, h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E8EAF6") })
        val ln = card.lastNameUpper.take(10).padEnd(10, '<')
        val fn = card.firstNameUpper.take(10).padEnd(10, '<')
        drawText(this, "IDfra${ln}<${fn}<<<<<<<", w * 0.07f, mrzY + h * 0.07f, h * 0.034f, Color.parseColor("#111111"))
        drawText(this, "${idNo.padEnd(13, '<')}FRAXXXXXX0M<<<<<<<", w * 0.07f, mrzY + h * 0.15f, h * 0.034f, Color.parseColor("#111111"))
    }
}
