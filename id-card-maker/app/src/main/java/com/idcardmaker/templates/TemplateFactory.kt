package com.idcardmaker.templates

object TemplateFactory {
    fun get(idTypeId: String): IdTemplate = when (idTypeId) {
        "ng_nin"     -> NigeriaNinTemplate()
        "ng_pvc"     -> NigeriaPvcTemplate()
        "ng_passport"-> NigeriaPassportTemplate()
        "ng_drivers" -> NigeriaDriversTemplate()
        "us_dl"      -> UsaDriversLicenseTemplate()
        "us_id"      -> UsaStateIdTemplate()
        "us_passport"-> UsaPassportCardTemplate()
        "uk_dl"      -> UkDrivingLicenceTemplate()
        "uk_rp"      -> UkResidencePermitTemplate()
        "gh_id"      -> GhanaCardTemplate()
        "ke_id"      -> KenyaNationalIdTemplate()
        "za_id"      -> SouthAfricaSmartIdTemplate()
        "ca_dl"      -> CanadaDriversLicenceTemplate()
        "in_aadhaar" -> IndiaAadhaarTemplate()
        "in_pan"     -> IndiaPanTemplate()
        "fr_id"      -> FranceNationalIdTemplate()
        "de_id"      -> GermanyNationalIdTemplate()
        "ae_id"      -> UaeEmiratesIdTemplate()
        else         -> NigeriaNinTemplate()
    }
}
