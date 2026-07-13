package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawSecurityPattern
import com.idcardmaker.templates.DrawUtils.drawText

/** Canada Driver's Licence – Ontario style, blue & white with trillium */
class CanadaDriversLicenceTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5F8FF") })
        drawSecurityPattern(this, w, h, Color.parseColor("#003087"), 12)

        // Blue header
        val hH = h * 0.2f
        drawRoundRect(RectF(0f, 0f, w, hH + 4f), 28f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#002F6C") })
        drawText(this, "ONTARIO", w * 0.18f, hH * 0.45f, h * 0.07f, Color.WHITE, bold = true)
        drawText(this, "DRIVER'S LICENCE", w * 0.18f, hH * 0.8f, h * 0.038f, Color.parseColor("#A0C4FF"))
        // Trillium placeholder
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = 180 }
        for (i in 0..2) {
            save(); rotate(i * 120f, w * 0.09f, hH * 0.5f)
            drawOval(RectF(w * 0.055f, hH * 0.1f, w * 0.125f, hH * 0.5f), tp); restore()
        }

        // Photo
        val pL = w * 0.03f; val pT = hH + h * 0.05f; val pW = w * 0.22f; val pH = h * 0.45f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#002F6C"); style = Paint.Style.STROKE; strokeWidth = 2f })

        // Data
        val dx = w * 0.3f; var dy = hH + h * 0.1f
        val lc = Color.parseColor("#002F6C"); val vc = Color.parseColor("#111111")
        fun f(l: String, v: String) {
            drawText(this, l, dx, dy, h * 0.028f, lc, bold = true)
            dy += h * 0.033f; drawText(this, v, dx, dy, h * 0.044f, vc, bold = true); dy += h * 0.065f
        }
        f("LAST NAME", card.lastNameUpper)
        f("FIRST NAME", card.firstNameUpper)
        f("DATE OF BIRTH", card.dateOfBirth)
        f("SEX", card.gender.uppercase())
        f("ADDRESS", card.additionalFields["address"] ?: "123 KING ST W, TORONTO ON")

        val licNo = card.additionalFields["licence_no"] ?: "A1234-56789-01234"
        val cls = card.additionalFields["class"] ?: "G"
        drawText(this, "LICENCE NO: $licNo", w * 0.03f, h * 0.77f, h * 0.034f, lc, bold = true)
        drawText(this, "CLASS $cls", w * 0.03f, h * 0.83f, h * 0.04f, Color.parseColor("#002F6C"), bold = true)
        drawText(this, "EXP: ${card.additionalFields["expiry_date"] ?: "2028-08-05"}", w * 0.35f, h * 0.83f, h * 0.038f, vc)

        // Bottom
        drawRoundRect(RectF(0f, h * 0.88f, w, h), 0f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#002F6C") })
        drawText(this, "MINISTRY OF TRANSPORTATION — ONTARIO, CANADA", w / 2f, h * 0.95f, h * 0.026f, Color.WHITE, align = Paint.Align.CENTER)
    }
}
