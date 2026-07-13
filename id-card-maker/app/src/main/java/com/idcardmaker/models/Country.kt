package com.idcardmaker.models

data class Country(
    val code: String,
    val name: String,
    val flag: String,
    val idTypes: List<IdType>
)

data class IdType(
    val id: String,
    val name: String,
    val description: String
)

object CountryRepository {
    val countries = listOf(
        Country(
            code = "NG", name = "Nigeria", flag = "🇳🇬",
            idTypes = listOf(
                IdType("ng_nin", "NIN Slip (Digital)", "National Identification Number"),
                IdType("ng_pvc", "Permanent Voter's Card", "INEC Voter's Card"),
                IdType("ng_passport", "International Passport", "Federal Republic of Nigeria Passport"),
                IdType("ng_drivers", "Driver's License", "FRSC Driver's License")
            )
        ),
        Country(
            code = "US", name = "United States", flag = "🇺🇸",
            idTypes = listOf(
                IdType("us_dl", "Driver's License", "State Driver's License"),
                IdType("us_id", "State ID Card", "Government Issued Photo ID"),
                IdType("us_passport", "US Passport Card", "Department of State")
            )
        ),
        Country(
            code = "GB", name = "United Kingdom", flag = "🇬🇧",
            idTypes = listOf(
                IdType("uk_dl", "Driving Licence", "DVLA Driving Licence"),
                IdType("uk_rp", "Residence Permit", "Biometric Residence Permit"),
                IdType("uk_passport", "British Passport", "HM Passport Office")
            )
        ),
        Country(
            code = "GH", name = "Ghana", flag = "🇬🇭",
            idTypes = listOf(
                IdType("gh_id", "Ghana Card", "National Identification Authority"),
                IdType("gh_passport", "Ghana Passport", "Republic of Ghana Passport"),
                IdType("gh_voters", "Voter's ID", "Electoral Commission Ghana")
            )
        ),
        Country(
            code = "KE", name = "Kenya", flag = "🇰🇪",
            idTypes = listOf(
                IdType("ke_id", "National ID", "Kenya National Identity Card"),
                IdType("ke_passport", "Kenya Passport", "Republic of Kenya Passport"),
                IdType("ke_dl", "Driving Licence", "NTSA Driving Licence")
            )
        ),
        Country(
            code = "ZA", name = "South Africa", flag = "🇿🇦",
            idTypes = listOf(
                IdType("za_id", "Smart ID Card", "Department of Home Affairs"),
                IdType("za_passport", "SA Passport", "Republic of South Africa Passport"),
                IdType("za_dl", "Driving Licence", "Department of Transport")
            )
        ),
        Country(
            code = "CA", name = "Canada", flag = "🇨🇦",
            idTypes = listOf(
                IdType("ca_dl", "Driver's Licence", "Provincial Driver's Licence"),
                IdType("ca_health", "Health Card", "Provincial Health Card"),
                IdType("ca_passport", "Canadian Passport", "Passport Canada")
            )
        ),
        Country(
            code = "IN", name = "India", flag = "🇮🇳",
            idTypes = listOf(
                IdType("in_aadhaar", "Aadhaar Card", "UIDAI Aadhaar Card"),
                IdType("in_pan", "PAN Card", "Income Tax Department"),
                IdType("in_dl", "Driving Licence", "Ministry of Road Transport"),
                IdType("in_passport", "Indian Passport", "Ministry of External Affairs")
            )
        ),
        Country(
            code = "FR", name = "France", flag = "🇫🇷",
            idTypes = listOf(
                IdType("fr_id", "Carte Nationale d'Identité", "French National ID Card"),
                IdType("fr_passport", "Passeport Français", "French Passport"),
                IdType("fr_dl", "Permis de Conduire", "French Driving Licence")
            )
        ),
        Country(
            code = "DE", name = "Germany", flag = "🇩🇪",
            idTypes = listOf(
                IdType("de_id", "Personalausweis", "German National ID Card"),
                IdType("de_passport", "Reisepass", "German Passport"),
                IdType("de_dl", "Führerschein", "German Driving Licence")
            )
        ),
        Country(
            code = "AU", name = "Australia", flag = "🇦🇺",
            idTypes = listOf(
                IdType("au_dl", "Driver Licence", "State Driver Licence"),
                IdType("au_passport", "Australian Passport", "Australian Passport Office")
            )
        ),
        Country(
            code = "AE", name = "UAE", flag = "🇦🇪",
            idTypes = listOf(
                IdType("ae_id", "Emirates ID", "Federal Authority for Identity"),
                IdType("ae_passport", "UAE Passport", "UAE Passport & Identity")
            )
        )
    )

    fun findCountry(code: String) = countries.find { it.code == code }
    fun findIdType(countryCode: String, typeId: String) =
        findCountry(countryCode)?.idTypes?.find { it.id == typeId }
}
