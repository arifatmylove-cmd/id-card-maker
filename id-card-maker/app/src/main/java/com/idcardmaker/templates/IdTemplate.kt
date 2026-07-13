package com.idcardmaker.templates

import android.graphics.Bitmap
import com.idcardmaker.models.IdCard

interface IdTemplate {
    fun render(card: IdCard, width: Int = 1012, height: Int = 638): Bitmap
}
