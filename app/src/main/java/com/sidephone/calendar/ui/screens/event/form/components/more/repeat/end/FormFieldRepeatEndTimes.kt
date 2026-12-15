package com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R

@Composable
fun FormFieldRepeatEndTimes() {
	Text(text = " <number field> ")
	Text(text = stringResource(R.string.repeat_end_count_times))
}
