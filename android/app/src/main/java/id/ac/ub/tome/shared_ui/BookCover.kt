package id.ac.ub.tome.shared_ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.ub.tome.ui.theme.AccentGreenText
import id.ac.ub.tome.ui.theme.ForestGreenLight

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