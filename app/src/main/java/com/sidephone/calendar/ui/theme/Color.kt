package com.sidephone.calendar.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color


val LightColorScheme = lightColorScheme(
	// grid
	background = Color(0xFFF7FAFA),
	outline = Color(0xFFD5DBDD), // borders
	secondary = Color(0xFF00897B), // event marker
	onBackground = Color(0xFF1C2224), // date numbers, week days
	onSurfaceVariant = Color(0xFF8B9195), // date numbers outside the current month

	// interactive elements, e.g. selected cell, selected button
	primary = Color(0xFF00796B), // background
	primaryFixedDim = Color(0XFF96CDC7), // background today
	onPrimary = Color(0xFFFFFFFF), // text

	// event list
	primaryContainer = Color(0xFFD6EBEE), // event background
	onPrimaryContainer = Color(0xFF17525C), // event text
	onPrimaryFixed = Color(0xFF3A6A72), // event metadata
	tertiary = Color(0xFFE3E7E9), // add-event background
	onTertiary = Color(0xFF3B4145), // add-event text

	// popup
	surface = Color(0xFFFFFFFF), // popup background
	onSurface = Color(0xFF1C1F21), // popup title text
	onSecondaryContainer = Color(0xFF4A4F53), // popup body text
)

val DarkColorScheme = darkColorScheme(
	// grid
	background = Color(0xFF121212),
	outline = Color(0xFF33373a), // borders
	secondary = Color(0xFF26A69A), // event marker
	onBackground = Color(0xFFDEE3E5), // date numbers, week days
	onSurfaceVariant = Color(0xFF6F6F77), // date numbers outside the current month

	// interactive elements, e.g. selected cell, selected button
	primary = Color(0xFF00796B), // background
	primaryFixedDim = Color(0xFF004D40), // background today
	onPrimary = Color(0xFFFFFFFF), // text

	// event list
	primaryContainer = Color(0xFF004E5A), // event background
	onPrimaryContainer = Color(0xFFD0E8E9), // event text
	onPrimaryFixed = Color(0xFFA5C3C8),  // event metadata
	tertiary = Color(0xFF37393E), // add-event background
	onTertiary = Color(0xFFDEE3E5), // add-event text

	// popup
	surface = Color(0xFF2C2C2E), // popup background
	onSurface = Color(0xFFF2F3F5), // popup title text
	onSecondaryContainer = Color(0xFFD8D9DA), // popup body text
)

const val DISABLED_ALPHA = 0.38f
