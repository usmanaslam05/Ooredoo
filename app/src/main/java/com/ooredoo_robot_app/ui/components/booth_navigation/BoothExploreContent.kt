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
    hereId: String? = null,
    recommended: List<BoothDestination> = BoothCatalog.recommended,
    recommendationReasons: Map<String, String> = emptyMap(),
    onZoomClick: (zoomIn: Boolean) -> Unit = {},
    onEndGuidance: (() -> Unit)? = null
) {
    val preview = destinations.firstOrNull { it.id == state.previewId }
    val stops = state.route.mapNotNull { id -> destinations.firstOrNull { it.id == id } }
    // without a recommendation the screen stays as it is, a dialog says so
    val showRecommended = state.showRecommended && recommended.isNotEmpty()
    val showPanel = preview == null && !showRecommended && state.isRoutePanelVisible && stops.isNotEmpty()
    val showTourCards = preview == null && !showPanel && !showRecommended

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
                onZoomClick = onZoomClick,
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
                    compact = preview != null || showRecommended,
                    onStartClick = onStartNavigation,
                    onRemoveStop = onRemoveClick,
                    onCloseClick = onCloseRoutePanel,
                    modifier = panelModifier,
                    // the list is the quickest way to pick another one
                    onAddStopClick = { onListToggle(true) },
                    onEndGuidance = onEndGuidance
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
            } else if (showRecommended) {
                RecommendedTourPanel(
                    destinations = recommended,
                    reasons = recommendationReasons,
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
