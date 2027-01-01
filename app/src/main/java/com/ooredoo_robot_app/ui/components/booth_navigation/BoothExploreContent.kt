package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension

/** Middle of "Explore our booth": map or list, plus whatever sits over or under it. */
@Composable
fun BoothExploreContent(
    state: BoothRouteState,
    destinations: List<BoothDestination>,
    onDestinationClick: (String) -> Unit,
    onListToggle: (Boolean) -> Unit,
    onAddClick: (String) -> Unit,
    onRemoveClick: (String) -> Unit,
    onDetailsClick: (String) -> Unit,
    onClosePreview: () -> Unit,
    onCloseRoutePanel: () -> Unit,
    onStartNavigation: () -> Unit,
    onFullTourClick: () -> Unit,
    onRecommendedClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCloseRecommended: () -> Unit = {},
    onStartRecommended: () -> Unit = {},
    location: MapLocation = MapLocation(),
    visitedIds: List<String> = emptyList(),
    blockedId: String? = null,
    hereId: String? = null
) {
    val preview = destinations.firstOrNull { it.id == state.previewId }
    val stops = state.route.mapNotNull { id -> destinations.firstOrNull { it.id == id } }
    val showPanel = preview == null && !state.showRecommended && state.isRoutePanelVisible && stops.isNotEmpty()
    val showTourCards = preview == null && !showPanel && !state.showRecommended

    val mapImages = rememberBoothMapImages()
    val showList = state.showList || mapImages == null

    ConstraintLayout(modifier = modifier.fillMaxSize()) {
        val (mapRef, tourRef, overlayRef) = createRefs()

        val mainModifier = Modifier.constrainAs(mapRef) {
            top.linkTo(parent.top)
            when {
                showTourCards -> bottom.linkTo(tourRef.top, margin = 24.dp)
                // the list ends above the panel, so its last rows can be reached; the map lies under it
                showList -> bottom.linkTo(overlayRef.top, margin = 24.dp)
                else -> bottom.linkTo(parent.bottom)
            }
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
            height = Dimension.fillToConstraints
        }

        if (showList) {
            DestinationListPanel(
                destinations = destinations,
                route = state.route,
                onDestinationClick = onDestinationClick,
                onMapClick = if (mapImages == null) null else ({ onListToggle(false) }),
                modifier = mainModifier
            )
        } else {
            BoothMap(
                images = requireNotNull(mapImages),
                destinations = destinations,
                previewId = state.previewId,
                route = state.route,
                onDestinationClick = onDestinationClick,
                onListClick = { onListToggle(true) },
                modifier = mainModifier,
                location = location,
                highlightedIds = state.highlightedIds,
                visitedIds = visitedIds,
                blockedId = blockedId
            )
        }

        if (showTourCards) {
            TourOptionCards(
                onFullTourClick = onFullTourClick,
                onRecommendedClick = onRecommendedClick,
                modifier = Modifier.constrainAs(tourRef) {
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
            )
        } else {
            val overlayModifier = Modifier.constrainAs(overlayRef) {
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
            val routePanel: @Composable (Modifier) -> Unit = { panelModifier ->
                RouteSummaryPanel(
                    stops = stops,
                    compact = preview != null || state.showRecommended,
                    onStartClick = onStartNavigation,
                    onRemoveStop = onRemoveClick,
                    onCloseClick = onCloseRoutePanel,
                    modifier = panelModifier
                )
            }
            if (preview != null) {
                DestinationPreviewCard(
                    destination = preview,
                    isAdded = preview.id in state.route,
                    onAddClick = { onAddClick(preview.id) },
                    onRemoveClick = { onRemoveClick(preview.id) },
                    onDetailsClick = { onDetailsClick(preview.id) },
                    onCloseClick = onClosePreview,
                    modifier = overlayModifier,
                    footer = if (stops.isEmpty()) null else ({ routePanel(Modifier) }),
                    isHere = preview.id == hereId
                )
            } else if (state.showRecommended) {
                RecommendedTourPanel(
                    destinations = BoothCatalog.recommended,
                    route = state.route,
                    onAddClick = onAddClick,
                    onRemoveClick = onRemoveClick,
                    onStartClick = onStartRecommended,
                    onCloseClick = onCloseRecommended,
                    modifier = overlayModifier,
                    footer = if (stops.isEmpty()) null else ({ routePanel(Modifier) })
                )
            } else {
                routePanel(overlayModifier)
            }
        }
    }
}
