package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawText

/**
 * UK Biometric Residence Permit
 * Pink/salmon background with UK logo, coat of arms, and SAMPLE watermark zone.
 */
class UkResidencePermitTemplate : IdTemplate {

    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat()
        val h = height.toFloat()

        // Pink/salmon gradient background
        val bgGrad = LinearGradient(0f, 0f, w, h,
            intArrayOf(Color.parseColor("#EFC0C4"), Color.parseColor("#F5D0D4"), Color.parseColor("#EAB8C2")),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = bgGrad })

        // Security guilloche pattern
        val gPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D48090"); alpha = 30; style = Paint.Style.STROKE; strokeWidth = 0.8f }
        for (i in 0..25) { drawArc(RectF(w * 0.3f - i * 8f, h * 0.1f - i * 4f, w * 0.3f + i * 8f, h * 0.1f + i * 4f), 0f, 360f, false, gPaint) }

        // UK logo area top-left
        drawText(this, "UK", w * 0.04f, h * 0.13f, h * 0.08f, Color.parseColor("#003087"), bold = true)

        // Chip icon (simplified)
        val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#003087"); alpha = 200 }
        drawRoundRect(RectF(w * 0.17f, h * 0.04f, w * 0.28f, h * 0.12f), 4f, 4f, chipPaint)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C0B060"); strokeWidth = 2f }
        for (i in 1..3) { drawLine(w * 0.18f, h * 0.04f + i * h * 0.024f, w * 0.27f, h * 0.04f + i * h * 0.024f, linePaint) }

        // "RESIDENCE PERMIT" header text
        drawText(this, "RESIDENCE PERMIT", w * 0.32f, h * 0.1f, h * 0.058f, Color.parseColor("#003087"), bold = true)

        // Permit number top right
        val permitNo = card.additionalFields["permit_no"] ?: "ZW9005196"
        drawText(this, permitNo, w * 0.97f, h * 0.08f, h * 0.038f, Color.parseColor("#003087"), bold = true, align = Paint.Align.RIGHT)

        // Stars row (left side)
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD700") }
        for (i in 0..4) {
            val filled = i < 3
            starPaint.alpha = if (filled) 255 else 120
            drawCircle(w * 0.05f + i * w * 0.035f, h * 0.22f, h * 0.012f, starPaint)
        }

        // Photo
        val pL = w * 0.03f; val pT = h * 0.25f; val pW = w * 0.24f; val pH = h * 0.52f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#003087"); style = Paint.Style.STROKE; strokeWidth = 2f })

        // Data fields
        val dx = w * 0.32f; var dy = h * 0.2f
        val lc = Color.parseColor("#003087"); val vc = Color.parseColor("#111111")
        val lSz = h * 0.03f; val vSz = h * 0.048f; val gap = h * 0.1f

        fun field(label: String, value: String) {
            drawText(this, label, dx, dy, lSz, lc, bold = true)
            dy += lSz + 4f
            drawText(this, value, dx, dy, vSz, vc, bold = true)
            dy += gap
        }

        field("NAME", "${card.lastNameUpper}\n${card.firstNameUpper}")
        field("VALID UNTIL", card.additionalFields["valid_until"] ?: "18-03-2027")
        field("PLACE AND DATE OF ISSUE", "UK ${card.additionalFields["issue_date"] ?: "20-03-2024"}")
        field("TYPE OF PERMIT", card.additionalFields["permit_type"] ?: "SKILLED WORKER\nLEAVE TO REMAIN")

        // Remarks
        drawText(this, "REMARKS", dx, dy, lSz, lc, bold = true)
        dy += lSz + 4f
        drawText(this, card.additionalFields["remarks"] ?: "NO WORK TIME RESTRICTION", dx, dy, vSz * 0.85f, vc)
        dy += h * 0.08f
        val refNo = card.additionalFields["ref_no"] ?: "E4G01234ABCDEX"
        drawText(this, refNo, dx, dy, vSz * 0.85f, vc, bold = true)

        // UK Coat of Arms right side
        drawUKCoatOfArmsStamp(this, w * 0.84f, h * 0.62f, h * 0.28f)

        // SAMPLE watermark (right strip) - like the template shows
        val samplePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CC1020"); alpha = 160; textSize = h * 0.06f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        save()
        rotate(-90f, w * 0.96f, h * 0.5f)
        drawText(this, "S A M P L E", w * 0.96f, h * 0.5f, h * 0.055f, Color.parseColor("#CC1020"), bold = true, align = Paint.Align.CENTER)
        restore()

        // Bottom "UK BIOMETRIC RESIDENCE PERMIT" text
        drawText(this, "UK BIOMETRIC RESIDENCE PERMIT", w / 2f, h * 0.97f, h * 0.028f,
            Color.parseColor("#003087"), bold = true, align = Paint.Align.CENTER)
    }

    private fun drawUKCoatOfArmsStamp(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC1020"); alpha = 90 }
        // Outer circle
        p.style = Paint.Style.STROKE; p.strokeWidth = 2f
        canvas.drawCircle(cx, cy, size * 0.5f, p)
        // Shield outline
        p.style = Paint.Style.FILL; p.alpha = 60
        val path = Path().apply {
            moveTo(cx, cy - size * 0.38f)
            lineTo(cx + size * 0.28f, cy - size * 0.12f)
            lineTo(cx + size * 0.28f, cy + size * 0.16f)
            lineTo(cx, cy + size * 0.42f)
            lineTo(cx - size * 0.28f, cy + size * 0.16f)
            lineTo(cx - size * 0.28f, cy - size * 0.12f)
            close()
        }
        canvas.drawPath(path, p)
        // Crown
        p.alpha = 80; p.style = Paint.Style.FILL
        canvas.drawOval(RectF(cx - size * 0.12f, cy - size * 0.5f, cx + size * 0.12f, cy - size * 0.34f), p)
        // Supporters
        canvas.drawOval(RectF(cx - size * 0.45f, cy - size * 0.1f, cx - size * 0.28f, cy + size * 0.2f), p)
        canvas.drawOval(RectF(cx + size * 0.28f, cy - size * 0.1f, cx + size * 0.45f, cy + size * 0.2f), p)
    }
}
