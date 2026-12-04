package com.example.mobileapplicationdevelopment.ui.navigation

/**
 * Contract for navigation destinations in the Game Assistant app.
 */
interface NavigationDestination {
    val route: String
    val title: String
}

object GamesDestination : NavigationDestination {
    override val route = "games"
    override val title = "Игры"
}

object GameDetailDestination : NavigationDestination {
    override val route = "game_detail"
    override val title = "Об игре"
    const val GAME_ID_ARG = "gameId"
    val routeWithArgs = "$route/{$GAME_ID_ARG}"
}

object DealsDestination : NavigationDestination {
    override val route = "deals"
    override val title = "Скидки"
    const val QUERY_ARG = "query"
    val routeWithArgs = "$route?$QUERY_ARG={$QUERY_ARG}"

    fun createRoute(query: String? = null): String =
        if (query.isNullOrBlank()) route else "$route?$QUERY_ARG=$query"
}

object FeedDestination : NavigationDestination {
    override val route = "feed"
    override val title = "Лента"
}
