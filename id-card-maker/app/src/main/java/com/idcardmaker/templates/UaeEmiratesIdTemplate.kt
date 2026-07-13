package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawQrCodePlaceholder
import com.idcardmaker.templates.DrawUtils.drawSecurityPattern
import com.idcardmaker.templates.DrawUtils.drawText

class UaeEmiratesIdTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        // UAE flag inspired: green/white/black/red
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F8F8F0") })
        drawSecurityPattern(this, w, h, Color.parseColor("#006600"), 10)

        // Red left strip (UAE flag)
        drawRect(0f, 0f, w * 0.06f, h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC0001") })
        // Green top bar
        val hH = h * 0.19f
        drawRect(w * 0.06f, 0f, w, hH * 0.38f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#009A44") })
        // White middle
        drawRect(w * 0.06f, hH * 0.38f, w, hH * 0.63f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        // Black bottom of flag strip
        drawRect(w * 0.06f, hH * 0.63f, w, hH, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1A1A1A") })

        // Falcon (UAE emblem)
        val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C8A000"); alpha = 200 }
        drawOval(RectF(w * 0.12f, h * 0.04f, w * 0.22f, h * 0.16f), fp)
        val lWing = Path().apply { moveTo(w * 0.12f, h * 0.1f); lineTo(w * 0.06f, h * 0.03f); lineTo(w * 0.14f, h * 0.13f); close() }
        val rWing = Path().apply { moveTo(w * 0.22f, h * 0.1f); lineTo(w * 0.3f, h * 0.03f); lineTo(w * 0.2f, h * 0.13f); close() }
        drawPath(lWing, fp); drawPath(rWing, fp)

        drawText(this, "الهوية الوطنية", w * 0.55f, hH * 0.3f, h * 0.038f, Color.WHITE, bold = true, align = Paint.Align.CENTER)
        drawText(this, "EMIRATES ID", w * 0.55f, hH * 0.62f, h * 0.044f, Color.WHITE, bold = true, align = Paint.Align.CENTER)
        drawText(this, "UNITED ARAB EMIRATES", w * 0.55f, hH * 0.88f, h * 0.028f, Color.parseColor("#C8A000"), align = Paint.Align.CENTER)

        // Photo
        val pL = w * 0.08f; val pT = hH + h * 0.06f; val pW = w * 0.22f; val pH = h * 0.43f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#006600"); style = Paint.Style.STROKE; strokeWidth = 2f })

        // QR
        val qrS = h * 0.18f
        val qrRect = RectF(w - qrS - w * 0.04f, hH + h * 0.05f, w - w * 0.04f, hH + h * 0.05f + qrS)
        drawRect(qrRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        drawQrCodePlaceholder(this, RectF(qrRect.left + 3f, qrRect.top + 3f, qrRect.right - 3f, qrRect.bottom - 3f), Color.parseColor("#006600"))

        // Data
        val dx = w * 0.37f; var dy = hH + h * 0.1f
        val lc = Color.parseColor("#006600"); val vc = Color.parseColor("#0D0D0D")
        fun f(l: String, v: String) {
            drawText(this, l, dx, dy, h * 0.027f, lc, bold = true)
            dy += h * 0.032f; drawText(this, v, dx, dy, h * 0.044f, vc, bold = true); dy += h * 0.063f
        }
        f("Name", "${card.firstNameUpper} ${card.lastNameUpper}")
        f("Date of Birth", card.dateOfBirth)
        f("Sex", card.gender.uppercase())
        f("Nationality", card.additionalFields["nationality"] ?: "NIGERIAN")

        val idNo = card.additionalFields["id_no"] ?: "784-0000-0000000-0"
        drawText(this, "ID Number / رقم الهوية", w * 0.08f, h * 0.77f, h * 0.028f, lc, bold = true)
        drawText(this, idNo, w * 0.08f, h * 0.84f, h * 0.05f, Color.parseColor("#CC0001"), bold = true)

        drawRoundRect(RectF(0f, h * 0.88f, w, h), 0f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1A1A1A") })
        drawText(this, "FEDERAL AUTHORITY FOR IDENTITY, CITIZENSHIP & PORTS SECURITY", w / 2f, h * 0.95f, h * 0.023f, Color.WHITE, align = Paint.Align.CENTER)
    }
}
