package com.sidephone.calendar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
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
	background: Color,
	backgroundSelected: Color,
	borderColor: Color,
	borderRadius: Dp,
	height: Dp,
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
			.height(height)
			.background(if (selected) backgroundSelected else background, shape)
			.border(BorderStroke(if (focused) 2.dp else 1.dp, borderColor), shape)
			.onFocusChanged { focused = it.isFocused }
			.semantics { contentDescription = description }
			// toggleable is focusable, and also reacts to OK / Enter / D-pad center
			.toggleable(value = selected, role = Role.Checkbox, onValueChange = onToggle)
	) {
		Text(
			text = label,
			color = if (selected) textColorSelected else textColor,
			fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
		)
	}
}
