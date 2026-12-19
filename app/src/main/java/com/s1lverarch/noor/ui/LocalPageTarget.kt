/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Shim: Square's page-target local. Noor has no page-morph, so it stays null.
 */
package com.s1lverarch.noor.ui

import androidx.compose.runtime.compositionLocalOf

val LocalPageTarget = compositionLocalOf<Any?> { null }
