package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawText

class UsaPassportCardTemplate : IdTemplate {
    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat(); val h = height.toFloat()
        // Blue background
        drawRoundRect(RectF(0f, 0f, w, h), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, Color.parseColor("#00205B"), Color.parseColor("#003087"), Shader.TileMode.CLAMP)
        })
        // Eagle watermark
        val wPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1A3A7A") }
        drawCircle(w * 0.65f, h * 0.45f, h * 0.3f, wPaint)

        drawText(this, "UNITED STATES OF AMERICA", w / 2f, h * 0.12f, h * 0.048f, Color.parseColor("#FFD700"), bold = true, align = Paint.Align.CENTER)
        drawText(this, "PASSPORT CARD", w / 2f, h * 0.2f, h * 0.04f, Color.WHITE, align = Paint.Align.CENTER)
        drawText(this, "U.S. DEPARTMENT OF STATE", w / 2f, h * 0.27f, h * 0.03f, Color.parseColor("#AAC0E0"), align = Paint.Align.CENTER)

        val pL = w * 0.03f; val pT = h * 0.3f; val pW = w * 0.28f; val pH = h * 0.45f
        drawPhotoInRect(this, card.photo, RectF(pL, pT, pL + pW, pT + pH))
        drawRect(RectF(pL, pT, pL + pW, pT + pH), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD700"); style = Paint.Style.STROKE; strokeWidth = 2f })

        val dx = w * 0.36f; var dy = h * 0.35f
        fun f(l: String, v: String) {
            drawText(this, l, dx, dy, h * 0.028f, Color.parseColor("#88AACC"))
            dy += h * 0.033f
            drawText(this, v, dx, dy, h * 0.044f, Color.WHITE, bold = true)
            dy += h * 0.065f
        }
        f("SURNAME", card.lastNameUpper)
        f("GIVEN NAMES", card.firstNameUpper)
        f("DATE OF BIRTH", card.dateOfBirth)
        f("SEX", card.gender.uppercase())

        val passNo = card.additionalFields["passport_no"] ?: "555888999"
        drawText(this, "PASSPORT CARD NO:", dx, dy, h * 0.03f, Color.parseColor("#88AACC"))
        drawText(this, passNo, dx, dy + h * 0.045f, h * 0.05f, Color.parseColor("#FFD700"), bold = true)

        // MRZ
        drawRect(0f, h * 0.85f, w, h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#001040") })
        val ln = card.lastNameUpper.take(8).padEnd(8, '<')
        val fn = card.firstNameUpper.take(8).padEnd(8, '<')
        drawText(this, "P<USA${ln}<<${fn}<<<<<<<<<<<<", w * 0.03f, h * 0.93f, h * 0.034f, Color.WHITE)
        drawText(this, "${passNo}USA0000000M0000000<<<<<<<<0", w * 0.03f, h * 0.97f, h * 0.034f, Color.WHITE)
    }
}
