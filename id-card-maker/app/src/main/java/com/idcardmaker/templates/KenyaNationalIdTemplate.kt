package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawSecurityPattern
import com.idcardmaker.templates.DrawUtils.drawText

/** Kenya National Identity Card – navy blue & red, Harambee shield */
class KenyaNationalIdTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        // White base
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        drawSecurityPattern(this, w, h, Color.parseColor("#006600"), 10)

        // Navy header
        val hH = h * 0.21f
        drawRoundRect(RectF(0f, 0f, w, hH + 4f), 28f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#002244") })
        drawKenyaCoatOfArms(this, w * 0.09f, hH * 0.5f, hH * 0.42f)
        drawText(this, "REPUBLIC OF KENYA", w * 0.2f, hH * 0.38f, h * 0.044f, Color.WHITE, bold = true)
        drawText(this, "NATIONAL IDENTITY CARD", w * 0.2f, hH * 0.68f, h * 0.036f, Color.parseColor("#FF0000"), bold = true)

        // Red stripe
        drawRect(0f, hH - h * 0.04f, w, hH, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC0000") })

        // Green stripe
        drawRect(0f, hH, w, hH + h * 0.035f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#006600") })

        // Photo
        val pL = w * 0.03f; val pT = hH + h * 0.075f; val pW = w * 0.22f; val pH = h * 0.45f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#002244"); style = Paint.Style.STROKE; strokeWidth = 2f })

        // Data
        val dx = w * 0.3f; var dy = hH + h * 0.12f
        val lc = Color.parseColor("#002244"); val vc = Color.parseColor("#111111")
        fun f(l: String, v: String) {
            drawText(this, l, dx, dy, h * 0.028f, lc, bold = true)
            dy += h * 0.033f; drawText(this, v, dx, dy, h * 0.044f, vc, bold = true); dy += h * 0.065f
        }
        f("FULL NAME", "${card.firstNameUpper} ${card.lastNameUpper}")
        f("DATE OF BIRTH", card.dateOfBirth)
        f("SEX", card.gender.uppercase())
        f("DISTRICT OF BIRTH", card.additionalFields["district"] ?: "NAIROBI")

        val idNo = card.additionalFields["id_no"] ?: "12345678"
        drawText(this, "SERIAL NO.", w * 0.03f, h * 0.76f, h * 0.028f, lc, bold = true)
        drawText(this, idNo, w * 0.03f, h * 0.82f, h * 0.054f, Color.parseColor("#002244"), bold = true)

        // Issue date
        drawText(this, "DATE OF ISSUE: ${card.additionalFields["issue_date"] ?: "01.01.2020"}", dx, h * 0.78f, h * 0.032f, lc)

        // Bottom green-red-black-white bar
        drawRect(0f, h * 0.87f, w, h * 0.895f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#006600") })
        drawRect(0f, h * 0.895f, w, h * 0.92f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC0000") })
        drawRect(0f, h * 0.92f, w, h * 0.945f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#111111") })
        drawRoundRect(RectF(0f, h * 0.945f, w, h), 0f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        drawText(this, "JAMHURI YA KENYA — REPUBLIC OF KENYA", w / 2f, h * 0.975f, h * 0.028f, Color.parseColor("#002244"), align = Paint.Align.CENTER)
    }

    private fun drawKenyaCoatOfArms(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC0000"); alpha = 200 }
        // Simplified Maasai shield
        val path = Path().apply {
            moveTo(cx, cy - size * 0.55f); lineTo(cx + size * 0.32f, cy - size * 0.15f)
            lineTo(cx + size * 0.32f, cy + size * 0.2f); lineTo(cx, cy + size * 0.55f)
            lineTo(cx - size * 0.32f, cy + size * 0.2f); lineTo(cx - size * 0.32f, cy - size * 0.15f); close()
        }
        canvas.drawPath(path, p)
        // Stripes on shield
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = 180; strokeWidth = size * 0.06f; style = Paint.Style.STROKE }
        canvas.drawLine(cx - size * 0.2f, cy - size * 0.3f, cx - size * 0.2f, cy + size * 0.3f, sp)
        canvas.drawLine(cx + size * 0.2f, cy - size * 0.3f, cx + size * 0.2f, cy + size * 0.3f, sp)
        // Spears
        val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#333333"); strokeWidth = size * 0.04f; style = Paint.Style.STROKE }
        canvas.drawLine(cx - size * 0.4f, cy - size * 0.6f, cx - size * 0.4f, cy + size * 0.6f, lp)
        canvas.drawLine(cx + size * 0.4f, cy - size * 0.6f, cx + size * 0.4f, cy + size * 0.6f, lp)
        // Rooster on top
        val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC0000") }
        canvas.drawOval(RectF(cx - size * 0.1f, cy - size * 0.75f, cx + size * 0.1f, cy - size * 0.55f), rp)
    }
}
