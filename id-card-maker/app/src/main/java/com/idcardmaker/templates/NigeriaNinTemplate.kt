package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawCardBackground
import com.idcardmaker.templates.DrawUtils.drawNigerianEagle
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawQrCodePlaceholder
import com.idcardmaker.templates.DrawUtils.drawSecurityPattern
import com.idcardmaker.templates.DrawUtils.drawText

/**
 * Nigeria Digital NIN Slip
 * Green security-pattern card with coat of arms, QR code, and large NIN number at bottom.
 * Faithfully reproduces the NIMC digital NIN slip design.
 */
class NigeriaNinTemplate : IdTemplate {

    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat()
        val h = height.toFloat()

        // ── Background ──────────────────────────────────────────────────────
        val bgGrad = LinearGradient(0f, 0f, w, h,
            intArrayOf(Color.parseColor("#1B6B2A"), Color.parseColor("#2E8B3C"), Color.parseColor("#1A5C24")),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = bgGrad
        }
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, bgPaint)

        // ── Security wavy line pattern ───────────────────────────────────────
        drawSecurityPattern(this, w, h, Color.parseColor("#3CA850"), 25)

        // ── Green header stripe ──────────────────────────────────────────────
        val headerH = h * 0.16f
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#145220")
        }
        drawRect(0f, 0f, w, headerH, headerPaint)

        // ── Header text ─────────────────────────────────────────────────────
        drawText(this, "FEDERAL REPUBLIC OF NIGERIA", w * 0.32f, headerH * 0.42f, h * 0.048f,
            Color.WHITE, bold = true)
        drawText(this, "DIGITAL NIN SLIP", w * 0.32f, headerH * 0.82f, h * 0.038f,
            Color.parseColor("#FFDD00"), bold = true)

        // ── Coat of Arms (left of header) ───────────────────────────────────
        drawNigerianEagle(this, w * 0.16f, headerH * 0.5f, headerH * 0.42f)

        // ── "NGA" country indicator top right ───────────────────────────────
        drawText(this, "NGA", w * 0.88f, headerH * 0.55f, h * 0.048f, Color.WHITE, bold = true)

        // ── Photo box ───────────────────────────────────────────────────────
        val photoL = w * 0.04f
        val photoT = headerH + h * 0.04f
        val photoW = w * 0.22f
        val photoH = h * 0.45f
        val photoRect = RectF(photoL, photoT, photoL + photoW, photoT + photoH)
        val photoBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFDD00")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        drawRect(photoRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0D3D18") })
        drawPhotoInRect(this, card.photo, photoRect)
        drawRect(photoRect, photoBorderPaint)

        // Fingerprint placeholder below photo
        val fpPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFDD00"); alpha = 80
            style = Paint.Style.STROKE; strokeWidth = 1f
        }
        for (i in 0..4) {
            drawOval(RectF(photoL + photoW * 0.15f - i * 2, photoT + photoH + h * 0.04f - i * 3,
                photoL + photoW * 0.85f + i * 2, photoT + photoH + h * 0.1f + i * 3), fpPaint)
        }

        // ── Data fields ──────────────────────────────────────────────────────
        val dataX = w * 0.3f
        var dataY = headerH + h * 0.07f
        val labelSz = h * 0.032f
        val valueSz = h * 0.042f
        val labelColor = Color.parseColor("#AAFFAA")
        val valueColor = Color.WHITE

        fun field(label: String, value: String) {
            drawText(this, label, dataX, dataY, labelSz, labelColor)
            dataY += labelSz + 4f
            drawText(this, value, dataX, dataY, valueSz, valueColor, bold = true)
            dataY += valueSz + h * 0.035f
        }

        field("SURNAME/NOM", card.lastNameUpper)
        field("GIVEN NAMES/PRÉNOMS", card.firstNameUpper)
        field("DATE OF BIRTH   SEX/SEXE", "${card.dateOfBirth}    ${card.gender.uppercase()}")

        // Issue date
        drawText(this, "ISSUE DATE", dataX, dataY, labelSz, labelColor)
        dataY += labelSz + 4f
        drawText(this, "20 JUL 2021", dataX, dataY, valueSz, valueColor, bold = true)

        // ── QR Code placeholder (top right) ─────────────────────────────────
        val qrSize = w * 0.18f
        val qrRect = RectF(w - qrSize - w * 0.04f, headerH + h * 0.04f, w - w * 0.04f, headerH + h * 0.04f + qrSize)
        drawRect(qrRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        val qrInner = RectF(qrRect.left + 4f, qrRect.top + 4f, qrRect.right - 4f, qrRect.bottom - 4f)
        drawQrCodePlaceholder(this, qrInner, Color.BLACK)

        // ── Bottom NIN bar ───────────────────────────────────────────────────
        val ninBarY = h * 0.72f
        val ninBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0D3D18") }
        drawRect(0f, ninBarY, w, h * 0.88f, ninBarPaint)

        val nin = card.additionalFields["nin"] ?: "1234 567 8910"
        val ninPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = h * 0.09f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.1f
        }
        drawText(this, "National Identification Number (NIN)", w / 2f, ninBarY + h * 0.07f,
            h * 0.033f, Color.parseColor("#AAFFAA"), align = Paint.Align.CENTER)
        drawText(this, nin, w / 2f, ninBarY + h * 0.16f, h * 0.09f, Color.WHITE,
            bold = false, align = Paint.Align.CENTER)

        // ── Bottom NIMC green bar ─────────────────────────────────────────────
        val bottomPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#145220") }
        drawRect(0f, h * 0.88f, w, h, bottomPaint)
        drawText(this, "NATIONAL IDENTITY MANAGEMENT COMMISSION (NIMC)", w / 2f, h * 0.95f,
            h * 0.028f, Color.parseColor("#AAFFAA"), align = Paint.Align.CENTER)
    }
}
