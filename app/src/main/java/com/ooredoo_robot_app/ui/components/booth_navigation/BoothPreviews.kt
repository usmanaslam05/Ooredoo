package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme

/* Previews of the middle section at its size on the 1080 x 1920 kiosk, one per state of the flow. */

@Composable
private fun ExplorePreview(state: BoothRouteState) {
    Ooredoo_Robot_AppTheme {
        BoothExploreContent(
            state = state,
            destinations = BoothCatalog.destinations,
            onDestinationClick = {},
            onListToggle = {},
            onAddClick = {},
            onRemoveClick = {},
            onDetailsClick = {},
            onClosePreview = {},
            onCloseRoutePanel = {},
            onStartNavigation = {},
            onFullTourClick = {},
            onRecommendedClick = {},
            modifier = Modifier.padding(horizontal = 76.dp)
        )
    }
}

@Preview(name = "1 Map", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun MapPreview() = ExplorePreview(BoothRouteState())

@Preview(name = "2 Destination preview", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun DestinationPreview() = ExplorePreview(BoothRouteState().preview("sovereign_ai"))

@Preview(name = "3 One stop selected", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun OneStopPreview() = ExplorePreview(BoothRouteState().addToRoute("sovereign_ai"))

@Preview(name = "4 Added destination preview", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun AddedPreview() = ExplorePreview(BoothRouteState().addToRoute("sovereign_ai").preview("sovereign_ai"))

@Preview(name = "6 Preview with one stop", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun PreviewWithStops() =
    ExplorePreview(BoothRouteState().addToRoute("sovereign_ai").preview("quantum_safe"))

@Preview(name = "7 Four stops selected", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun FourStopsPreview() = ExplorePreview(
    listOf("sovereign_ai", "quantum_safe", "gpu_bar", "qatar_industries")
        .fold(BoothRouteState()) { state, id -> state.addToRoute(id) }
)

@Preview(name = "5 Ready to follow", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun ReadyPreview() {
    Ooredoo_Robot_AppTheme {
        ReadyToFollowContent(
            stops = BoothCatalog.destinations.take(1),
            speed = 1f,
            videoUrl = null,
            onMove = { _, _ -> },
            onSpeedChange = {},
            onStartClick = {},
            modifier = Modifier.padding(horizontal = 76.dp)
        )
    }
}

@Preview(name = "8 List view", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun ListViewPreview() =
    ExplorePreview(BoothRouteState(showList = true, route = listOf("sovereign_ai")))

@Preview(name = "9 Recommended tour", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun RecommendedTourPreview() = ExplorePreview(BoothRouteState().openRecommended())

@Preview(name = "Ready to follow, four stops", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun ReadyFourStopsPreview() {
    Ooredoo_Robot_AppTheme {
        ReadyToFollowContent(
            stops = BoothCatalog.destinations.take(4),
            speed = 1.5f,
            videoUrl = null,
            onMove = { _, _ -> },
            onSpeedChange = {},
            onStartClick = {},
            modifier = Modifier.padding(horizontal = 76.dp)
        )
    }
}

@Preview(name = "Safety tips", widthDp = 928, showBackground = true)
@Composable
private fun SafetyTipsPreview() {
    Ooredoo_Robot_AppTheme { SafetyTipsRow() }
}

@Preview(name = "Tour option cards", widthDp = 928, showBackground = true)
@Composable
private fun TourOptionsPreview() {
    Ooredoo_Robot_AppTheme { TourOptionCards(onFullTourClick = {}, onRecommendedClick = {}) }
}

@Preview(name = "Arabic: map", locale = "ar", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun ArabicMapPreview() = ExplorePreview(BoothRouteState().addToRoute("sovereign_ai"))

@Preview(name = "Arabic: list", locale = "ar", widthDp = 1080, heightDp = 1140, showBackground = true)
@Composable
private fun ArabicListPreview() = ExplorePreview(BoothRouteState(showList = true))
