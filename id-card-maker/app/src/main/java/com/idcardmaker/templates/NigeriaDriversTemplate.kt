package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawNigerianEagle
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawSecurityPattern
import com.idcardmaker.templates.DrawUtils.drawText

/**
 * Nigeria FRSC Driver's License
 * Red/white card with FRSC logo, Nigerian coat of arms, and standard driver data.
 */
class NigeriaDriversTemplate : IdTemplate {

    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat()
        val h = height.toFloat()

        // White base
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })

        drawSecurityPattern(this, w, h, Color.parseColor("#B71C1C"), 12)

        // Nigerian map watermark
        val wPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFCDD2"); alpha = 80
        }
        drawOval(RectF(w * 0.3f, h * 0.05f, w * 0.95f, h * 0.9f), wPaint)

        // Red top header
        val hdrH = h * 0.22f
        drawRoundRect(RectF(0f, 0f, w, hdrH + 4f), 28f, 0f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#B71C1C") })

        drawNigerianEagle(this, w * 0.08f, hdrH * 0.5f, hdrH * 0.42f)

        drawText(this, "FEDERAL REPUBLIC OF NIGERIA", w * 0.18f, hdrH * 0.38f,
            h * 0.042f, Color.WHITE, bold = true)
        drawText(this, "FEDERAL ROAD SAFETY CORPS", w * 0.18f, hdrH * 0.65f,
            h * 0.034f, Color.parseColor("#FFCDD2"))

        // "DRIVER'S LICENCE" strip
        drawRect(0f, hdrH - h * 0.06f, w, hdrH,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#7B0000") })
        drawText(this, "DRIVER'S LICENCE", w / 2f, hdrH - h * 0.01f,
            h * 0.042f, Color.WHITE, bold = true, align = Paint.Align.CENTER)

        // Photo
        val pL = w * 0.03f; val pT = hdrH + h * 0.05f
        val pW = w * 0.22f; val pH = h * 0.44f
        val pRect = RectF(pL, pT, pL + pW, pT + pH)
        drawPhotoInRect(this, card.photo, pRect)
        drawRect(pRect, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B71C1C"); style = Paint.Style.STROKE; strokeWidth = 2f
        })

        // Data
        val dx = w * 0.3f; var dy = hdrH + h * 0.1f
        val lc = Color.parseColor("#B71C1C"); val vc = Color.parseColor("#111111")
        val lSz = h * 0.03f; val vSz = h * 0.044f

        fun f(label: String, value: String) {
            drawText(this, label, dx, dy, lSz, lc, bold = true)
            dy += lSz + 3f
            drawText(this, value, dx, dy, vSz, vc, bold = true)
            dy += vSz + h * 0.038f
        }

        f("SURNAME", card.lastNameUpper)
        f("FIRST NAME", card.firstNameUpper)
        f("DATE OF BIRTH", card.dateOfBirth)
        f("GENDER", card.gender.uppercase())

        val licNo = card.additionalFields["licence_no"] ?: "LAG-23456789AA"
        f("LICENCE NO", licNo)

        // Divider
        drawLine(w * 0.03f, h * 0.76f, w * 0.97f, h * 0.76f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#B71C1C"); strokeWidth = 1.5f })

        // Barcode placeholder
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1A1A1A") }
        var bx = w * 0.03f
        while (bx < w * 0.97f) {
            val bw = if (bx.toInt() % 5 < 2) 3f else 1.5f
            drawRect(bx, h * 0.82f, bx + bw, h * 0.91f, barPaint)
            bx += bw + 2f
        }
        drawText(this, card.additionalFields["licence_no"] ?: "LAG-23456789AA",
            w / 2f, h * 0.97f, h * 0.028f, Color.parseColor("#333333"),
            align = Paint.Align.CENTER)
    }
}
