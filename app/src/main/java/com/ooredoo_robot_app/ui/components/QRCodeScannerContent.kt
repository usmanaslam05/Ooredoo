package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.Paper
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * "Scan to continue on your phone" sheet content.
 * [category] and [title] are dynamic, the texts below the QR code are fixed.
 * [qrCode] is drawn inside the white card, so pass your QR image there.
 */
@Composable
fun QRCodeScanner(
    category: String,
    title: String,
    modifier: Modifier = Modifier,
    onCloseClick: () -> Unit = {},
    qrCode: @Composable () -> Unit = {
        // FIXME: replace this placeholder with the real QR code image
        Box(modifier = Modifier.size(400.dp).background(Ink))
    }
) {
    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(bottom = 48.dp)
    ) {
        val (categoryRef, titleRef, closeRef, qrCardRef, scanTextRef, stepsRef) = createRefs()

        /* Header (dynamic) */
        Text(
            text = category.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = BrandRed,
            modifier = Modifier.constrainAs(categoryRef) {
                top.linkTo(parent.top, margin = 40.dp)
                start.linkTo(parent.start, margin = 48.dp)
            }
        )

        Text(
            text = title,
            style = MaterialTheme.typography.displayMedium,
            color = Ink,
            modifier = Modifier.constrainAs(titleRef) {
                top.linkTo(categoryRef.bottom, margin = 4.dp)
                start.linkTo(categoryRef.start)
            }
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(84.dp)
                .clip(RoundShape)
                .background(Paper)
                .clickable(onClick = onCloseClick)
                .constrainAs(closeRef) {
                    top.linkTo(parent.top, margin = 40.dp)
                    end.linkTo(parent.end, margin = 48.dp)
                }
        ) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_close), tint = Ink, modifier = Modifier.size(32.dp))
        }

        /* QR card */
        val cardShape = RoundedCornerShape(36.dp)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .shadow(16.dp, cardShape, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.08f))
                .clip(cardShape)
                .background(Color.White)
                .border(1.dp, LineLight, cardShape)
                .padding(28.dp)
                .constrainAs(qrCardRef) {
                    top.linkTo(titleRef.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        ) {
            qrCode()
        }

        /* Fixed texts */
        Text(
            text = stringResource(R.string.qr_scan_to_continue),
            style = MaterialTheme.typography.headlineMedium,
            color = Ink,
            modifier = Modifier.constrainAs(scanTextRef) {
                top.linkTo(qrCardRef.bottom, margin = 28.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.constrainAs(stepsRef) {
                top.linkTo(scanTextRef.bottom, margin = 24.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(parent.bottom)
            }
        ) {
            ScanStep(number = "1", text = stringResource(R.string.qr_step_open_camera))
            ScanStep(number = "2", text = stringResource(R.string.qr_step_point))
            ScanStep(number = "3", text = stringResource(R.string.qr_step_finish))
        }
    }
}

/** Small red number circle followed by a step text. */
@Composable
private fun ScanStep(number: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundShape)
                .background(BrandRedTint)
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelLarge,
                color = BrandRed
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = Ink
        )
    }
}

@Preview(
    showBackground = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun QRCodeScannerPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        QRCodeScanner(
            category = "Prepaid plans",
            title = "Buy Qatarna+ Pro"
        )
    }
}
