package com.sidephone.calendar.ui.components.core

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Chip(
	modifier: Modifier,
	label: String,
	description: String,
	selected: Boolean,
	textColor: Color,
	textColorSelected: Color,
	focusRequester: FocusRequester,
	background: Color,
	backgroundSelected: Color,
	borderColor: Color,
	borderRadius: Dp,
	onPrev: (() -> Unit)? = null,
	onNext: (() -> Unit)? = null,
	onToggle: (Boolean) -> Unit,
) {
	var focused by remember { mutableStateOf(false) }
	val shape = RoundedCornerShape(borderRadius)

	val borderColor = if (focused && selected) {
		textColor
	} else if (focused || selected) {
		backgroundSelected
	} else {
		borderColor
	}

	Box(
		contentAlignment = Alignment.Center,
		modifier = modifier
			.background(if (selected) backgroundSelected else background, shape)
			.border(BorderStroke(if (focused) 2.dp else 1.dp, borderColor), shape)
			.focusRequester(focusRequester)
			.onFocusChanged { focused = it.isFocused }
			.semantics { contentDescription = description }
			// toggleable is focusable, and also reacts to OK / Enter / D-pad center
			.toggleable(value = selected, role = Role.Checkbox, onValueChange = onToggle)
			.keypadClickable(onClick = { onToggle(!selected) })
			.onPreviewKeyEvent { e ->
				if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false

				when (e.key) {
					Key.MediaPrevious -> {
						if (onPrev != null) { onPrev(); true }
						else false
					}

					Key.MediaNext -> {
						if (onNext != null) { onNext(); true }
						else false
					}

					else -> false
				}
			}
	) {
		Text(
			text = label,
			color = if (selected) textColorSelected else textColor,
			fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
		)
	}
}
