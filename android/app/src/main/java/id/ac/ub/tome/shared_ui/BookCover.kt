package id.ac.ub.tome.shared_ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.tome.ui.theme.AccentGreenText
import id.ac.ub.tome.ui.theme.ForestGreenLight
import id.ac.ub.tome.ui.theme.InterFontFamily
import id.ac.ub.tome.ui.theme.LoraFontFamily
import id.ac.ub.tome.ui.theme.TextDark

@Composable
fun BookCover(
    title: String = "",
    author: String = "",
    bgColor: Color = ForestGreenLight,
    accentColor: Color = TextDark,
    isFavorite: Boolean = false,
    showFavoriteBadge: Boolean = isFavorite,
    onFavoriteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Pick color based on title hash if default color
    val coverBgColor = when {
        title.contains("Seni", ignoreCase = true) -> Color(0xFFD8E4C7)
        title.contains("Pulang", ignoreCase = true) -> Color(0xFFB9CBD8)
        title.contains("Filosofi", ignoreCase = true) -> Color(0xFFF6E7CA)
        title.contains("Atomic", ignoreCase = true) -> Color(0xFFE4D6C7)
        bgColor != ForestGreenLight -> bgColor
        else -> Color(0xFFD8E4C7)
    }

    Surface(
        modifier = modifier
            .aspectRatio(0.72f),
        shape = RoundedCornerShape(8.dp),
        color = coverBgColor
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "LEMBAR / PUSTAKA",
                        fontFamily = InterFontFamily,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = accentColor.copy(alpha = 0.65f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (title.isNotBlank()) {
                        Text(
                            text = title,
                            fontFamily = LoraFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = accentColor,
                            lineHeight = 20.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(2.dp)
                                .background(accentColor)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(2.dp)
                                .background(accentColor.copy(alpha = 0.55f))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .height(2.dp)
                                .background(accentColor.copy(alpha = 0.55f))
                        )
                    }
                }

                if (author.isNotBlank()) {
                    Text(
                        text = author.uppercase(),
                        fontFamily = InterFontFamily,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = accentColor.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(2.dp)
                            .background(accentColor.copy(alpha = 0.35f))
                    )
                }
            }

            if (showFavoriteBadge) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(enabled = onFavoriteClick != null) {
                            onFavoriteClick?.invoke()
                        },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = if (isFavorite) TextDark else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookCover(
    bgColor: Color = ForestGreenLight,
    accentColor: Color = AccentGreenText,
    isFavorite: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .aspectRatio(0.7f),
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(2.dp)
                            .background(accentColor.copy(alpha = 0.55f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(2.dp)
                            .background(accentColor.copy(alpha = 0.55f))
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(2.dp)
                        .background(accentColor.copy(alpha = 0.35f))
                )
            }

            if (isFavorite) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .fillMaxWidth(0.3f)
                        .aspectRatio(1f),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.85f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Favorit",
                            tint = accentColor,
                            modifier = Modifier.fillMaxSize(0.6f)
                        )
                    }
                }
            }
        }
    }
}