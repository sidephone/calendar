package com.sidephone.calendar.ui.components.core.timeField


import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import android.text.format.DateFormat
import java.time.YearMonth


private enum class DateUnit { Day, Month, Year }

/** Day/month/year order of the device's date format, e.g. [Month, Day, Year] for en-US. */
private fun deviceDateOrder(context: Context): List<DateUnit> {
	val order = DateFormat.getDateFormatOrder(context)
		.toList()
		.mapNotNull {
			when (it) {
				'd', 'D' -> DateUnit.Day
				'M', 'L' -> DateUnit.Month
				'y', 'Y' -> DateUnit.Year
				else -> null
			}
		}
		.distinct()
	return if (order.size == 3) order else listOf(DateUnit.Day, DateUnit.Month, DateUnit.Year)
}

@Composable
fun DateField(
	modifier: Modifier = Modifier,
	@StringRes titleResId: Int,
	day: Int,
	month: Int,
	year: Int,
	labelTextColor: Color,
	inputTextColor: Color,
	inputBackgroundColor: Color,
	borderColor: Color,
	selectedBorderColor: Color,
	borderRadius: Dp,
	inputSpacing: Dp,
	inputWidth: Dp,
	externalFocusRequester: FocusRequester? = null,
	onDateChange: (day: Int, month: Int, year: Int) -> Unit,
	onDone: () -> Unit = {},
	onPrev: (() -> Unit)? = null,
	onNext: (() -> Unit)? = null,
) {
	val context = LocalContext.current
	val configuration = LocalConfiguration.current

	// Recomputed if the locale changes.
	val order = remember(configuration) { deviceDateOrder(context) }
	val focusRequesters = remember { DateUnit.entries.associateWith { FocusRequester() } }

	// The first field in reading order answers to the external requester, so that the parent can focus the date.
	fun focusRequesterOf(unit: DateUnit): FocusRequester =
		if (externalFocusRequester != null && unit == order.first()) externalFocusRequester
		else focusRequesters.getValue(unit)

	// The month can be 0 while the user is editing, which YearMonth rejects.
	val maxDay = YearMonth.of(year, month.coerceIn(1, 12)).lengthOfMonth()

	Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
		// Title

		if (titleResId != 0) {
			Text(
				modifier = Modifier.weight(1f),
				text = stringResource(titleResId),
				style = MaterialTheme.typography.titleMedium,
				color = labelTextColor,
			)
		}

		// Keep the fields in reading order (and D-pad left/right consistent) in RTL.
		CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(inputSpacing),
			) {
				order.forEachIndexed { index, unit ->
					val prev = order.getOrNull(index - 1)
					val next = order.getOrNull(index + 1)

					val onPrev =
						if (prev == null) onPrev
						else { { focusRequesterOf(prev).requestFocus() } }
					val onNext =
						if (next == null) onNext
						else { { focusRequesterOf(next).requestFocus() } }

					DigitField(
						number = when (unit) {
							DateUnit.Day -> day
							DateUnit.Month -> month
							DateUnit.Year -> year
						},
						max = when (unit) {
							DateUnit.Day -> maxDay
							DateUnit.Month -> 12
							DateUnit.Year -> 9999
						},
						maxFirstDigit = when (unit) {
							DateUnit.Day -> maxDay / 10
							DateUnit.Month -> 1
							DateUnit.Year -> 9
						},
						maxDigits = if (unit == DateUnit.Year) 4 else 2,
						focusRequester = focusRequesterOf(unit),
						textColor = inputTextColor,
						inputBackgroundColor = inputBackgroundColor,
						borderColor = borderColor,
						selectedBorderColor = selectedBorderColor,
						borderRadius = borderRadius,
						width = if (unit == DateUnit.Year) inputWidth * 1.6f else inputWidth,
						onCommit = {
							when (unit) {
								DateUnit.Day -> onDateChange(it, month, year)
								DateUnit.Month -> onDateChange(day, it, year)
								DateUnit.Year -> onDateChange(day, month, it)
							}
						},
						onPrev = { onPrev?.invoke() },
						onNext = { onNext?.invoke() },
						onConfirm = { onNext?.invoke() ?: onDone() },
						onFilled = { onNext?.invoke() ?: onDone() },
					)
				}
			}
		}
	}
}
