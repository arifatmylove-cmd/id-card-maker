package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawSecurityPattern
import com.idcardmaker.templates.DrawUtils.drawText

/** South Africa Smart ID Card – Home Affairs, green & gold with protea watermark */
class SouthAfricaSmartIdTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F8E9") })
        drawSecurityPattern(this, w, h, Color.parseColor("#2E7D32"), 12)

        // Protea watermark
        val wPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C8E6C9"); alpha = 100 }
        for (i in 0..7) {
            val angle = i * 45f
            save(); rotate(angle, w * 0.65f, h * 0.5f)
            drawOval(RectF(w * 0.55f, h * 0.25f, w * 0.75f, h * 0.5f), wPaint); restore()
        }

        // Green header
        val hH = h * 0.2f
        drawRoundRect(RectF(0f, 0f, w, hH + 4f), 28f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, hH, Color.parseColor("#1B5E20"), Color.parseColor("#388E3C"), Shader.TileMode.CLAMP)
        })
        drawSACoatOfArms(this, w * 0.09f, hH * 0.5f, hH * 0.42f)
        drawText(this, "REPUBLIC OF SOUTH AFRICA", w * 0.19f, hH * 0.4f, h * 0.042f, Color.WHITE, bold = true)
        drawText(this, "DEPARTMENT OF HOME AFFAIRS", w * 0.19f, hH * 0.7f, h * 0.03f, Color.parseColor("#C8E6C9"))

        // Gold strip
        drawRect(0f, hH - h * 0.042f, w, hH, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#B8860B") })
        drawText(this, "SOUTH AFRICAN IDENTITY DOCUMENT", w / 2f, hH - h * 0.006f, h * 0.034f, Color.WHITE, bold = true, align = Paint.Align.CENTER)

        // Photo
        val pL = w * 0.03f; val pT = hH + h * 0.05f; val pW = w * 0.22f; val pH = h * 0.44f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1B5E20"); style = Paint.Style.STROKE; strokeWidth = 2.5f })

        // Fingerprint area
        val fpPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#388E3C"); alpha = 120; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        for (i in 0..5) { drawOval(RectF(pL + pW * 0.1f - i * 2f, pT + pH + h * 0.03f - i * 2.5f, pL + pW * 0.9f + i * 2f, pT + pH + h * 0.09f + i * 2.5f), fpPaint) }
        drawLine(pL + pW / 2f, pT + pH + h * 0.03f, pL + pW / 2f, pT + pH + h * 0.09f, fpPaint)

        // Data
        val dx = w * 0.3f; var dy = hH + h * 0.1f
        val lc = Color.parseColor("#1B5E20"); val vc = Color.parseColor("#0D0D0D")
        fun f(l: String, v: String) {
            drawText(this, l, dx, dy, h * 0.027f, lc, bold = true)
            dy += h * 0.032f; drawText(this, v, dx, dy, h * 0.044f, vc, bold = true); dy += h * 0.065f
        }
        f("SURNAMES", card.lastNameUpper)
        f("FORENAMES", card.firstNameUpper)
        f("DATE OF BIRTH", card.dateOfBirth)
        f("SEX", card.gender.uppercase())
        f("CITIZENSHIP STATUS", card.additionalFields["citizenship"] ?: "CITIZEN")

        val idNo = card.additionalFields["id_no"] ?: "8001015009087"
        drawText(this, "IDENTITY NUMBER", w * 0.03f, h * 0.77f, h * 0.028f, lc, bold = true)
        drawText(this, idNo, w * 0.03f, h * 0.84f, h * 0.058f, Color.parseColor("#1B5E20"), bold = true)

        // Chip
        drawRoundRect(RectF(w * 0.75f, h * 0.73f, w * 0.92f, h * 0.84f), 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#B8860B"); alpha = 200 })
        drawText(this, "SMART ID", w * 0.835f, h * 0.8f, h * 0.03f, Color.WHITE, bold = true, align = Paint.Align.CENTER)

        // Bottom
        drawRoundRect(RectF(0f, h * 0.88f, w, h), 0f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1B5E20") })
        drawText(this, "iNKUNDLA YE-ZASEKHAYA — HOME AFFAIRS — BINNELANDSE SAKE", w / 2f, h * 0.95f, h * 0.025f, Color.WHITE, align = Paint.Align.CENTER)
    }

    private fun drawSACoatOfArms(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#8B6914"); alpha = 220 }
        // Simplified San people figure (oval head + body)
        canvas.drawOval(RectF(cx - size * 0.12f, cy - size * 0.55f, cx + size * 0.12f, cy - size * 0.33f), p)
        canvas.drawOval(RectF(cx - size * 0.2f, cy - size * 0.32f, cx + size * 0.2f, cy + size * 0.15f), p)
        // Protea at top
        val pp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD700"); alpha = 200 }
        canvas.drawCircle(cx, cy + size * 0.32f, size * 0.2f, pp)
        // Shield
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#006400"); alpha = 160; style = Paint.Style.STROKE; strokeWidth = 2.5f }
        val path = Path().apply {
            moveTo(cx, cy + size * 0.6f); lineTo(cx + size * 0.38f, cy + size * 0.25f)
            lineTo(cx + size * 0.38f, cy - size * 0.05f); lineTo(cx, cy + size * 0.25f)
            lineTo(cx - size * 0.38f, cy - size * 0.05f); lineTo(cx - size * 0.38f, cy + size * 0.25f); close()
        }
        canvas.drawPath(path, sp)
    }
}
