package com.betafy.presentation.navigation.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Rect

typealias TourStep = com.betafy.betafyapp.core.uikit.components.TourStep

@Composable
fun SpotlightTour(bounds: Rect, step: TourStep, index: Int, count: Int, onNext: () -> Unit, onSkip: () -> Unit) {
    com.betafy.betafyapp.core.uikit.components.SpotlightTour(bounds, step, index, count, onNext, onSkip)
}
