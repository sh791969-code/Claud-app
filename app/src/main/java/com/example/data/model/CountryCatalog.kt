package com.example.data.model

import java.security.SecureRandom

data class NumberRangeOption(
    val id: String,
    val label: String,
    val prefixDigits: String,
    val carrierHint: String,
    val remainingDigitsCount: Int
)

data class CountryProfile(
    val code: String,
    val name: String,
    val flag: String,
    val dialCode: String,
    val accentColorHex: Long,
    val ranges: List<NumberRangeOption>
) {
    fun formatDisplayRange(range: NumberRangeOption): String =
        "${range.label} (${range.carrierHint})"
}

object CountryCatalog {
    private val random = SecureRandom()

    val countries: List<CountryProfile> = listOf(
        CountryProfile(
            code = "BD",
            name = "Bangladesh",
            flag = "🇧🇩",
            dialCode = "+880",
            accentColorHex = 0xFF00E676,
            ranges = listOf(
                NumberRangeOption("bd_17", "17xx", "17", "Grameenphone", 8),
                NumberRangeOption("bd_18", "18xx", "18", "Robi", 8),
                NumberRangeOption("bd_19", "19xx", "19", "Banglalink", 8),
                NumberRangeOption("bd_13", "13xx", "13", "Skitto GP", 8),
                NumberRangeOption("bd_16", "16xx", "16", "Airtel", 8),
                NumberRangeOption("bd_15", "15xx", "15", "Teletalk", 8)
            )
        ),
        CountryProfile(
            code = "IN",
            name = "India",
            flag = "🇮🇳",
            dialCode = "+91",
            accentColorHex = 0xFFFF9100,
            ranges = listOf(
                NumberRangeOption("in_98", "98xx", "98", "Airtel / Jio", 8),
                NumberRangeOption("in_97", "97xx", "97", "Airtel", 8),
                NumberRangeOption("in_88", "88xx", "88", "Vodafone Idea", 8),
                NumberRangeOption("in_70", "70xx", "70", "Jio 5G", 8),
                NumberRangeOption("in_63", "63xx", "63", "Jio Mobile", 8)
            )
        ),
        CountryProfile(
            code = "PK",
            name = "Pakistan",
            flag = "🇵🇰",
            dialCode = "+92",
            accentColorHex = 0xFF00C853,
            ranges = listOf(
                NumberRangeOption("pk_300", "300x", "300", "Jazz", 7),
                NumberRangeOption("pk_312", "312x", "312", "Zong 4G", 7),
                NumberRangeOption("pk_333", "333x", "333", "Ufone", 7),
                NumberRangeOption("pk_345", "345x", "345", "Telenor", 7)
            )
        ),
        CountryProfile(
            code = "US",
            name = "United States",
            flag = "🇺🇸",
            dialCode = "+1",
            accentColorHex = 0xFF2979FF,
            ranges = listOf(
                NumberRangeOption("us_212", "212", "212", "New York", 7),
                NumberRangeOption("us_310", "310", "310", "Los Angeles", 7),
                NumberRangeOption("us_415", "415", "415", "San Francisco", 7),
                NumberRangeOption("us_305", "305", "305", "Miami", 7),
                NumberRangeOption("us_646", "646", "646", "NYC Metro", 7)
            )
        ),
        CountryProfile(
            code = "GB",
            name = "United Kingdom",
            flag = "🇬🇧",
            dialCode = "+44",
            accentColorHex = 0xFF7C4DFF,
            ranges = listOf(
                NumberRangeOption("gb_77", "77xx", "77", "London", 8),
                NumberRangeOption("gb_78", "78xx", "78", "O2 UK", 8),
                NumberRangeOption("gb_79", "79xx", "79", "EE 5G", 8),
                NumberRangeOption("gb_74", "74xx", "74", "Three UK", 8)
            )
        ),
        CountryProfile(
            code = "SA",
            name = "Saudi Arabia",
            flag = "🇸🇦",
            dialCode = "+966",
            accentColorHex = 0xFF00BFA5,
            ranges = listOf(
                NumberRangeOption("sa_50", "50xx", "50", "STC", 7),
                NumberRangeOption("sa_55", "55xx", "55", "STC 5G", 7),
                NumberRangeOption("sa_54", "54xx", "54", "Mobily", 7),
                NumberRangeOption("sa_59", "59xx", "59", "Zain KSA", 7)
            )
        ),
        CountryProfile(
            code = "AE",
            name = "United Arab Emirates",
            flag = "🇦🇪",
            dialCode = "+971",
            accentColorHex = 0xFFFF5252,
            ranges = listOf(
                NumberRangeOption("ae_50", "50xx", "50", "Etisalat", 7),
                NumberRangeOption("ae_55", "55xx", "55", "du Dubai", 7),
                NumberRangeOption("ae_52", "52xx", "52", "du Mobile", 7),
                NumberRangeOption("ae_56", "56xx", "56", "Etisalat 5G", 7)
            )
        ),
        CountryProfile(
            code = "MY",
            name = "Malaysia",
            flag = "🇲🇾",
            dialCode = "+60",
            accentColorHex = 0xFFFFC400,
            ranges = listOf(
                NumberRangeOption("my_12", "12xx", "12", "Maxis", 7),
                NumberRangeOption("my_11", "11xx", "11", "CelcomDigi", 8),
                NumberRangeOption("my_16", "16xx", "16", "Digi 5G", 7),
                NumberRangeOption("my_17", "17xx", "17", "Maxis Hotlink", 7)
            )
        ),
        CountryProfile(
            code = "ID",
            name = "Indonesia",
            flag = "🇮🇩",
            dialCode = "+62",
            accentColorHex = 0xFFFF4081,
            ranges = listOf(
                NumberRangeOption("id_812", "812x", "812", "Telkomsel", 8),
                NumberRangeOption("id_857", "857x", "857", "Indosat", 8),
                NumberRangeOption("id_878", "878x", "878", "XL Axiata", 8)
            )
        ),
        CountryProfile(
            code = "SG",
            name = "Singapore",
            flag = "🇸🇬",
            dialCode = "+65",
            accentColorHex = 0xFF00E5FF,
            ranges = listOf(
                NumberRangeOption("sg_81", "81xx", "81", "Singtel", 6),
                NumberRangeOption("sg_91", "91xx", "91", "StarHub", 6),
                NumberRangeOption("sg_84", "84xx", "84", "M1 5G", 6)
            )
        ),
        CountryProfile(
            code = "TR",
            name = "Turkey",
            flag = "🇹🇷",
            dialCode = "+90",
            accentColorHex = 0xFFFF3D57,
            ranges = listOf(
                NumberRangeOption("tr_532", "532x", "532", "Turkcell", 7),
                NumberRangeOption("tr_542", "542x", "542", "Vodafone", 7),
                NumberRangeOption("tr_555", "555x", "555", "Türk Telekom", 7)
            )
        ),
        CountryProfile(
            code = "DE",
            name = "Germany",
            flag = "🇩🇪",
            dialCode = "+49",
            accentColorHex = 0xFFFFD740,
            ranges = listOf(
                NumberRangeOption("de_151", "151x", "151", "Telekom", 8),
                NumberRangeOption("de_160", "160x", "160", "Telekom 5G", 8),
                NumberRangeOption("de_176", "176x", "176", "O2 Germany", 8)
            )
        ),
        CountryProfile(
            code = "CA",
            name = "Canada",
            flag = "🇨🇦",
            dialCode = "+1",
            accentColorHex = 0xFFFF6E40,
            ranges = listOf(
                NumberRangeOption("ca_416", "416", "416", "Toronto", 7),
                NumberRangeOption("ca_604", "604", "604", "Vancouver", 7),
                NumberRangeOption("ca_514", "514", "514", "Montreal", 7)
            )
        ),
        CountryProfile(
            code = "AU",
            name = "Australia",
            flag = "🇦🇺",
            dialCode = "+61",
            accentColorHex = 0xFF40C4FF,
            ranges = listOf(
                NumberRangeOption("au_412", "412x", "412", "Telstra", 6),
                NumberRangeOption("au_421", "421x", "421", "Optus", 6),
                NumberRangeOption("au_432", "432x", "432", "Vodafone", 6)
            )
        ),
        CountryProfile(
            code = "PH",
            name = "Philippines",
            flag = "🇵🇭",
            dialCode = "+63",
            accentColorHex = 0xFF448AFF,
            ranges = listOf(
                NumberRangeOption("ph_917", "917x", "917", "Globe", 7),
                NumberRangeOption("ph_918", "918x", "918", "Smart", 7)
            )
        ),
        CountryProfile(
            code = "VN",
            name = "Vietnam",
            flag = "🇻🇳",
            dialCode = "+84",
            accentColorHex = 0xFFFF5252,
            ranges = listOf(
                NumberRangeOption("vn_90", "90xx", "90", "MobiFone", 7),
                NumberRangeOption("vn_98", "98xx", "98", "Viettel", 7)
            )
        ),
        CountryProfile(
            code = "TH",
            name = "Thailand",
            flag = "🇹🇭",
            dialCode = "+66",
            accentColorHex = 0xFF7C4DFF,
            ranges = listOf(
                NumberRangeOption("th_81", "81xx", "81", "AIS 5G", 7),
                NumberRangeOption("th_89", "89xx", "89", "dtac", 7)
            )
        ),
        CountryProfile(
            code = "BR",
            name = "Brazil",
            flag = "🇧🇷",
            dialCode = "+55",
            accentColorHex = 0xFF00E676,
            ranges = listOf(
                NumberRangeOption("br_119", "11 9xxx", "119", "São Paulo", 8),
                NumberRangeOption("br_219", "21 9xxx", "219", "Rio", 8)
            )
        )
    )

    fun defaultCountry(): CountryProfile = countries.first() // Bangladesh (never International)

    fun findByCode(code: String?): CountryProfile {
        if (code.isNullOrBlank() || code.equals("INTL", ignoreCase = true) || code.equals("INTERNATIONAL", ignoreCase = true)) {
            return defaultCountry()
        }
        return countries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: defaultCountry()
    }

    fun findRange(country: CountryProfile, rangeLabelOrId: String?): NumberRangeOption {
        if (rangeLabelOrId.isNullOrBlank()) return country.ranges.first()
        return country.ranges.firstOrNull {
            it.id.equals(rangeLabelOrId, ignoreCase = true) ||
                it.label.equals(rangeLabelOrId, ignoreCase = true)
        } ?: country.ranges.first()
    }

    fun generatePhoneNumber(country: CountryProfile, range: NumberRangeOption): String {
        val tail = buildString {
            repeat(range.remainingDigitsCount) { index ->
                // Avoid leading 0 on first generated digit for cleaner realistic formatting
                val d = if (index == 0) 2 + random.nextInt(8) else random.nextInt(10)
                append(d)
            }
        }
        val raw = range.prefixDigits + tail
        return when (country.code) {
            "BD" -> "${country.dialCode} ${raw.take(4)}-${raw.drop(4)}"
            "IN" -> "${country.dialCode} ${raw.take(5)}-${raw.drop(5)}"
            "US", "CA" -> "${country.dialCode} (${raw.take(3)}) ${raw.drop(3).take(3)}-${raw.drop(6)}"
            "GB" -> "${country.dialCode} ${raw.take(4)}-${raw.drop(4)}"
            "SG" -> "${country.dialCode} ${raw.take(4)}-${raw.drop(4)}"
            "BR" -> "${country.dialCode} (${raw.take(2)}) ${raw.drop(2).take(5)}-${raw.drop(7)}"
            else -> {
                val p1 = raw.take(3)
                val rest = raw.drop(3)
                val mid = rest.take(3)
                val end = rest.drop(3)
                if (end.isNotEmpty()) "${country.dialCode} $p1-$mid-$end" else "${country.dialCode} $p1-$mid"
            }
        }
    }

    fun generateOtpCode(): String {
        val code = 100000 + random.nextInt(900000)
        return code.toString()
    }
}
