package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawSecurityPattern
import com.idcardmaker.templates.DrawUtils.drawText

/**
 * USA Driver's License – Generic State format (California-inspired blue/gold/maroon).
 */
class UsaDriversLicenseTemplate : IdTemplate {

    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat()
        val h = height.toFloat()

        // Blue gradient background
        val bgGrad = LinearGradient(0f, 0f, w, h,
            intArrayOf(Color.parseColor("#1A3A6B"), Color.parseColor("#1E4080"), Color.parseColor("#152D5A")),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = bgGrad })
        drawSecurityPattern(this, w, h, Color.parseColor("#2A5A9A"), 20)

        // Golden stripe at top
        drawRect(0f, 0f, w, h * 0.06f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C8A000") })

        // State name
        val state = card.additionalFields["state"] ?: "CALIFORNIA"
        drawText(this, state, w / 2f, h * 0.17f, h * 0.082f, Color.parseColor("#FFD700"), bold = true, align = Paint.Align.CENTER)
        drawText(this, "DRIVER LICENSE", w / 2f, h * 0.25f, h * 0.046f, Color.WHITE, bold = true, align = Paint.Align.CENTER)

        // REAL ID star
        drawText(this, "★", w * 0.93f, h * 0.22f, h * 0.07f, Color.parseColor("#FFD700"))

        // State seal (simplified circle)
        val sealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD700"); alpha = 130; style = Paint.Style.STROKE; strokeWidth = 2f }
        drawCircle(w * 0.12f, h * 0.22f, h * 0.1f, sealPaint)
        drawText(this, "★", w * 0.12f, h * 0.25f, h * 0.07f, Color.parseColor("#FFD700"), align = Paint.Align.CENTER)

        // Photo
        val pL = w * 0.03f; val pT = h * 0.3f; val pW = w * 0.25f; val pH = h * 0.45f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD700"); style = Paint.Style.STROKE; strokeWidth = 2.5f })

        // "CLASS C" badge
        val classPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C8A000") }
        drawRect(RectF(pL, pT + pH + h * 0.02f, pL + pW, pT + pH + h * 0.1f), classPaint)
        drawText(this, "CLASS ${card.additionalFields["class"] ?: "C"}", pL + pW / 2f, pT + pH + h * 0.075f,
            h * 0.04f, Color.WHITE, bold = true, align = Paint.Align.CENTER)

        // Data fields
        val dx = w * 0.34f; var dy = h * 0.32f
        val lc = Color.parseColor("#AAC8F0"); val vc = Color.WHITE
        val lSz = h * 0.027f; val vSz = h * 0.046f

        fun field(label: String, value: String) {
            drawText(this, label, dx, dy, lSz, lc)
            dy += lSz + 3f
            drawText(this, value, dx, dy, vSz, vc, bold = true)
            dy += vSz + h * 0.038f
        }

        field("LAST NAME", card.lastNameUpper)
        field("FIRST NAME", card.firstNameUpper)
        field("DATE OF BIRTH", card.dateOfBirth)
        field("SEX", card.gender.uppercase())
        field("HEIGHT", card.additionalFields["height"] ?: "5'-10\"")
        field("ADDRESS", card.additionalFields["address"] ?: "123 MAIN ST, LOS ANGELES CA")

        val licNo = card.additionalFields["licence_no"] ?: "D1234567"
        drawText(this, "DL  $licNo", dx, dy, h * 0.038f, Color.parseColor("#FFD700"), bold = true)
        dy += h * 0.06f
        drawText(this, "EXP  ${card.additionalFields["expiry_date"] ?: "08/2028"}",
            dx, dy, h * 0.038f, vc)
        drawText(this, "ISS  ${card.additionalFields["issue_date"] ?: "08/2024"}",
            dx + w * 0.28f, dy, h * 0.038f, vc)

        // Maroon bottom bar
        drawRect(0f, h * 0.88f, w, h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#6B0000") })
        // Barcode
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        var bx = w * 0.05f
        while (bx < w * 0.95f) {
            val bw = if (bx.toInt() % 7 < 3) 3f else 1.5f
            drawRect(bx, h * 0.9f, bx + bw, h * 0.98f, barPaint)
            bx += bw + 2.5f
        }
    }
}
