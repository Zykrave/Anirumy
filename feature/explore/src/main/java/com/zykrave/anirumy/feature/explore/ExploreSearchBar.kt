package com.zykrave.anirumy.feature.explore
import com.zykrave.anirumy.core.resources.R

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zykrave.anirumy.core.model.SearchType
import com.zykrave.anirumy.core.network.type.MediaSort
import com.zykrave.anirumy.core.ui.common.LocalNavActionManager
import com.zykrave.anirumy.core.ui.common.navigation.Route
import com.zykrave.anirumy.core.ui.theme.AniHyouTheme
import com.zykrave.anirumy.feature.explore.search.SearchContentView
import com.zykrave.anirumy.feature.explore.search.SearchEvent
import com.zykrave.anirumy.feature.explore.search.SearchUiState
import com.zykrave.anirumy.feature.explore.search.SearchViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ExploreSearchBar(
    isLoggedIn: Boolean,
) {
    val viewModel: SearchViewModel = koinViewModel {
        parametersOf(Route.Search(), isLoggedIn)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExploreSearchBarContent(
        uiState = uiState,
        event = viewModel,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExploreSearchBarContent(
    uiState: SearchUiState,
    event: SearchEvent?,
) {
    val navActionManager = LocalNavActionManager.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val performSearch = remember { mutableStateOf(false) }
    val searchBarState = rememberSearchBarState()
    val isSearchExpanded by remember {
        derivedStateOf {
            searchBarState.currentValue == SearchBarValue.Expanded
        }
    }
    val textFieldState = rememberTextFieldState()
    val scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
    val appBarWithSearchColors =
        SearchBarDefaults.appBarWithSearchColors(
            appBarContainerColor = Color.Transparent,
            searchBarColors = SearchBarDefaults.colors(
                containerColor = Color.Transparent
            )
        )

    LaunchedEffect(isSearchExpanded) {
        if (!isSearchExpanded) {
            textFieldState.clearText()
        }
    }

    val inputField =
        @Composable {
            SearchBarDefaults.InputField(
                textFieldState = textFieldState,
                searchBarState = searchBarState,
                colors = appBarWithSearchColors.searchBarColors.inputFieldColors,
                onSearch = {
                    performSearch.value = true
                    keyboardController?.hide()
                },
                placeholder = {
                    Text(
                        text = stringResource(R.string.anime_manga_and_more),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                },
                leadingIcon = {
                    if (isSearchExpanded) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    textFieldState.clearText()
                                    searchBarState.animateToCollapsed()
                                }
                            },
                            shapes = IconButtonDefaults.shapes()
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.arrow_back_24),
                                contentDescription = stringResource(R.string.action_back),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.search_24),
                            contentDescription = stringResource(R.string.search),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                trailingIcon = {
                    if (isSearchExpanded && textFieldState.text.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                textFieldState.clearText()
                                performSearch.value = true
                            },
                            shapes = IconButtonDefaults.shapes()
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.close_24),
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            AppBarWithSearch(
                modifier = Modifier.fillMaxWidth(),
                scrollBehavior = scrollBehavior,
                state = searchBarState,
                colors = appBarWithSearchColors,
                windowInsets = WindowInsets(0),
                inputField = inputField,
            )
        }
        ExpandedFullScreenSearchBar(
            state = searchBarState,
            inputField = inputField,
            modifier = Modifier.fillMaxWidth()
        ) {
            SearchContentView(
                textFieldState = textFieldState,
                performSearch = performSearch,
                initialGenre = null,
                initialTag = null,
                uiState = uiState,
                event = event,
            )
        }
    }
}

@Preview
@Composable
fun ExploreSearchBarPreview() {
    AniHyouTheme {
        Surface {
            ExploreSearchBarContent(
                uiState = SearchUiState(
                    searchType = SearchType.ANIME,
                    mediaSort = MediaSort.SEARCH_MATCH,
                    isLoggedIn = false,
                ),
                event = null,
            )
        }
    }
}
