package com.sidephone.calendar.ui.screens.calendar.calendar

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun EventMetadataEntry(
	modifier: Modifier = Modifier,
	iconResId: Int,
	text: String,
	textColor: Color
) {
	if (text.isNotBlank()) {
		Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
			Icon(
				modifier = Modifier.padding(
					top = Dimens.EVENT_LIST_META_PADDING,
					bottom = Dimens.EVENT_LIST_META_PADDING,
					start = Dimens.EVENT_LIST_META_PADDING,
					end = Dimens.EVENT_LIST_META_PADDING * 2
				),
				painter = painterResource(iconResId),
				tint = textColor,
				contentDescription = null
			)
			Text(
				style = MaterialTheme.typography.bodyMedium,
				text = text,
				color = textColor
			)
		}
	}
}
