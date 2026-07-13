package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawQrCodePlaceholder
import com.idcardmaker.templates.DrawUtils.drawSecurityPattern
import com.idcardmaker.templates.DrawUtils.drawText

/** Ghana National ID Card (Ghana Card) – NIA, blue & gold design */
class GhanaCardTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        // Background: cream/white
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FAFAFA") })
        drawSecurityPattern(this, w, h, Color.parseColor("#1565C0"), 12)

        // Blue header
        val hH = h * 0.2f
        drawRoundRect(RectF(0f, 0f, w, hH + 4f), 28f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0D47A1") })

        // Ghana coat of arms (eagle + black star)
        drawGhanaEagle(this, w * 0.09f, hH * 0.5f, hH * 0.42f)

        drawText(this, "REPUBLIC OF GHANA", w * 0.2f, hH * 0.38f, h * 0.044f, Color.WHITE, bold = true)
        drawText(this, "NATIONAL IDENTIFICATION AUTHORITY", w * 0.2f, hH * 0.65f, h * 0.029f, Color.parseColor("#BBDEFB"))
        drawText(this, "GHANA CARD", w / 2f, hH * 0.9f, h * 0.04f, Color.parseColor("#FFD700"), bold = true, align = Paint.Align.CENTER)

        // Black star strip
        drawRect(0f, hH - h * 0.045f, w, hH + h * 0.005f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#000000") })
        for (i in 0..5) {
            drawText(this, "★", w * 0.05f + i * w * 0.18f, hH - h * 0.005f, h * 0.04f, Color.parseColor("#FFD700"), align = Paint.Align.LEFT)
        }

        // Photo
        val pL = w * 0.03f; val pT = hH + h * 0.05f; val pW = w * 0.22f; val pH = h * 0.43f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0D47A1"); style = Paint.Style.STROKE; strokeWidth = 2.5f })

        // QR code top right
        val qrS = w * 0.17f
        val qrRect = RectF(w - qrS - w * 0.04f, hH + h * 0.04f, w - w * 0.04f, hH + h * 0.04f + qrS)
        drawRect(qrRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        drawQrCodePlaceholder(this, RectF(qrRect.left + 3f, qrRect.top + 3f, qrRect.right - 3f, qrRect.bottom - 3f), Color.parseColor("#0D47A1"))

        // Data
        val dx = w * 0.3f; var dy = hH + h * 0.1f
        val lc = Color.parseColor("#0D47A1"); val vc = Color.parseColor("#111111")
        fun f(l: String, v: String) {
            drawText(this, l, dx, dy, h * 0.028f, lc, bold = true)
            dy += h * 0.033f
            drawText(this, v, dx, dy, h * 0.044f, vc, bold = true)
            dy += h * 0.065f
        }
        f("SURNAME", card.lastNameUpper)
        f("GIVEN NAMES", card.firstNameUpper)
        f("DATE OF BIRTH", card.dateOfBirth)
        f("SEX", card.gender.uppercase())

        val ghId = card.additionalFields["gh_id"] ?: "GHA-000000000-0"
        drawText(this, "ID NO:", w * 0.03f, h * 0.76f, h * 0.03f, lc, bold = true)
        drawText(this, ghId, w * 0.16f, h * 0.76f, h * 0.044f, vc, bold = true)
        drawText(this, "NATIONALITY: GHANAIAN", w * 0.03f, h * 0.84f, h * 0.032f, lc)

        // Gold bottom bar
        drawRoundRect(RectF(0f, h * 0.88f, w, h), 0f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0D47A1") })
        drawText(this, "NATIONAL IDENTIFICATION AUTHORITY — GHANA", w / 2f, h * 0.95f, h * 0.028f, Color.WHITE, align = Paint.Align.CENTER)
    }

    private fun drawGhanaEagle(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD700"); alpha = 220 }
        // Eagle body (simplified)
        canvas.drawOval(RectF(cx - size * 0.25f, cy - size * 0.3f, cx + size * 0.25f, cy + size * 0.35f), p)
        // Wings
        val leftWing = Path().apply { moveTo(cx - size * 0.25f, cy - size * 0.1f); lineTo(cx - size * 0.5f, cy - size * 0.4f); lineTo(cx - size * 0.1f, cy + size * 0.05f); close() }
        val rightWing = Path().apply { moveTo(cx + size * 0.25f, cy - size * 0.1f); lineTo(cx + size * 0.5f, cy - size * 0.4f); lineTo(cx + size * 0.1f, cy + size * 0.05f); close() }
        canvas.drawPath(leftWing, p); canvas.drawPath(rightWing, p)
        // Black star on shield
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawCircle(cx, cy + size * 0.05f, size * 0.12f, sp)
        drawText(canvas, "★", cx, cy + size * 0.09f, size * 0.18f, Color.parseColor("#FFD700"), align = Paint.Align.CENTER)
    }

    private fun drawText(canvas: Canvas, text: String, x: Float, y: Float, sz: Float, color: Int, bold: Boolean = false, align: Paint.Align = Paint.Align.LEFT) {
        DrawUtils.drawText(canvas, text, x, y, sz, color, bold, align)
    }
}
