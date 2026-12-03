package eu.kanade.tachiyomi.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEffect
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.LocalSearchOpen
import eu.kanade.presentation.util.rememberAnimatedVectorPainter
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.ui.browse.BrowseShowExtensionsEvent
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoryTab
import eu.kanade.tachiyomi.ui.library.LibraryTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import mihon.core.navigation.DownloadQueueRoute
import mihon.core.navigation.GlobalSearchRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.MoreRoute
import mihon.core.navigation.NavigatorDisplay
import mihon.core.navigation.rememberNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.Search
import mihon.presentation.core.util.isTabletUi
import soup.compose.material.motion.animation.materialFadeThroughIn
import soup.compose.material.motion.animation.materialFadeThroughOut
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.LocalFloatingBarHeight
import tachiyomi.presentation.core.components.material.OneUiPillSwitch
import tachiyomi.presentation.core.components.material.OneUiRoundButton
import tachiyomi.presentation.core.components.material.OneUiSearchBar
import tachiyomi.presentation.core.components.material.OneUiTab
import tachiyomi.presentation.core.components.material.OneUiTabBar
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource

@Serializable
sealed interface TopLevelRoute : NavKey {

    val reselectEventKey: String
        get() = "TabReselectEvent:$this"

    @Composable
    fun options(isSelected: Boolean): TabOptions

    @Serializable
    data object Library : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.animated_library)
            return TabOptions(
                title = stringResource(MR.strings.label_library),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }
    }

    @Serializable
    data object Updates : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.animated_updates)
            return TabOptions(
                title = stringResource(MR.strings.label_recent_updates),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }
    }

    @Serializable
    data object History : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.animated_history)
            return TabOptions(
                title = stringResource(MR.strings.label_recent_manga),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }
    }

    @Serializable
    data object Browse : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val enter = AnimatedImageVector.animatedVectorResource(R.drawable.animated_browse_enter)
            val exit = AnimatedImageVector.animatedVectorResource(R.drawable.animated_browse_exit)
            return TabOptions(
                title = stringResource(MR.strings.browse),
                icon = rememberAnimatedVectorPainter(enter, exit, isSelected),
            )
        }
    }
}

@Composable
fun HomeScreen() {
    val tabNavigator = rememberNavigator(TopLevelRoute.Library)
    val navigator = LocalNavigator.current
    val resultEventBus = LocalResultEventBus.current
    val tabletUi = isTabletUi()
    val currentRoute = tabNavigator.current
    val selectedBarTab = HomeBarTab.entries.first { currentRoute in it.routes }

    // Recents reopens on the page it was left on.
    var recentsPage by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(currentRoute) {
        HomeBarTab.Recents.routes.indexOf(currentRoute).takeIf { it >= 0 }?.let { recentsPage = it }
    }

    var bottomBarVisible by remember { mutableStateOf(true) }
    ResultEffect<ShowBottomNavEvent> { bottomBarVisible = it.visible }

    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    // Library, Updates and History filter as you type; Browse searches every source once the query is sent.
    val filtersAsYouType = currentRoute != TopLevelRoute.Browse
    fun changeSearchQuery(query: String) {
        searchQuery = query
        // Read now, not at composition: a tab event can switch tabs and type in one go.
        if (tabNavigator.current != TopLevelRoute.Browse) {
            resultEventBus.sendResult(HomeSearchEvent(query.ifEmpty { null }))
        }
    }
    fun closeSearch() {
        if (!searchOpen) return
        changeSearchQuery("")
        searchOpen = false
    }

    // Before leaving a tab, so the query it filters by doesn't stay on with no field showing it.
    fun showTab(route: TopLevelRoute) {
        closeSearch()
        tabNavigator.replaceAll(route)
    }
    fun selectBarTab(tab: HomeBarTab) {
        if (tab == selectedBarTab) {
            resultEventBus.sendResult(resultKey = (currentRoute as TopLevelRoute).reselectEventKey, result = Unit)
        } else {
            showTab(if (tab == HomeBarTab.Recents) tab.routes[recentsPage] else tab.routes.first())
        }
    }
    BackHandler(enabled = searchOpen, onBack = ::closeSearch)

    val floatingBarHeight by animateDpAsState(
        targetValue = if (bottomBarVisible && !searchOpen) FloatingBarHeight else 0.dp,
        label = "floatingBarHeight",
    )

    NavigationSuiteScaffold(
        navigationSuiteType = if (tabletUi) NavigationSuiteType.NavigationRail else NavigationSuiteType.None,
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationRailContainerColor = MaterialTheme.colorScheme
                .surfaceColorAtElevation(3.dp),
        ),
        navigationItemVerticalArrangement = Arrangement.Center,
        navigationItems = {
            HomeBarTab.entries.fastForEach { tab ->
                val options = tab.options(isSelected = tab == selectedBarTab)
                NavigationSuiteItem(
                    navigationSuiteType = NavigationSuiteType.NavigationRail,
                    selected = tab == selectedBarTab,
                    onClick = { selectBarTab(tab) },
                    icon = { Icon(painter = options.icon, contentDescription = options.title) },
                    label = {
                        Text(
                            text = options.title,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    badge = tabBadge(tab.routes.first()),
                )
            }
        },
    ) {
        Box(Modifier.fillMaxSize()) {
            val tabStateHolder = rememberSaveableStateHolder()
            CompositionLocalProvider(
                LocalFloatingBarHeight provides floatingBarHeight,
                LocalSearchOpen provides searchOpen,
            ) {
                NavigatorDisplay(
                    navigator = tabNavigator,
                    entryDecorators = listOf(
                        remember(tabStateHolder) {
                            NavEntryDecorator { entry ->
                                tabStateHolder.SaveableStateProvider(entry.contentKey) { entry.Content() }
                            }
                        },
                    ),
                    transitionSpec = { spec },
                    popTransitionSpec = { spec },
                    predictivePopTransitionSpec = { spec },
                    entryProvider = entryProvider {
                        entry<TopLevelRoute.Library> {
                            LibraryTab()
                        }

                        entry<TopLevelRoute.Updates> {
                            UpdatesTab()
                        }

                        entry<TopLevelRoute.History> {
                            HistoryTab()
                        }

                        entry<TopLevelRoute.Browse> {
                            BrowseTab()
                        }
                    },
                )
            }

            val searchButton: @Composable () -> Unit = {
                OneUiRoundButton(
                    icon = MaterialSymbols.Rounded.Search,
                    contentDescription = stringResource(MR.strings.action_search),
                    onClick = { searchOpen = true },
                )
            }
            AnimatedVisibility(
                visible = bottomBarVisible,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                when {
                    searchOpen -> OneUiSearchBar(
                        value = searchQuery,
                        onValueChange = ::changeSearchQuery,
                        placeholder = if (filtersAsYouType) {
                            stringResource(MR.strings.action_search_hint)
                        } else {
                            stringResource(MR.strings.action_global_search_hint)
                        },
                        onSearch = { query ->
                            if (!filtersAsYouType && query.isNotBlank()) {
                                closeSearch()
                                navigator.push(GlobalSearchRoute(query))
                            }
                        },
                        onClose = ::closeSearch,
                    )
                    // The rail holds the tabs; the search button floats on its own.
                    tabletUi -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                            .padding(end = 20.dp, bottom = 8.dp),
                        contentAlignment = Alignment.BottomEnd,
                    ) {
                        searchButton()
                    }
                    else -> OneUiTabBar(
                        tabs = HomeBarTab.entries.map { tab ->
                            OneUiTab(
                                title = tab.options(isSelected = false).title,
                                icon = { selected -> tab.options(selected).icon },
                                badge = tabBadge(tab.routes.first()),
                            )
                        },
                        selectedIndex = selectedBarTab.ordinal,
                        onSelect = { selectBarTab(HomeBarTab.entries[it]) },
                        button = searchButton,
                    )
                }
            }
        }
    }

    ResultEffect<TabEvent> {
        when (it) {
            is TabEvent.Library -> {
                showTab(TopLevelRoute.Library)
                if (it.query != null) {
                    searchOpen = true
                    changeSearchQuery(it.query)
                }
                if (it.mangaIdToOpen != null) navigator.push(MangaRoute(it.mangaIdToOpen))
            }
            TabEvent.Updates -> showTab(TopLevelRoute.Updates)
            TabEvent.History -> showTab(TopLevelRoute.History)
            is TabEvent.Browse -> {
                showTab(TopLevelRoute.Browse)
                if (it.toExtensions) resultEventBus.sendResult(BrowseShowExtensionsEvent)
            }
            is TabEvent.More -> navigator.push(if (it.toDownloads) DownloadQueueRoute else MoreRoute)
        }
    }
}

/**
 * Updates | History switch at the top of Recents, which holds both pages. Shows in place of their title.
 */
@Composable
fun RecentsSwitch(current: TopLevelRoute) {
    val resultEventBus = LocalResultEventBus.current
    val pages = listOf(
        TopLevelRoute.Updates to TabEvent.Updates,
        TopLevelRoute.History to TabEvent.History,
    )
    OneUiPillSwitch(
        labels = listOf(stringResource(MR.strings.label_recent_updates), stringResource(MR.strings.label_recent_manga)),
        selectedIndex = pages.indexOfFirst { it.first == current },
        onSelect = { resultEventBus.sendResult(pages[it].second) },
    )
}

/** Opens More: in the ⋮ menu when [actions] has one, else as a ⋮ button of its own. */
@Composable
fun withMoreAction(actions: List<AppBar.AppBarAction>): List<AppBar.AppBarAction> {
    val navigator = LocalNavigator.current
    val title = stringResource(MR.strings.label_more)
    val openMore = { navigator.push(MoreRoute) }
    val moreAction = if (actions.any { it is AppBar.OverflowAction }) {
        AppBar.OverflowAction(title = title, onClick = openMore)
    } else {
        AppBar.Action(title = title, icon = MaterialSymbols.Rounded.MoreVert, onClick = openMore)
    }
    return actions + moreAction
}

/** The bar's tabs. Recents holds Updates and History, switched at its top. */
private enum class HomeBarTab(val routes: List<TopLevelRoute>) {
    Library(listOf(TopLevelRoute.Library)),
    Recents(listOf(TopLevelRoute.Updates, TopLevelRoute.History)),
    Browse(listOf(TopLevelRoute.Browse)),
}

@Composable
private fun HomeBarTab.options(isSelected: Boolean): TabOptions {
    if (this != HomeBarTab.Recents) return routes.single().options(isSelected)
    val image = AnimatedImageVector.animatedVectorResource(R.drawable.animated_history)
    return TabOptions(
        title = stringResource(MR.strings.label_recents),
        icon = rememberAnimatedVectorPainter(image, isSelected),
    )
}

/** Room the floating tab bar takes at the bottom: the 56 dp bar and the 8 dp under it. */
private val FloatingBarHeight = 64.dp

@Composable
private fun tabBadge(tab: TopLevelRoute): (@Composable () -> Unit)? {
    val context = LocalContext.current
    val count by produceState(initialValue = 0, tab) {
        val graph = context.appGraph
        when (tab) {
            is TopLevelRoute.Updates -> {
                combine(
                    graph.libraryPreferences.newShowUpdatesCount.changes(),
                    graph.libraryPreferences.newUpdatesCount.changes(),
                ) { show, count ->
                    if (show) count else 0
                }
                    .collectLatest { value = it }
            }

            is TopLevelRoute.Browse -> {
                graph.sourcePreferences.extensionUpdatesCount.changes()
                    .collectLatest { value = it }
            }

            else -> value = 0
        }
    }
    if (count <= 0) return null
    return {
        Badge {
            val desc = when (tab) {
                is TopLevelRoute.Updates -> pluralStringResource(
                    MR.plurals.notification_chapters_generic,
                    count = count,
                    count,
                )

                is TopLevelRoute.Browse -> pluralStringResource(
                    MR.plurals.update_check_notification_ext_updates,
                    count = count,
                    count,
                )

                else -> null
            }
            Text(
                text = count.toString(),
                modifier = Modifier.semantics {
                    if (desc != null) contentDescription = desc
                },
            )
        }
    }
}

/** The query typed in Home's search field, for the tab showing. Null when the field is empty or closed. */
data class HomeSearchEvent(val query: String?)

sealed interface TabEvent {
    data class Library(val mangaIdToOpen: Long? = null, val query: String? = null) : TabEvent
    data object Updates : TabEvent
    data object History : TabEvent
    data class Browse(val toExtensions: Boolean = false) : TabEvent
    data class More(val toDownloads: Boolean) : TabEvent
}

@Suppress("ConstPropertyName")
private const val TabFadeDuration = 200

data class ShowBottomNavEvent(val visible: Boolean)

data class TabOptions(
    val title: String,
    val icon: Painter,
)

private val spec = materialFadeThroughIn(
    initialScale = 1f,
    durationMillis = TabFadeDuration,
) togetherWith materialFadeThroughOut(durationMillis = TabFadeDuration)
