package com.paulfvt.vocabtoeic.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.paulfvt.vocabtoeic.core.designsystem.theme.VocabTheme

enum class TileState { IDLE, SELECTED, CORRECT, WRONG, DONE }

// Tuile d'un choix (paires, phrase à trou, piège) : une touche avec un rebord en bas, qui passe au vert si elle est
// juste et tremble en rouge si elle est fausse. stateLabel donne l'état en texte pour les lecteurs d'écran.
@Composable
fun ChoiceTile(
    text: String,
    state: TileState,
    onClick: () -> Unit,
    stateLabel: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val extra = VocabTheme.extraColors
    val border by animateColorAsState(
        when (state) {
            TileState.SELECTED -> colors.primary
            TileState.CORRECT -> extra.success
            TileState.WRONG -> colors.error
            else -> colors.outline
        },
        label = "border"
    )
    val background by animateColorAsState(
        when (state) {
            TileState.CORRECT -> extra.successContainer
            TileState.WRONG -> colors.errorContainer
            else -> colors.surfaceContainerLowest
        },
        label = "background"
    )
    val content = when (state) {
        TileState.SELECTED -> colors.primary
        TileState.CORRECT -> extra.success
        TileState.WRONG -> colors.error
        else -> colors.onSurface
    }

    // Tremblement de la tuile fausse.
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state) {
        if (state == TileState.WRONG) {
            shake.animateTo(
                0f,
                keyframes {
                    durationMillis = 320
                    -10f at 40
                    10f at 100
                    -8f at 160
                    6f at 220
                    0f at 320
                }
            )
        }
    }

    Box(
        modifier = modifier
            .offset { IntOffset(shake.value.dp.roundToPx(), 0) }
            .alpha(if (state == TileState.DONE) 0.35f else 1f)
    ) {
        // Le rebord du bas : une copie de la tuile décalée de 3 dp, dessinée dessous.
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = border,
            modifier = Modifier.matchParentSize().padding(top = 3.dp)
        ) {}
        Surface(
            onClick = onClick,
            enabled = enabled && state != TileState.DONE,
            shape = MaterialTheme.shapes.medium,
            color = background,
            contentColor = content,
            border = BorderStroke(1.dp, border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 3.dp)
                .heightIn(min = 52.dp)
                .semantics {
                    role = Role.Button
                    stateLabel?.let { stateDescription = it }
                }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }
        }
    }
}
