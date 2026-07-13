package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawQrCodePlaceholder
import com.idcardmaker.templates.DrawUtils.drawText

/** India Aadhaar Card – UIDAI blue & white, 12-digit number, QR code */
class IndiaAadhaarTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })

        // Blue header
        val hH = h * 0.18f
        drawRoundRect(RectF(0f, 0f, w, hH + 4f), 28f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1565C0") })
        // India emblem area (Ashoka Chakra style)
        val ep = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF9933"); alpha = 200 }
        drawCircle(this, w * 0.09f, hH * 0.5f, hH * 0.38f, ep)
        val cp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#000080"); alpha = 180 }
        drawCircle(this, w * 0.09f, hH * 0.5f, hH * 0.24f, cp)
        val wp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; strokeWidth = 1.5f; style = Paint.Style.STROKE }
        for (i in 0..23) { val a = i * 15f * (Math.PI / 180f).toFloat(); drawLine(this, w * 0.09f + hH * 0.1f * Math.cos(a.toDouble()).toFloat(), hH * 0.5f + hH * 0.1f * Math.sin(a.toDouble()).toFloat(), w * 0.09f + hH * 0.22f * Math.cos(a.toDouble()).toFloat(), hH * 0.5f + hH * 0.22f * Math.sin(a.toDouble()).toFloat(), wp) }

        drawText(this, "GOVERNMENT OF INDIA", w * 0.2f, hH * 0.4f, h * 0.044f, Color.WHITE, bold = true)
        drawText(this, "भारत सरकार", w * 0.2f, hH * 0.7f, h * 0.034f, Color.parseColor("#FF9933"))

        // Orange bottom strip of header
        drawRect(0f, hH - h * 0.04f, w, hH, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF9933") })
        drawText(this, "mAadhaar  |  आधार", w / 2f, hH - h * 0.006f, h * 0.036f, Color.WHITE, bold = true, align = Paint.Align.CENTER)

        // Photo
        val pL = w * 0.03f; val pT = hH + h * 0.06f; val pW = w * 0.22f; val pH = h * 0.42f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1565C0"); style = Paint.Style.STROKE; strokeWidth = 2f })

        // QR placeholder
        val qrS = w * 0.16f
        val qrRect = RectF(w - qrS - w * 0.03f, hH + h * 0.05f, w - w * 0.03f, hH + h * 0.05f + qrS)
        drawRect(qrRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5F5F5") })
        drawQrCodePlaceholder(this, RectF(qrRect.left + 3f, qrRect.top + 3f, qrRect.right - 3f, qrRect.bottom - 3f), Color.parseColor("#1565C0"))

        // Data
        val dx = w * 0.3f; var dy = hH + h * 0.12f
        val lc = Color.parseColor("#1565C0"); val vc = Color.parseColor("#0D0D0D")
        fun f(l: String, v: String) {
            drawText(this, l, dx, dy, h * 0.027f, lc, bold = true)
            dy += h * 0.032f; drawText(this, v, dx, dy, h * 0.044f, vc, bold = true); dy += h * 0.06f
        }
        f("NAME / नाम", "${card.firstNameUpper} ${card.lastNameUpper}")
        f("DATE OF BIRTH / जन्म तिथि", card.dateOfBirth)
        f("GENDER / लिंग", card.gender.uppercase())

        // Aadhaar number
        val aadhaar = card.additionalFields["aadhaar_no"] ?: "XXXX XXXX ${card.lastNameUpper.take(4).padEnd(4, '0')}"
        drawRect(0f, h * 0.72f, w, h * 0.84f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E3F2FD") })
        drawText(this, aadhaar, w / 2f, h * 0.8f, h * 0.076f, Color.parseColor("#1565C0"), bold = true, align = Paint.Align.CENTER)

        // Bottom orange-white-green
        drawRect(0f, h * 0.88f, w, h * 0.905f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF9933") })
        drawRect(0f, h * 0.905f, w, h * 0.93f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        drawRoundRect(RectF(0f, h * 0.93f, w, h), 0f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#138808") })
        drawText(this, "Unique Identification Authority of India (UIDAI)", w / 2f, h * 0.97f, h * 0.026f, Color.WHITE, align = Paint.Align.CENTER)
    }
    private fun drawCircle(canvas: Canvas, x: Float, y: Float, r: Float, p: Paint) = canvas.drawCircle(x, y, r, p)
    private fun drawLine(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, p: Paint) = canvas.drawLine(x1, y1, x2, y2, p)
}
