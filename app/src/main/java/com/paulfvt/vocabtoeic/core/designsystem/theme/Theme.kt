package com.paulfvt.vocabtoeic.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

private val VocabShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun VocabTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalVocabExtraColors provides if (darkTheme) DarkExtraColors else LightExtraColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = VocabTypography,
            shapes = VocabShapes,
            content = content
        )
    }
}

// Accès aux couleurs et styles propres à l'app : VocabTheme.extraColors.success, VocabTheme.exampleStyle…
object VocabTheme {
    val extraColors: VocabExtraColors
        @Composable get() = LocalVocabExtraColors.current

    val exampleStyle: TextStyle
        @Composable get() = MaterialTheme.typography.bodyLarge.merge(ExampleStyle)
}
