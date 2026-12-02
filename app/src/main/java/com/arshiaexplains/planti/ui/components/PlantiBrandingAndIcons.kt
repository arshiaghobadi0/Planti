package com.arshiaexplains.planti.ui.components

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.ui.theme.PlantiPrimary
import com.arshiaexplains.planti.ui.theme.PlantiPrimaryDark
import com.arshiaexplains.planti.ui.theme.SemanticDanger
import com.arshiaexplains.planti.ui.theme.SemanticSuccess
import com.arshiaexplains.planti.ui.theme.SemanticWarning

object PlantiColorPalette {
    val swatches = listOf(
        "#E68A42",
        "#3E7BFA",
        "#2EA87E",
        "#9B6BFF",
        "#E06377",
        "#D49A2A",
        "#00A3A3",
        "#E05263"
    )
}

object CategoryIconCatalog {
    val options: List<Pair<String, ImageVector>> = listOf(
        "inbox" to Icons.Rounded.Inbox,
        "work" to Icons.Rounded.Work,
        "person" to Icons.Rounded.Person,
        "favorite" to Icons.Rounded.Favorite,
        "school" to Icons.Rounded.School,
        "home" to Icons.Rounded.Home,
        "shopping" to Icons.Rounded.ShoppingBag,
        "fitness" to Icons.Rounded.FitnessCenter,
        "code" to Icons.Rounded.Code,
        "wallet" to Icons.Rounded.AccountBalanceWallet,
        "star" to Icons.Rounded.AutoAwesome
    )

    fun iconFor(key: String?): ImageVector {
        return options.firstOrNull { it.first == key }?.second ?: Icons.Rounded.Inbox
    }
}

fun CategoryEntity.resolveDisplayName(context: Context): String {
    if (customName.isNotBlank()) return customName
    return when (nameKey) {
        "general" -> context.getString(R.string.category_general)
        "work" -> context.getString(R.string.category_work)
        "personal" -> context.getString(R.string.category_personal)
        "health" -> context.getString(R.string.category_health)
        "study" -> context.getString(R.string.category_study)
        else -> context.getString(R.string.category_general)
    }
}

fun TaskPriority.semanticColor(): Color = when (this) {
    TaskPriority.LOW -> SemanticSuccess
    TaskPriority.MEDIUM -> SemanticWarning
    TaskPriority.HIGH -> SemanticDanger
}

@Composable
fun PlantiLogoBadge(
    size: Dp = 56.dp,
    contentDescriptionText: String = "Planti logo",
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(PlantiPrimary, PlantiPrimaryDark)
                )
            )
            .semantics { contentDescription = contentDescriptionText },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.34f),
                    0.45f to Color.Transparent
                )
            )
        }
        Canvas(modifier = Modifier.size(size * 0.56f)) {
            val w = this.size.width
            val h = this.size.height
            val stemWidth = w * 0.28f
            val fg = Color(0xFFFFFBF7)

            // Geometric vertical stem with soft rounded top-left & bottom-right
            drawRoundRect(
                color = fg,
                topLeft = Offset(w * 0.14f, h * 0.08f),
                size = Size(stemWidth, h * 0.84f),
                cornerRadius = CornerRadius(stemWidth * 0.45f, stemWidth * 0.45f)
            )

            // Geometric P bowl outer loop
            val bowl = Path().apply {
                moveTo(w * 0.34f, h * 0.08f)
                lineTo(w * 0.54f, h * 0.08f)
                cubicTo(w * 0.94f, h * 0.08f, w * 0.94f, h * 0.62f, w * 0.54f, h * 0.62f)
                lineTo(w * 0.34f, h * 0.62f)
                close()
            }
            drawPath(path = bowl, color = fg)

            // Negative inner bowl cutout
            val cutout = Path().apply {
                moveTo(w * 0.42f, h * 0.23f)
                lineTo(w * 0.53f, h * 0.23f)
                cubicTo(w * 0.72f, h * 0.23f, w * 0.72f, h * 0.47f, w * 0.53f, h * 0.47f)
                lineTo(w * 0.42f, h * 0.47f)
                close()
            }
            drawPath(path = cutout, color = PlantiPrimary)
        }
    }
}
