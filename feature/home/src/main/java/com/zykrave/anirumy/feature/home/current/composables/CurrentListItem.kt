package com.zykrave.anirumy.feature.home.current.composables
import com.zykrave.anirumy.core.common.utils.NumberUtils.format

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.foundation.background
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zykrave.anirumy.core.common.utils.NumberUtils.isGreaterThanZero
import com.zykrave.anirumy.core.model.media.calculateProgressBarValue
import com.zykrave.anirumy.core.model.media.duration
import com.zykrave.anirumy.core.model.media.exampleCommonMediaListEntry
import com.zykrave.anirumy.core.model.media.progressOrVolumes
import com.zykrave.anirumy.core.network.fragment.CommonMediaListEntry
import com.zykrave.anirumy.core.ui.common.LocalBlurAdult
import com.zykrave.anirumy.core.ui.common.LocalScoreFormat
import com.zykrave.anirumy.core.ui.composables.IncrementOneButton
import com.zykrave.anirumy.core.ui.composables.defaultPlaceholder
import com.zykrave.anirumy.core.ui.composables.media.AiringScheduleText
import com.zykrave.anirumy.core.ui.composables.media.MEDIA_POSTER_COMPACT_HEIGHT
import com.zykrave.anirumy.core.ui.composables.media.MEDIA_POSTER_COMPACT_WIDTH
import com.zykrave.anirumy.core.ui.composables.media.MediaPoster
import com.zykrave.anirumy.core.ui.composables.scores.BadgeScoreIndicator
import com.zykrave.anirumy.core.ui.theme.AniHyouTheme

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CurrentListItem(
    modifier: Modifier = Modifier,
    item: CommonMediaListEntry,
    isPlusEnabled: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onClickPlus: (Int) -> Unit,
    blockPlus: () -> Unit,
) {
    val scoreFormat = LocalScoreFormat.current
    val blurAdult = LocalBlurAdult.current
    ListItem(
        onClick = onClick,
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = Color.Black.copy(alpha = 0.4f),
                spotColor = Color.Black.copy(alpha = 0.4f)
            )
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.05f),
                        Color.White.copy(alpha = 0f)
                    )
                )
            ),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        onLongClick = onLongClick,
        leadingContent = {
            Box {
                MediaPoster(
                    url = item.media?.coverImage?.large,
                    enableBlur = blurAdult && item.media?.basicMediaDetails?.isAdult == true,
                    showShadow = false,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .size(
                            width = MEDIA_POSTER_COMPACT_WIDTH.dp,
                            height = MEDIA_POSTER_COMPACT_HEIGHT.dp
                        )
                )

                if (item.basicMediaListEntry.score?.isGreaterThanZero() == true) {
                    BadgeScoreIndicator(
                        modifier = Modifier.align(Alignment.BottomStart),
                        score = item.basicMediaListEntry.score,
                        scoreFormat = scoreFormat
                    )
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .padding(end = 16.dp)
                .height(MEDIA_POSTER_COMPACT_HEIGHT.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = item.media?.basicMediaDetails?.title?.userPreferred.orEmpty(),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )

            Spacer(modifier = Modifier.weight(1f))

            AiringScheduleText(
                item = item,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                val progress = item.basicMediaListEntry.progressOrVolumes()?.format() ?: 0
                val duration = item.duration()?.format()
                Text(
                    text = if (duration != null) "$progress/$duration" else "$progress",
                    fontSize = 15.sp,
                )

                IncrementOneButton(
                    onClickPlus = onClickPlus,
                    blockPlus = blockPlus,
                    enabled = isPlusEnabled,
                )
            }//:Row
            LinearProgressIndicator(
                progress = { item.calculateProgressBarValue() },
                modifier = Modifier
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceColorAtElevation(94.dp),
                strokeCap = StrokeCap.Round,
                drawStopIndicator = { },
            )
        }//:Column
    }
}

@Composable
fun CurrentListItemPlaceholder(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .size(
                width = 350.dp,
                height = (MEDIA_POSTER_COMPACT_HEIGHT + 16).dp
            )
            .padding(start = 16.dp, end = 0.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(
                    width = MEDIA_POSTER_COMPACT_WIDTH.dp,
                    height = MEDIA_POSTER_COMPACT_HEIGHT.dp
                )
                .defaultPlaceholder(visible = true)
        )

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "This is a placeholder",
                modifier = Modifier.defaultPlaceholder(visible = true),
                fontSize = 16.sp,
            )
            Text(
                text = "Loading item",
                modifier = Modifier.defaultPlaceholder(visible = true),
                fontSize = 15.sp,
            )

            Text(
                text = "Loading",
                modifier = Modifier.defaultPlaceholder(visible = true),
                fontSize = 15.sp,
            )
        }//:Column
    }//:Row
}

@Preview
@Composable
private fun CurrentListItemPreview() {
    AniHyouTheme {
        Surface {
            Column {
                CurrentListItem(
                    item = exampleCommonMediaListEntry,
                    isPlusEnabled = true,
                    onClick = {},
                    onLongClick = {},
                    onClickPlus = {},
                    blockPlus = {},
                )
                CurrentListItemPlaceholder()
            }
        }
    }
}
