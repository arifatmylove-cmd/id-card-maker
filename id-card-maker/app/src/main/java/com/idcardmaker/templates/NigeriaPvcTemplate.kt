package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawNigerianEagle
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawSecurityPattern
import com.idcardmaker.templates.DrawUtils.drawText

/**
 * Nigeria Permanent Voter's Card (PVC)
 * Issued by INEC – green/white with Nigerian coat of arms, photo, fingerprint, VIN, and card number.
 */
class NigeriaPvcTemplate : IdTemplate {

    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat()
        val h = height.toFloat()

        // ── White background ─────────────────────────────────────────────────
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, bgPaint)

        // ── Light green security pattern overlay ────────────────────────────
        drawSecurityPattern(this, w, h, Color.parseColor("#006400"), 15)

        // ── Map of Nigeria watermark center-right ────────────────────────────
        val mapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C8E6C9"); alpha = 120
        }
        drawOval(RectF(w * 0.5f, h * 0.1f, w * 0.98f, h * 0.85f), mapPaint)

        // ── Green top header ─────────────────────────────────────────────────
        val headerH = h * 0.24f
        val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, headerH,
                Color.parseColor("#2E7D32"), Color.parseColor("#388E3C"),
                Shader.TileMode.CLAMP)
        }
        drawRoundRect(RectF(0f, 0f, w, headerH + 4f), 28f, 0f, gradPaint)

        // Coat of arms
        drawNigerianEagle(this, w * 0.08f, headerH * 0.5f, headerH * 0.4f)

        // Header text
        drawText(this, "FEDERAL REPUBLIC OF NIGERIA", w * 0.18f, headerH * 0.38f,
            h * 0.046f, Color.WHITE, bold = true)
        drawText(this, "INDEPENDENT NATIONAL ELECTORAL COMMISSION", w * 0.18f, headerH * 0.62f,
            h * 0.03f, Color.parseColor("#E8F5E9"))

        // ── Green "PERMANENT VOTER'S CARD" strip ─────────────────────────────
        val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1B5E20") }
        drawRect(0f, headerH - h * 0.065f, w, headerH + h * 0.005f, stripPaint)
        drawText(this, "PERMANENT VOTER'S CARD", w / 2f, headerH - h * 0.012f,
            h * 0.044f, Color.WHITE, bold = true, align = Paint.Align.CENTER)

        // ── Photo ─────────────────────────────────────────────────────────────
        val photoL = w * 0.03f
        val photoT = headerH + h * 0.05f
        val photoW = w * 0.22f
        val photoH = h * 0.43f
        val photoRect = RectF(photoL, photoT, photoL + photoW, photoT + photoH)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2E7D32"); style = Paint.Style.STROKE; strokeWidth = 3f
        }
        drawPhotoInRect(this, card.photo, photoRect)
        drawRect(photoRect, borderPaint)

        // ── Data fields ───────────────────────────────────────────────────────
        val dataX = w * 0.3f
        var y = headerH + h * 0.1f
        val labelSz = h * 0.032f
        val valueSz = h * 0.044f
        val labelColor = Color.parseColor("#2E7D32")
        val valueColor = Color.parseColor("#1A1A1A")

        fun row(label: String, value: String) {
            drawText(this, "$label:", dataX, y, labelSz, labelColor, bold = true)
            drawText(this, value, dataX + w * 0.22f, y, valueSz, valueColor, bold = true)
            y += valueSz + h * 0.04f
        }

        row("SURNAME", card.lastNameUpper)
        row("FIRST NAME", card.firstNameUpper)
        row("DATE OF BIRTH", card.dateOfBirth)
        row("SEX", card.gender.uppercase())
        row("LGA/STATE", card.additionalFields["lga"] ?: "IKEJA / LAGOS")

        // ── Fingerprint placeholder ───────────────────────────────────────────
        val fpPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#424242"); alpha = 180
            style = Paint.Style.STROKE; strokeWidth = 1.5f
        }
        val fpCX = w * 0.88f
        val fpCY = headerH + h * 0.31f
        val fpR = h * 0.08f
        for (i in 0..5) {
            val rx = fpR - i * fpR * 0.13f
            val ry = fpR * 1.3f - i * fpR * 0.16f
            drawOval(RectF(fpCX - rx, fpCY - ry, fpCX + rx, fpCY + ry), fpPaint)
        }
        drawLine(fpCX, fpCY - fpR * 1.3f, fpCX, fpCY + fpR * 1.3f, fpPaint)

        // ── Divider line ──────────────────────────────────────────────────────
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2E7D32"); strokeWidth = 1.5f
        }
        val divY = h * 0.74f
        drawLine(w * 0.03f, divY, w * 0.97f, divY, divPaint)

        // ── VIN ───────────────────────────────────────────────────────────────
        val vin = card.additionalFields["vin"] ?: "90F3 15E4 8279 2467 7136"
        drawText(this, "VIN: $vin", w * 0.03f, divY + h * 0.07f, h * 0.032f,
            Color.parseColor("#1A1A1A"), bold = false,
            align = Paint.Align.LEFT)

        // Signature line
        val sigY = divY + h * 0.05f
        drawLine(w * 0.55f, sigY, w * 0.92f, sigY, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2E7D32"); strokeWidth = 1f
        })
        drawText(this, "Holder's Signature", w * 0.72f, sigY + h * 0.055f,
            h * 0.026f, Color.parseColor("#2E7D32"), align = Paint.Align.CENTER)

        // ── Card Number bar ───────────────────────────────────────────────────
        val cardNoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1B5E20") }
        drawRoundRect(RectF(0f, h * 0.87f, w, h), 0f, 28f, cardNoPaint)
        val cardNo = card.additionalFields["card_no"] ?: "1036 / 7683 / 0021 / 8475"
        drawText(this, "CARD NO: $cardNo", w / 2f, h * 0.95f,
            h * 0.038f, Color.WHITE, bold = true, align = Paint.Align.CENTER)
    }
}
