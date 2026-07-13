package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawText

class IndiaPanTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF8DC") })
        // Blue header
        val hH = h * 0.2f
        drawRoundRect(RectF(0f, 0f, w, hH + 4f), 28f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#003087") })
        drawText(this, "INCOME TAX DEPARTMENT", w * 0.18f, hH * 0.38f, h * 0.042f, Color.WHITE, bold = true)
        drawText(this, "GOVT. OF INDIA", w * 0.18f, hH * 0.68f, h * 0.034f, Color.parseColor("#FFD700"))

        // Ashoka emblem placeholder (orange circle)
        val ep = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF9933"); alpha = 200 }
        drawCircle(w * 0.09f, hH * 0.5f, hH * 0.38f, ep)
        val cp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#000080"); alpha = 160 }
        drawCircle(w * 0.09f, hH * 0.5f, hH * 0.24f, cp)

        // Photo
        val pL = w * 0.68f; val pT = hH + h * 0.1f; val pW = w * 0.24f; val pH = h * 0.4f
        drawPhotoInRect(this, card.photo, RectF(pL, pT, pL + pW, pT + pH))
        drawRect(RectF(pL, pT, pL + pW, pT + pH), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#003087"); style = Paint.Style.STROKE; strokeWidth = 2f })

        // Data
        var dy = hH + h * 0.12f; val lc = Color.parseColor("#003087"); val vc = Color.parseColor("#111111")
        fun f(l: String, v: String) {
            drawText(this, l, w * 0.04f, dy, h * 0.027f, lc, bold = true)
            dy += h * 0.032f; drawText(this, v, w * 0.04f, dy, h * 0.044f, vc, bold = true); dy += h * 0.065f
        }
        f("Name", "${card.firstNameUpper} ${card.lastNameUpper}")
        f("Father's Name", card.additionalFields["father"] ?: "JOHN ${card.lastNameUpper}")
        f("Date of Birth", card.dateOfBirth)

        // PAN number
        val pan = card.additionalFields["pan_no"] ?: "ABCDE1234F"
        drawRect(0f, h * 0.69f, w, h * 0.81f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E8F0FF") })
        drawText(this, "Permanent Account Number", w * 0.04f, h * 0.73f, h * 0.03f, lc, bold = true)
        drawText(this, pan, w * 0.04f, h * 0.79f, h * 0.068f, Color.parseColor("#003087"), bold = true)

        // Signature
        drawLine(w * 0.04f, h * 0.87f, w * 0.45f, h * 0.87f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#003087"); strokeWidth = 1f })
        drawText(this, "Signature", w * 0.04f, h * 0.93f, h * 0.026f, lc)

        drawRoundRect(RectF(0f, h * 0.94f, w, h), 0f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#003087") })
        drawText(this, "PERMANENT ACCOUNT NUMBER CARD", w / 2f, h * 0.97f, h * 0.028f, Color.WHITE, align = Paint.Align.CENTER)
    }
}
