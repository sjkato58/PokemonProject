package com.mtfuji.sakura.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.mtfuji.sakura.R
import com.mtfuji.sakura.feature.home.ui.HomeRoute
import com.mtfuji.sakura.feature.search.ui.SearchRoute

/** The tabs of the bottom navigation bar, in display order. */
enum class TopLevelDestination(
    val route: Any,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
) {
    HOME(HomeRoute, R.string.tab_home, R.drawable.ic_home),
    SEARCH(SearchRoute, R.string.tab_search, R.drawable.ic_search),
}
