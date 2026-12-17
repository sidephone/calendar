package com.sidephone.calendar.ui.screens.event.form.components.more.repeat


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import com.sidephone.calendar.R
import com.sidephone.calendar.Settings
import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormCategory
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormDigitField
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormLabel
import com.sidephone.calendar.ui.theme.Dimens

/**
 * Edits how an event repeats: "N [days / weeks / months / years]", or "does not repeat".
 *
 * Frequency and interval are reported together in ONE callback. Two separate callbacks would each
 * call `event.copy(...)` on the same, stale draft, and the second call would overwrite the first.
 *
 * D-pad order: amount  <->  unit selector. OK or Right on the amount jumps to the selector, Left on
 * the selector goes back to the amount. For "does not repeat" the amount field is removed.
 */
@Composable
fun FormDropDownRepeatFrequency(
	frequency: EventRecurrence.Freq,
	interval: Int,
	event: Event,
	onChange: (event: Event) -> Unit,
) {
	val inputFocus = remember { FocusRequester() }
	val unitFocus = remember { FocusRequester() }

	// Unlike the reminder field, the unit needs no local state: the frequency is stored as it is.
	val unit = RepeatUnit.from(frequency)
	val amount = interval.coerceIn(1, Settings.REPEAT_MAX)

	Column(modifier = Modifier.fillMaxWidth()) {
		if (unit != RepeatUnit.NONE) {
			FormCategory(titleResId = R.string.repeat_title)
			Spacer(Modifier.height(Dimens.FORM_INPUT_SPACING))
		}

		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(
				top = Dimens.FORM_INPUT_SPACING,
				bottom = 0.dp,
				start = Dimens.FORM_INPUT_SPACING,
				end = Dimens.FORM_INPUT_SPACING
			),
			verticalAlignment = Alignment.CenterVertically
		) {

			FormLabel(
				modifier = Modifier.weight(1f),
				strResId = if (unit == RepeatUnit.NONE) R.string.repeat_title
				else R.string.repeat_every
			)

			// Amount (hidden for "does not repeat")
			if (unit != RepeatUnit.NONE) {
				FormDigitField(
					number = amount,
					max = Settings.REPEAT_MAX,
					leadingZero = false,
					width = Dimens.FORM_TIME_FIELD_WIDTH * 1.5f,
					focusRequester = inputFocus,
					// Event requires interval >= 1; if the user typed 0, report 1. When the parent
					// keeps the value it already had, DigitField re-syncs its text to it.
					onCommit = { onChange(event.copy(freq = frequency, interval = it.coerceAtLeast(1))) },
					onPrev = null,
					onNext = { unitFocus.requestFocus() },
					onConfirm = { unitFocus.requestFocus() },
				)
				Spacer(Modifier.width(Dimens.FORM_INPUT_SPACING))
			}

			// Unit dropdown
			RepeatUnitSelector(
				modifier = Modifier.defaultMinSize(minWidth = Dimens.FORM_TIME_FIELD_WIDTH),
				unit = unit,
				focusRequester = unitFocus,
				onPrev = { if (unit != RepeatUnit.NONE) inputFocus.requestFocus() },
				onNext = { },
				onSelect = { new ->
					// "Does not repeat" resets the interval, so no stale "every 5" survives,
					// and the end date.
					onChange(
						event.copy(
							freq = new.frequency,
							interval = if (new == RepeatUnit.NONE) 1 else amount,
							maxOccurrences = if (new == RepeatUnit.NONE) null else event.maxOccurrences,
							untilDate = if (new == RepeatUnit.NONE) null else event.untilDate
						)
					)
				},
			)
		}
	}
}
