package com.idcardmaker.templates

import android.graphics.*
import com.idcardmaker.models.IdCard
import com.idcardmaker.templates.DrawUtils.createBitmap
import com.idcardmaker.templates.DrawUtils.drawNigerianEagle
import com.idcardmaker.templates.DrawUtils.drawPhotoInRect
import com.idcardmaker.templates.DrawUtils.drawText

/**
 * Nigeria International Passport – Data Page
 * Biometric ECOWAS green passport (V2, 2019-present).
 */
class NigeriaPassportTemplate : IdTemplate {

    override fun render(card: IdCard, width: Int, height: Int): Bitmap = createBitmap(width, height) {
        val w = width.toFloat()
        val h = height.toFloat()

        // White-green page background
        drawRoundRect(RectF(0f, 0f, w, h), 20f, 20f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F0F5E8") })

        // Security dot pattern
        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#A5D6A7"); alpha = 60 }
        for (i in 0..20) { for (j in 0..14) { drawCircle(i * w / 20f, j * h / 14f, 3f, secPaint) } }

        // Top green stripe
        val topH = h * 0.14f
        drawRect(0f, 0f, w, topH, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1B5E20") })
        drawText(this, "ECONOMIC COMMUNITY OF WEST AFRICAN STATES", w * 0.03f, topH * 0.42f, h * 0.024f, Color.WHITE)
        drawText(this, "FEDERAL REPUBLIC OF NIGERIA", w / 2f, topH * 0.68f, h * 0.04f, Color.WHITE, bold = true, align = Paint.Align.CENTER)
        drawText(this, "P A S S P O R T", w * 0.72f, topH * 0.55f, h * 0.046f, Color.parseColor("#FFD700"), bold = true)

        // Passport number top right
        val passNo = card.additionalFields["passport_no"] ?: "A00000000"
        drawText(this, passNo, w - w * 0.03f, topH + h * 0.09f, h * 0.04f, Color.parseColor("#1B5E20"), bold = false, align = Paint.Align.RIGHT)

        // Coat of arms
        drawNigerianEagle(this, w / 2f, topH + h * 0.13f, h * 0.1f)

        // Data line separator
        val sepY = topH + h * 0.25f
        drawLine(w * 0.02f, sepY, w * 0.98f, sepY, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#388E3C"); strokeWidth = 1.5f })
        drawText(this, "FEDERAL REPUBLIC OF NIGERIA", w * 0.03f, sepY + h * 0.045f, h * 0.03f, Color.parseColor("#1B5E20"), bold = true)
        drawText(this, "Passport / Passeport", w - w * 0.03f, sepY + h * 0.045f, h * 0.028f, Color.parseColor("#1B5E20"), align = Paint.Align.RIGHT)

        // Photo
        val photoT = sepY + h * 0.07f
        val photoH2 = h * 0.4f
        val photoW2 = w * 0.22f
        val photoRect = RectF(w * 0.02f, photoT, w * 0.02f + photoW2, photoT + photoH2)
        drawPhotoInRect(this, card.photo, photoRect)
        drawRect(photoRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#388E3C"); style = Paint.Style.STROKE; strokeWidth = 2f })

        // Data fields
        val dx = w * 0.28f; var dy = photoT
        val lc = Color.parseColor("#455A64"); val vc = Color.parseColor("#0D0D0D")
        val lSz = h * 0.026f; val vSz = h * 0.038f

        fun pField(label: String, value: String) {
            drawText(this, label, dx, dy, lSz, lc)
            dy += lSz + 2f
            drawText(this, value, dx, dy, vSz, vc, bold = true)
            dy += vSz + h * 0.026f
        }

        pField("Type / Type   Country Code", "P           NGA")
        pField("Surname / Nom", card.lastNameUpper)
        pField("Given Names / Prénoms", card.firstNameUpper)
        pField("Nationality / Nationalité", "NIGERIAN")
        pField("Date of Birth / Date de Naissance", card.dateOfBirth)
        pField("Sex / Sexe   Place of Birth", "${card.gender.uppercase()}     ${card.additionalFields["pob"] ?: "LAGOS"}")
        pField("Date of Issue", card.additionalFields["issue_date"] ?: "20 OCT 20")
        pField("Date of Expiry", card.additionalFields["expiry_date"] ?: "19 OCT 30")

        // MRZ zone
        val mrzY = h * 0.83f
        drawRect(0f, mrzY, w, h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E8F5E9") })
        val ln = card.lastNameUpper.replace(" ", "").take(8).padEnd(8, '<')
        val fn = card.firstNameUpper.replace(" ", "").take(8).padEnd(8, '<')
        val pno = passNo.padEnd(9, '<')
        drawText(this, "P<NGA${ln}<<${fn}<<<<<<<<<<<<<<<<<<", w * 0.03f, mrzY + h * 0.07f, h * 0.037f, Color.parseColor("#1A1A1A"))
        drawText(this, "${pno}NGA0000000M0000000000000000<<<00", w * 0.03f, mrzY + h * 0.16f, h * 0.037f, Color.parseColor("#1A1A1A"))
    }
}
