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
    location: MapLocation = MapLocation()
) {
    val preview = destinations.firstOrNull { it.id == state.previewId }
    val stops = state.route.mapNotNull { id -> destinations.firstOrNull { it.id == id } }
    val showPanel = preview == null && !state.showRecommended && state.isRoutePanelVisible && stops.isNotEmpty()
    val showTourCards = preview == null && !showPanel && !state.showRecommended

    ConstraintLayout(modifier = modifier.fillMaxSize()) {
        val (mapRef, tourRef, overlayRef) = createRefs()

        val mainModifier = Modifier.constrainAs(mapRef) {
            top.linkTo(parent.top)
            bottom.linkTo(if (showTourCards) tourRef.top else parent.bottom, margin = if (showTourCards) 24.dp else 0.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
            height = Dimension.fillToConstraints
        }

        if (state.showList) {
            DestinationListPanel(
                destinations = destinations,
                route = state.route,
                onDestinationClick = onDestinationClick,
                onMapClick = { onListToggle(false) },
                modifier = mainModifier
            )
        } else {
            BoothMap(
                destinations = destinations,
                previewId = state.previewId,
                route = state.route,
                onDestinationClick = onDestinationClick,
                onListClick = { onListToggle(true) },
                modifier = mainModifier,
                location = location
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
                    footer = if (stops.isEmpty()) null else ({ routePanel(Modifier) })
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
