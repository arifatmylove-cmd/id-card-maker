package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawText

/**
 * UK Driving Licence – DVLA
 * Light blue/pink with security wavy pattern, Union Jack chip, numbered fields.
 * Faithfully based on the current DVLA format.
 */
class UkDrivingLicenceTemplate : IdTemplate {

    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat()
        val h = height.toFloat()

        // ── Gradient background (light blue → light pink) ────────────────────
        val bgGrad = LinearGradient(0f, 0f, w, h,
            intArrayOf(Color.parseColor("#B8D4E8"), Color.parseColor("#D4C4D8"), Color.parseColor("#E8B8C4")),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = bgGrad })

        // ── Security wavy pattern (repeated "DRIVING LICENCE" text) ──────────
        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8899BB"); alpha = 25
            textSize = h * 0.025f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        var sy = h * 0.08f
        while (sy < h) {
            var sx = -w * 0.1f
            while (sx < w * 1.1f) {
                drawText(this, "DRIVING LICENCE", sx, sy, h * 0.024f, Color.parseColor("#6688AA"), align = Paint.Align.LEFT)
                sx += w * 0.28f
            }
            sy += h * 0.085f
        }

        // ── Concentric circle watermark (coat of arms area) ──────────────────
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C0A0B0"); alpha = 60
            style = Paint.Style.STROKE; strokeWidth = 2f
        }
        for (r in 1..8) { drawCircle(w * 0.78f, h * 0.55f, r * h * 0.07f, circlePaint) }

        // ── UK / DRIVING LICENCE header ───────────────────────────────────────
        drawText(this, "UK", w * 0.03f, h * 0.14f, h * 0.1f, Color.parseColor("#003087"), bold = true)
        drawText(this, "DRIVING LICENCE", w * 0.19f, h * 0.14f, h * 0.072f, Color.parseColor("#003087"), bold = true)

        // ── Union Jack chip (top right) ───────────────────────────────────────
        drawUKFlag(this, RectF(w * 0.88f, h * 0.04f, w * 0.97f, h * 0.13f))

        // ── Photo box (left) ─────────────────────────────────────────────────
        val pL = w * 0.02f; val pT = h * 0.18f; val pW = w * 0.22f; val pH = h * 0.46f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#336699"); style = Paint.Style.STROKE; strokeWidth = 2f
        })

        // Expiry on photo
        val exp = card.additionalFields["expiry_date"] ?: "16.02.2034"
        drawText(this, exp, pL + 4f, pT + pH - 8f, h * 0.03f, Color.parseColor("#002060"), bold = true)

        // ── Hologram circle below photo ───────────────────────────────────────
        val holoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A0B8C8"); alpha = 140; style = Paint.Style.FILL
        }
        drawCircle(pL + pW / 2f, pT + pH + h * 0.1f, h * 0.07f, holoPaint)
        drawText(this, card.additionalFields["licence_no"]?.take(5) ?: "FEB34",
            pL + pW / 2f, pT + pH + h * 0.115f, h * 0.038f,
            Color.parseColor("#002060"), bold = true, align = Paint.Align.CENTER)

        // ── Data fields (numbered per DVLA format) ────────────────────────────
        val dx = w * 0.3f; var dy = h * 0.22f
        val numColor = Color.parseColor("#003087"); val valColor = Color.parseColor("#1A1A1A")
        val numSz = h * 0.034f; val valSz = h * 0.046f; val gap = h * 0.075f

        fun field(num: String, value: String) {
            drawText(this, num, dx, dy, numSz, numColor, bold = true)
            drawText(this, value, dx + w * 0.08f, dy, valSz, valColor, bold = true)
            dy += gap
        }

        field("1.", card.firstNameUpper)
        field("2.", card.lastNameUpper)
        field("3.", "${card.dateOfBirth}  ${card.additionalFields["birthplace"] ?: "BELFAST"}")
        field("4a.", card.additionalFields["issue_date"] ?: "16.02.2024")
        drawText(this, "4c.", dx, dy - gap + numSz * 0.4f + gap * 0.5f, numSz, numColor, bold = true)
        drawText(this, "DVLA", dx + w * 0.08f, dy - gap + numSz * 0.4f + gap * 0.5f, valSz * 0.8f, valColor)
        field("4b.", card.additionalFields["expiry_date"] ?: "16.02.2034")
        drawText(this, "5.", dx, dy, numSz, numColor, bold = true)
        drawText(this, card.lastNameUpper + card.firstNameUpper.take(3) + "XXOF", dx + w * 0.08f, dy, valSz * 0.78f, valColor)
        dy += gap
        drawText(this, "7.", dx, dy, numSz, numColor, bold = true)
        // Signature line
        drawLine(dx + w * 0.08f, dy, dx + w * 0.35f, dy, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#336699"); strokeWidth = 1f })
        dy += gap

        // ── Address ───────────────────────────────────────────────────────────
        val addr = card.additionalFields["address"] ?: "41A BLACK'S ROAD SUFFOLK BELFAST BT11 9LS"
        drawText(this, "8.", dx, dy, numSz, numColor, bold = true)
        drawText(this, addr, dx + w * 0.08f, dy, h * 0.034f, valColor)
        dy += gap * 0.8f

        // ── Categories bar ────────────────────────────────────────────────────
        drawText(this, "A/B/f/k/q", dx, dy, h * 0.036f, Color.parseColor("#003087"), bold = true)

        // ── Coat of Arms watermark right side ────────────────────────────────
        drawUKCoatOfArms(this, w * 0.78f, h * 0.55f, h * 0.22f)
    }

    private fun drawUKFlag(canvas: Canvas, rect: RectF) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // Blue background
        p.color = Color.parseColor("#012169"); canvas.drawRect(rect, p)
        // White diagonals
        p.color = Color.WHITE; p.strokeWidth = rect.height() * 0.2f; p.style = Paint.Style.STROKE
        canvas.drawLine(rect.left, rect.top, rect.right, rect.bottom, p)
        canvas.drawLine(rect.right, rect.top, rect.left, rect.bottom, p)
        // Red cross
        p.color = Color.parseColor("#C8102E"); p.strokeWidth = rect.height() * 0.12f
        canvas.drawLine(rect.centerX(), rect.top, rect.centerX(), rect.bottom, p)
        canvas.drawLine(rect.left, rect.centerY(), rect.right, rect.centerY(), p)
    }

    private fun drawUKCoatOfArms(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C0A0A8"); alpha = 100 }
        // Shield
        val path = Path().apply {
            moveTo(cx, cy - size * 0.5f)
            lineTo(cx + size * 0.38f, cy - size * 0.2f)
            lineTo(cx + size * 0.38f, cy + size * 0.2f)
            lineTo(cx, cy + size * 0.55f)
            lineTo(cx - size * 0.38f, cy + size * 0.2f)
            lineTo(cx - size * 0.38f, cy - size * 0.2f)
            close()
        }
        canvas.drawPath(path, p)
        // Crest (simplified circle)
        p.alpha = 80
        canvas.drawCircle(cx, cy - size * 0.6f, size * 0.12f, p)
        // Supporters (simplified ovals)
        canvas.drawOval(RectF(cx - size * 0.55f, cy - size * 0.15f, cx - size * 0.35f, cy + size * 0.3f), p)
        canvas.drawOval(RectF(cx + size * 0.35f, cy - size * 0.15f, cx + size * 0.55f, cy + size * 0.3f), p)
    }
}
