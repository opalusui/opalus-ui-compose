package io.github.opalusui.opalus.ui.adapter.nav3

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import io.github.opalusui.opalus.ui.navigation.excludeSwipeBack as coreexcludeSwipeBack
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack as coreopalusSwipeBack
import io.github.opalusui.opalus.ui.navigation.opalusMatchedTransitionSource as coreopalusMatchedTransitionSource
import io.github.opalusui.opalus.ui.navigation.opalusZoomAlignmentTarget as coreopalusZoomAlignmentTarget

// Source compatibility for applications importing the original Nav3 package.
typealias OpalusSpringParams = io.github.opalusui.opalus.ui.navigation.OpalusSpringParams
typealias OpalusZoomGesture = io.github.opalusui.opalus.ui.navigation.OpalusZoomGesture
typealias OpalusZoomFrame = io.github.opalusui.opalus.ui.navigation.OpalusZoomFrame
typealias OpalusZoomDeparture = io.github.opalusui.opalus.ui.navigation.OpalusZoomDeparture
typealias OpalusSourceAnchor = io.github.opalusui.opalus.ui.navigation.OpalusSourceAnchor
typealias OpalusZoomDestinationController = io.github.opalusui.opalus.ui.navigation.OpalusZoomDestinationController
typealias OpalusTransitionSourceRegistry = io.github.opalusui.opalus.ui.navigation.OpalusTransitionSourceRegistry
typealias OpalusAboveTransition = io.github.opalusui.opalus.ui.navigation.OpalusAboveTransition
typealias SwipeRelease = io.github.opalusui.opalus.ui.navigation.SwipeRelease
typealias OpalusBackGestureEvent = io.github.opalusui.opalus.ui.navigation.OpalusBackGestureEvent
typealias OpalusBackGesture = io.github.opalusui.opalus.ui.navigation.OpalusBackGesture
val LocalOpalusAboveTransition get() = io.github.opalusui.opalus.ui.navigation.LocalOpalusAboveTransition
val LocalOpalusZoomDestination get() = io.github.opalusui.opalus.ui.navigation.LocalOpalusZoomDestination
val LocalOpalusBackGesture get() = io.github.opalusui.opalus.ui.navigation.LocalOpalusBackGesture

fun Modifier.excludeSwipeBack(): Modifier = coreexcludeSwipeBack()

fun Modifier.opalusSwipeBack(
    enabled: Boolean = true,
    direction: SwipeDirection? = null,
    edgeOnly: Boolean = false,
    edgeWidth: Dp = 20.dp,
    threshold: Float? = null,
    flingVelocity: Float = 450f,
    cancelVelocity: Float = 150f,
    backGestureRegion: BackGestureRegion = BackGestureRegion.Anywhere,
    acceptStart: (Offset, IntSize, PointerType) -> Boolean = { _, _, _ -> true },
    shouldCommit: ((SwipeRelease) -> Boolean)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
): Modifier = coreopalusSwipeBack(enabled, direction, edgeOnly, edgeWidth, threshold, flingVelocity, cancelVelocity, backGestureRegion, acceptStart, shouldCommit, onGestureEvent)

fun Modifier.opalusMatchedTransitionSource(
    id: Any,
    cornerRadius: Dp = 16.dp,
    containerColor: Color = Color.Unspecified,
    flightContent: (@Composable () -> Unit)? = null,
): Modifier = coreopalusMatchedTransitionSource(id, cornerRadius, containerColor, flightContent)

fun Modifier.opalusZoomAlignmentTarget(): Modifier = coreopalusZoomAlignmentTarget()
