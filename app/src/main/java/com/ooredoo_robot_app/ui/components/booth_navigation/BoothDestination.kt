package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import com.ooredoo_robot_app.R

/** Size of img_booth_map, all the map points below are pixels of that image. */
const val BoothMapWidth = 1024f
const val BoothMapHeight = 1006f

@Immutable
data class BoothDestination(
    val id: String,
    /** Name in the socket events and on the robot's map, the same in every screen language. */
    val robotName: String,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val categoryRes: Int?,
    /** Outline of the block on the map: tap area and red highlight. */
    val outline: List<Offset>,
    /** Where the stop number is drawn and where the dashed line connects. */
    val badge: Offset,
    /** The map image has no block for it, so the app draws the outline itself. */
    val isDrawn: Boolean = false,
    /** Approved picture for the details drawer, none supplied yet. */
    @DrawableRes val artworkRes: Int? = null,
    /** Approved public page, shown as a QR code in the details drawer; none supplied yet. */
    val detailsUrl: String? = null
)

/**
 * FIXME: placeholder catalogue taken from the v3 mock-ups, in list view order (also the full tour order).
 * The four startup stations are stand-ins: Ooredoo has to supply their names, texts and positions.
 */
object BoothCatalog {
    val destinations = listOf(
        BoothDestination(
            "gpu_bar", "GPU Bar", R.string.booth_gpu_name, R.string.booth_gpu_description, R.string.booth_category_b2b,
            outline(48, 450, 160, 377, 356, 490, 357, 520, 244, 607, 50, 481), Offset(296f, 502f)
        ),
        BoothDestination(
            "sovereign_ai", "Sovereign AI Cloud", R.string.booth_sovereign_name, R.string.booth_sovereign_description, R.string.booth_category_digital,
            outline(200, 348, 290, 290, 485, 381, 485, 412, 392, 486, 201, 378), Offset(436f, 384f)
        ),
        BoothDestination(
            "edge_ai", "Edge AI Vision", R.string.booth_edge_name, R.string.booth_edge_description, null,
            outline(330, 267, 416, 214, 592, 297, 592, 327, 514, 387, 330, 298), Offset(542f, 302f)
        ),
        BoothDestination(
            "flow_cpaas", "Flow CPaaS", R.string.booth_flow_name, R.string.booth_flow_description, null,
            outline(426, 704, 540, 601, 827, 771, 826, 802, 724, 939, 427, 735), Offset(764f, 778f)
        ),
        BoothDestination(
            "quantum_safe", "Quantum-Safe Showcase", R.string.booth_quantum_name, R.string.booth_quantum_description, R.string.booth_category_b2b,
            outline(568, 563, 668, 471, 933, 616, 932, 646, 850, 754, 568, 594), Offset(878f, 622f)
        ),
        BoothDestination(
            "qatar_industries", "Qatar Industries", R.string.booth_industries_name, R.string.booth_industries_description, R.string.booth_category_b2b,
            outline(685, 443, 762, 363, 1020, 494, 1019, 523, 952, 607, 684, 473), Offset(958f, 505f)
        ),
        startup(1, R.string.booth_startup1_name, 80, 620),
        startup(2, R.string.booth_startup2_name, 170, 678),
        startup(3, R.string.booth_startup3_name, 260, 736),
        startup(4, R.string.booth_startup4_name, 350, 794)
    )

    val ids = destinations.map { it.id }

    fun find(id: String?) = destinations.firstOrNull { it.id == id }

    fun findByName(robotName: String) = destinations.firstOrNull { it.robotName.equals(robotName, ignoreCase = true) }

    /** FIXME: placeholder, Ooredoo has to say which booths are recommended. */
    val recommendedIds = listOf("sovereign_ai", "quantum_safe", "gpu_bar")

    val recommended get() = recommendedIds.mapNotNull(::find)

    private fun outline(vararg xy: Int) = xy.toList().chunked(2) { (x, y) -> Offset(x.toFloat(), y.toFloat()) }
}

/** FIXME: a startup station with its centre at ([x], [y]) of the map image. */
private fun startup(number: Int, @StringRes nameRes: Int, x: Int, y: Int) = BoothDestination(
    id = "startup_$number",
    robotName = "Startup Station $number",
    nameRes = nameRes,
    descriptionRes = R.string.booth_startup_description,
    categoryRes = null,
    outline = listOf(
        Offset(x + 6f, y + 44f), Offset(x + 66f, y.toFloat()),
        Offset(x - 6f, y - 44f), Offset(x - 66f, y.toFloat())
    ),
    badge = Offset(x.toFloat(), y.toFloat()),
    isDrawn = true
)
