package com.idcardmaker.models

import android.graphics.Bitmap

data class IdCard(
    val countryCode: String,
    val idTypeId: String,
    val firstName: String,
    val lastName: String,
    val dateOfBirth: String,
    val gender: String,
    val photo: Bitmap?,
    val additionalFields: Map<String, String> = emptyMap()
) {
    val fullName: String get() = "$firstName $lastName".uppercase()
    val firstNameUpper: String get() = firstName.uppercase()
    val lastNameUpper: String get() = lastName.uppercase()
}
