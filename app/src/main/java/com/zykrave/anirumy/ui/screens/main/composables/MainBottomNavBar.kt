package com.zykrave.anirumy.ui.screens.main.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import com.zykrave.anirumy.core.ui.common.BottomDestination
import com.zykrave.anirumy.core.ui.common.BottomDestination.Companion.testTag
import com.zykrave.anirumy.core.ui.common.LocalNavActionManager
import com.zykrave.anirumy.core.ui.common.navigation.Route
import com.zykrave.anirumy.core.ui.composables.BrushStroke

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MainBottomNavBar(
    currentTopRoute: Route,
    isVisible: Boolean,
    onItemSelected: (Int) -> Unit,
    hazeState: HazeState,
) {
    val navActionManager = LocalNavActionManager.current
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            val density = LocalDensity.current
            val itemBounds = remember {
                mutableStateListOf<androidx.compose.ui.geometry.Rect>().apply {
                    repeat(BottomDestination.values.size) { add(androidx.compose.ui.geometry.Rect.Zero) }
                }
            }
            val selectedIndex = BottomDestination.values
                .indexOfFirst { it.route == currentTopRoute }
                .coerceAtLeast(0)

            val indicatorOffset by animateDpAsState(
                targetValue = with(density) { itemBounds[selectedIndex].left.toDp() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "nav_indicator_offset"
            )
            val indicatorWidth by animateDpAsState(
                targetValue = with(density) { itemBounds[selectedIndex].width.toDp() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "nav_indicator_width"
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = indicatorOffset + 2.dp, y = 6.dp)
                    .width((indicatorWidth - 4.dp).coerceAtLeast(0.dp))
                    .height(62.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
            )

            val hazeTint = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.80f)
            NavigationBar(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = HazeBlurStyle {
                            backgroundColor(hazeTint)
                            blurRadius(20.dp)
                            noiseFactor(0.03f)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(20.dp)
                    ),
                containerColor = Color.Transparent
            ) {
                BottomDestination.values.forEachIndexed { index, dest ->
                    val isSelected = dest.route == currentTopRoute
                    val iconOffsetY by animateDpAsState(
                        targetValue = if (isSelected) (-4).dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "nav_icon_offset"
                    )
                    NavigationBarItem(
                        icon = {
                            Box(modifier = Modifier.offset(y = iconOffsetY)) {
                                dest.Icon(selected = isSelected)
                            }
                        },
                        modifier = Modifier
                            .onGloballyPositioned { coordinates ->
                                itemBounds[index] = coordinates.boundsInParent()
                            }
                            .semantics {
                                testTagsAsResourceId = true
                                testTag = dest.testTag
                            },
                        label = {
                            Text(
                                text = stringResource(dest.title),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = Color.Transparent,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        selected = isSelected,
                        onClick = {
                            if (isSelected) {
                                when (dest) {
                                    BottomDestination.Explore -> {
                                        navActionManager.toSearch()
                                    }

                                    else -> {}
                                }
                            } else {
                                onItemSelected(dest.index)
                                navActionManager.navigate(dest.route)
                            }
                        }
                    )
                }
            }

            BrushStroke(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = indicatorOffset + (indicatorWidth - 32.dp) / 2,
                        y = 70.dp
                    )
                    .width(32.dp)
                    .height(6.dp)
            )
        }
    }
}
