package com.idcardmaker.templates

import android.graphics.*

object DrawUtils {

    fun drawRoundedBitmap(source: Bitmap, cornerRadius: Float = 16f): Bitmap {
        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = RectF(0f, 0f, source.width.toFloat(), source.height.toFloat())
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(source, 0f, 0f, paint)
        return output
    }

    fun drawPhotoInRect(canvas: Canvas, photo: Bitmap?, rect: RectF, paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)) {
        if (photo == null) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CCCCCC") }
            canvas.drawRect(rect, bgPaint)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#888888")
                textSize = rect.width() * 0.12f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("PHOTO", rect.centerX(), rect.centerY(), textPaint)
            return
        }
        val src = RectF(0f, 0f, photo.width.toFloat(), photo.height.toFloat())
        val scale = maxOf(rect.width() / src.width(), rect.height() / src.height())
        val scaledW = src.width() * scale
        val scaledH = src.height() * scale
        val srcCropped = RectF(
            (scaledW - rect.width()) / 2f / scale,
            (scaledH - rect.height()) / 2f / scale,
            (scaledW + rect.width()) / 2f / scale,
            (scaledH + rect.height()) / 2f / scale
        )
        canvas.save()
        canvas.clipRect(rect)
        canvas.drawBitmap(photo, srcCropped.toRect(), rect, paint)
        canvas.restore()
    }

    fun RectF.toRect(): Rect = Rect(left.toInt(), top.toInt(), right.toInt(), bottom.toInt())

    fun drawSecurityPattern(canvas: Canvas, width: Float, height: Float, color: Int, alpha: Int = 30) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = alpha
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }
        var y = 0f
        while (y < height) {
            canvas.drawLine(0f, y, width, y + 40f, paint)
            y += 8f
        }
    }

    fun drawText(
        canvas: Canvas, text: String, x: Float, y: Float,
        sizeSp: Float, color: Int, bold: Boolean = false,
        align: Paint.Align = Paint.Align.LEFT, alpha: Int = 255
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = alpha
            textSize = sizeSp
            textAlign = align
            if (bold) typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(text, x, y, p)
    }

    fun labelValue(
        canvas: Canvas,
        label: String, value: String,
        x: Float, y: Float,
        labelSize: Float, valueSize: Float,
        labelColor: Int, valueColor: Int,
        boldValue: Boolean = true
    ) {
        drawText(canvas, label, x, y, labelSize, labelColor)
        drawText(canvas, value, x, y + valueSize + 2f, valueSize, valueColor, boldValue)
    }

    fun drawCardBackground(canvas: Canvas, width: Float, height: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawRoundRect(RectF(0f, 0f, width, height), 28f, 28f, paint)
    }

    fun drawStripe(canvas: Canvas, y: Float, height: Float, width: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawRect(0f, y, width, y + height, paint)
    }

    fun drawNigerianEagle(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        // Simplified coat of arms representation using shapes
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#006400")
            alpha = 180
        }
        // Shield body
        val path = Path().apply {
            moveTo(cx, cy - size * 0.6f)
            lineTo(cx + size * 0.45f, cy - size * 0.2f)
            lineTo(cx + size * 0.45f, cy + size * 0.25f)
            lineTo(cx, cy + size * 0.6f)
            lineTo(cx - size * 0.45f, cy + size * 0.25f)
            lineTo(cx - size * 0.45f, cy - size * 0.2f)
            close()
        }
        canvas.drawPath(path, paint)
        // Y shape (Niger-Benue confluence)
        val yPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = size * 0.1f
            style = Paint.Style.STROKE
        }
        canvas.drawLine(cx, cy - size * 0.3f, cx, cy + size * 0.1f, yPaint)
        canvas.drawLine(cx, cy + size * 0.1f, cx - size * 0.2f, cy + size * 0.4f, yPaint)
        canvas.drawLine(cx, cy + size * 0.1f, cx + size * 0.2f, cy + size * 0.4f, yPaint)
        // Eagles on top
        val eaglePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1C1C1C") }
        canvas.drawOval(RectF(cx - size * 0.55f, cy - size * 0.75f, cx - size * 0.25f, cy - size * 0.5f), eaglePaint)
        canvas.drawOval(RectF(cx + size * 0.25f, cy - size * 0.75f, cx + size * 0.55f, cy - size * 0.5f), eaglePaint)
    }

    fun drawQrCodePlaceholder(canvas: Canvas, rect: RectF, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        val cellSize = rect.width() / 10f
        for (row in 0 until 10) {
            for (col in 0 until 10) {
                if ((row + col) % 2 == 0 || (row < 3 && col < 3) || (row < 3 && col > 6) || (row > 6 && col < 3)) {
                    canvas.drawRect(
                        rect.left + col * cellSize, rect.top + row * cellSize,
                        rect.left + (col + 1) * cellSize, rect.top + (row + 1) * cellSize, paint
                    )
                }
            }
        }
    }

    fun createBitmap(width: Int, height: Int, block: Canvas.() -> Unit): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.block()
        return bmp
    }
}
