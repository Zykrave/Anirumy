package com.zykrave.anirumy.core.ui.composables.media

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zykrave.anirumy.core.model.media.icon
import com.zykrave.anirumy.core.model.media.localized
import com.zykrave.anirumy.core.model.stats.overview.StatusDistribution.Companion.asStat
import com.zykrave.anirumy.core.network.type.MediaListStatus
import com.zykrave.anirumy.core.ui.composables.defaultPlaceholder
import com.zykrave.anirumy.core.ui.composables.scores.SmallScoreIndicator
import com.zykrave.anirumy.core.ui.theme.AniHyouTheme
import com.materialkolor.ktx.harmonize

const val MEDIA_ITEM_VERTICAL_HEIGHT = 200

@Composable
fun MediaItemVertical(
    title: String,
    imageUrl: String?,
    blurImage: Boolean,
    modifier: Modifier = Modifier,
    subtitle: @Composable (() -> Unit)? = null,
    status: MediaListStatus?,
    minLines: Int = 1,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    val statusStat = remember(status) { status?.asStat() }
    MediaItemVertical(
        title = title,
        imageUrl = imageUrl,
        blurImage = blurImage,
        modifier = modifier,
        subtitle = subtitle,
        badgeContent = status?.let {
            {
                Icon(
                    painter = painterResource(status.icon()),
                    contentDescription = status.localized(),
                    modifier = Modifier.size(20.dp),
                    tint = statusStat?.onPrimaryColor()
                        ?.harmonize(MaterialTheme.colorScheme.primary)
                        ?: LocalContentColor.current
                )
            }
        },
        badgeBackgroundColor = statusStat?.primaryColor()
            ?.harmonize(MaterialTheme.colorScheme.primary)
            ?: MaterialTheme.colorScheme.secondaryContainer,
        minLines = minLines,
        onClick = onClick,
        onLongClick = onLongClick,
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MediaItemVertical(
    title: String,
    imageUrl: String?,
    blurImage: Boolean,
    modifier: Modifier = Modifier,
    subtitle: @Composable (() -> Unit)? = null,
    badgeContent: @Composable (RowScope.() -> Unit)? = null,
    badgeBackgroundColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    minLines: Int = 1,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    ListItem(
        onClick = onClick,
        modifier = modifier
            .sizeIn(
                maxWidth = MEDIA_POSTER_SMALL_WIDTH.dp,
                minHeight = MEDIA_ITEM_VERTICAL_HEIGHT.dp
            )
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
        supportingContent = subtitle,
        contentPadding = PaddingValues(8.dp)
    ) {
        Column {
            val posterSizeModifier = Modifier
                .size(
                    width = MEDIA_POSTER_SMALL_WIDTH.dp,
                    height = MEDIA_POSTER_SMALL_HEIGHT.dp
                )
            Box(
                modifier = posterSizeModifier
            ) {
                MediaPoster(
                    url = imageUrl,
                    enableBlur = blurImage,
                    showShadow = false,
                    modifier = posterSizeModifier
                )
                if (badgeContent != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .clip(RoundedCornerShape(topEnd = 16.dp, bottomStart = 8.dp))
                            .background(badgeBackgroundColor)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = badgeContent
                    )
                }
            }

            Text(
                text = title,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 2.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
                minLines = minLines
            )
        }
    }
}

@Composable
fun MediaItemVerticalPlaceholder(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .size(
                width = (MEDIA_POSTER_SMALL_WIDTH + 8).dp,
                height = MEDIA_ITEM_VERTICAL_HEIGHT.dp
            )
            .padding(end = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(
                    width = MEDIA_POSTER_SMALL_WIDTH.dp,
                    height = MEDIA_POSTER_SMALL_HEIGHT.dp
                )
                .background(
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(8.dp)
                )
        )

        Text(
            text = "This is a placeholder",
            modifier = Modifier
                .padding(top = 8.dp)
                .defaultPlaceholder(visible = true),
            fontSize = 15.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2
        )
    }
}

@Preview
@Composable
private fun MediaItemVerticalPreview() {
    AniHyouTheme {
        Surface {
            MediaItemVertical(
                title = "This is a very large anime title that should serve as a preview example",
                imageUrl = null,
                blurImage = false,
                subtitle = {
                    SmallScoreIndicator(score = 83)
                },
                status = MediaListStatus.COMPLETED,
                onClick = {}
            )
        }
    }
}