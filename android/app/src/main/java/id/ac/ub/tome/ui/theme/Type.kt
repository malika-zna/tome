package id.ac.ub.tome.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import id.ac.ub.tome.R

// 1. Provider Google Fonts
val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

// 2. Definisi Font Lora & Inter
val LoraFont = GoogleFont("Lora")
val InterFont = GoogleFont("Inter")

val LoraFontFamily = FontFamily(
    Font(googleFont = LoraFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = LoraFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = LoraFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = LoraFont, fontProvider = provider, weight = FontWeight.Bold)
)

val InterFontFamily = FontFamily(
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Bold)
)

// 3. Pemetaan ke Material 3 Typography
// Line height dihitung dari 145% (fontSize * 1.45)
val Typography = Typography(
    // Figma: "headline" · 28/145 (Lora)
    headlineMedium = TextStyle(
        fontFamily = LoraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 40.6.sp
    ),
    // Figma: "app name" · 27/145 (Lora)
    headlineSmall = TextStyle(
        fontFamily = LoraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 27.sp,
        lineHeight = 39.2.sp
    ),
    // Figma: "dialogue title" · 21/145 (Lora)
    titleLarge = TextStyle(
        fontFamily = LoraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 21.sp,
        lineHeight = 30.5.sp
    ),
    // Figma: "description" · 12/145 (Inter)
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.4.sp
    ),
    // Figma: "subtitle" · 10/145 (Inter Bold)
    labelSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.5.sp
    ),
    titleSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 14.5.sp
    ),
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 14.5.sp
    )
)

// 4. Akses langsung dengan nama persis seperti di Figma
object AppTextStyles {
    val headline = Typography.headlineMedium
    val appName = Typography.headlineSmall
    val dialogueTitle = Typography.titleLarge
    val description = Typography.bodySmall
    val subtitle = Typography.labelSmall
    val pageTitle = Typography.titleSmall
    val descriptionSB = Typography.bodySmall.copy(
        fontWeight = FontWeight.SemiBold
    )
    val descriptionM = Typography.bodySmall.copy(
        fontWeight = FontWeight.Medium
    )
    val bottomButton = Typography.titleMedium
    val formText = Typography.titleMedium.copy(
        fontWeight = FontWeight.Normal
    )
}