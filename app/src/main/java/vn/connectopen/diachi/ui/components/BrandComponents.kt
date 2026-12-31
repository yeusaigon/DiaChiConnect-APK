package vn.connectopen.diachi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import vn.connectopen.diachi.BuildConfig
import vn.connectopen.diachi.R
import vn.connectopen.diachi.data.AppReleaseUpdate
import vn.connectopen.diachi.data.MappingEntry
import vn.connectopen.diachi.data.QrAddressPayload
import vn.connectopen.diachi.ui.PinDraft
import vn.connectopen.diachi.ui.WardDetailState
import vn.connectopen.diachi.ui.theme.LocalBrandPalette
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DiaChiLogoImage(
    size: Dp = 40.dp,
    cornerRadius: Dp = 11.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.brand_logo_mark),
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
    )
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/**
 * Connect Open standard 2-line · 1-button Author & Update Card.
 */
@Composable
fun ConnectAuthorCard(
    latestFoundTag: String?,
    isChecking: Boolean,
    onCheckOrUpdateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrandPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceLow,
        border = BorderStroke(1.dp, palette.surfaceStroke)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DiaChiLogoImage(size = 42.dp, cornerRadius = 11.dp)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = palette.accentContainer
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            color = palette.onAccentContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${stringResource(R.string.author_name)} · ${BuildConfig.BUILD_DATE}",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (BuildConfig.ENABLE_GITHUB_UPDATES) {
                if (latestFoundTag != null) {
                    Button(
                        onClick = onCheckOrUpdateClick,
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary,
                            contentColor = palette.onCtaInk
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.update_button_tag, latestFoundTag),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                } else {
                    FilledTonalButton(
                        onClick = onCheckOrUpdateClick,
                        enabled = !isChecking,
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = palette.surfaceLowest,
                            contentColor = palette.textPrimary
                        )
                    ) {
                        Text(
                            text = if (isChecking) stringResource(R.string.checking_updates)
                            else stringResource(R.string.check_button),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            } else {
                StatusPill(
                    text = stringResource(R.string.play_flavor_badge),
                    backgroundColor = palette.badgeKeptBg,
                    textColor = palette.badgeKeptText
                )
            }
        }
    }
}

@Composable
fun UpdateAvailableDialog(
    update: AppReleaseUpdate,
    onUpdate: (AppReleaseUpdate) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalBrandPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceLowest,
        title = {
            Text(
                text = stringResource(R.string.update_dialog_title, update.latestVersion),
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(
                        R.string.update_dialog_compare,
                        update.currentVersion,
                        update.latestVersion
                    ),
                    color = palette.accentPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (update.releaseNotes.isNotBlank()) {
                    Text(
                        text = update.releaseNotes,
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onUpdate(update) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentPrimary,
                    contentColor = palette.onCtaInk
                )
            ) {
                Text(text = stringResource(R.string.update_cta))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.update_later))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PinAddressDialog(
    draft: PinDraft,
    onSave: (label: String, street: String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalBrandPalette.current
    val presets = listOf(
        stringResource(R.string.pin_preset_home),
        stringResource(R.string.pin_preset_work),
        stringResource(R.string.pin_preset_hometown),
        stringResource(R.string.pin_preset_customer)
    )
    var label by remember(draft) { mutableStateOf(presets.first()) }
    var street by remember(draft) { mutableStateOf(draft.streetNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceLowest,
        title = {
            Text(
                text = stringResource(R.string.pin_dialog_title),
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${draft.ward.name}, ${draft.ward.provinceName}",
                    color = palette.accentPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    presets.forEach { p ->
                        FilterChip(
                            selected = label == p,
                            onClick = { label = p },
                            label = { Text(p, fontSize = 12.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(stringResource(R.string.pin_label_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text(stringResource(R.string.pin_street_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(label, street) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentPrimary,
                    contentColor = palette.onCtaInk
                )
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
fun QrAddressCardDialog(
    payload: QrAddressPayload,
    onCopyText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalBrandPalette.current
    val context = LocalContext.current
    val qrContent = remember(payload) { QrShareHelper.buildQrText(payload) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceLowest,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.QrCode2,
                    contentDescription = null,
                    tint = palette.cyanPrimary
                )
                Text(
                    text = stringResource(R.string.qr_card_title),
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.5.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.cyanContainer,
                    border = BorderStroke(1.dp, palette.surfaceStroke)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (payload.title.isNotBlank()) {
                            StatusPill(
                                text = payload.title,
                                backgroundColor = palette.surfaceLowest,
                                textColor = palette.onCyanContainer
                            )
                        }
                        QrCodeCanvas(
                            content = qrContent,
                            modifier = Modifier.size(168.dp)
                        )
                        Text(
                            text = payload.wardName,
                            color = palette.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = buildString {
                                append(payload.provinceName)
                                if (payload.postalCode.isNotBlank()) append(" · BC ${payload.postalCode}")
                            },
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (payload.oldHint.isNotBlank()) {
                            Text(
                                text = stringResource(R.string.arrow_old_to_new, payload.oldHint),
                                color = palette.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { QrShareHelper.shareQrCardPng(context, payload) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentPrimary,
                    contentColor = palette.onCtaInk
                )
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(
                    text = stringResource(R.string.qr_share_image),
                    modifier = Modifier.padding(start = 6.dp),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { onCopyText(qrContent) }) {
                    Text(stringResource(R.string.action_copy))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WardDetailBottomSheet(
    detail: WardDetailState,
    formattedAddress: String,
    onDismiss: () -> Unit,
    onCopyAddress: (String) -> Unit,
    onPinWard: () -> Unit,
    onOpenQrCard: (QrAddressPayload) -> Unit,
    onOpenMaps: (lat: Double, lon: Double, label: String) -> Unit,
    onShare: (String) -> Unit,
    onReportIssueUrl: (String) -> Unit
) {
    val palette = LocalBrandPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ward = detail.ward
    val popFormatted = remember(ward.population) {
        NumberFormat.getNumberInstance(Locale("vi", "VN")).format(ward.population)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .navigationBarsPadding()
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Verification / GPS Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.detail_unit_code, ward.code),
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.mintAccent)
                    )
                    Text(
                        text = stringResource(R.string.detail_verified_resolution),
                        color = palette.mintAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            detail.gpsLookup?.let { gps ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (gps.isExactPolygonHit) palette.badgeKeptBg else palette.badgeSplitBg
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = if (gps.isExactPolygonHit) palette.badgeKeptText else palette.badgeSplitText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (gps.isExactPolygonHit) {
                                stringResource(R.string.gps_exact_hit)
                            } else {
                                stringResource(R.string.gps_outside_boundary, gps.distanceKm)
                            },
                            color = if (gps.isExactPolygonHit) palette.badgeKeptText else palette.badgeSplitText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Option 3 Hero Cobalt Highlight Bento Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.5.dp, palette.accentPrimary.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.detail_current_area_tag),
                        color = palette.accentPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = ward.name,
                        color = palette.textPrimary,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = ward.provinceName,
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (ward.postalCode.isNotBlank()) {
                            InlineMetricPill(value = ward.postalCode)
                        }
                        InlineMetricPill(value = stringResource(R.string.detail_area_value, ward.areaKm2))
                        InlineMetricPill(value = popFormatted)
                    }
                }
            }

            // Formed from & Legal Resolution Bento Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = palette.surfaceLow,
                border = BorderStroke(1.dp, palette.surfaceStroke)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.detail_formed_from, detail.mappings.size),
                        color = palette.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    )

                    if (detail.mappings.isEmpty()) {
                        Text(
                            text = stringResource(R.string.detail_no_old_items),
                            color = palette.textPrimary,
                            fontSize = 13.sp
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            detail.mappings.forEach { m ->
                                LegacySourceRow(mapping = m)
                            }
                        }
                    }

                    if (ward.resolution.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surfaceLowest,
                            border = BorderStroke(1.dp, palette.surfaceStroke),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Gavel,
                                    contentDescription = null,
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = ward.resolution,
                                    color = palette.textPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Option 3 Primary Full-Width Copy Button + Secondary Rows
            Button(
                onClick = { onCopyAddress(formattedAddress) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentPrimary,
                    contentColor = palette.onCtaInk
                )
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                Text(
                    text = stringResource(R.string.detail_copy_full_cta),
                    modifier = Modifier.padding(start = 8.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onPinWard,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = palette.cyanContainer,
                        contentColor = palette.onCyanContainer
                    )
                ) {
                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(
                        text = stringResource(R.string.action_pin),
                        modifier = Modifier.padding(start = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = {
                        val oldHint = detail.mappings
                            .filterNot { it.isRecent2026 }
                            .take(2)
                            .joinToString("; ") { it.formatOldFull() }
                            .ifBlank { ward.legacySummary }
                        onOpenQrCard(
                            QrAddressPayload(
                                title = detail.streetContext.ifBlank { ward.shortName },
                                wardCode = ward.code,
                                wardName = ward.name,
                                provinceName = ward.provinceName,
                                postalCode = ward.postalCode,
                                streetNote = detail.streetContext,
                                oldHint = oldHint
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = palette.surfaceLow,
                        contentColor = palette.textPrimary
                    )
                ) {
                    Icon(Icons.Outlined.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(
                        text = stringResource(R.string.template_qr_card),
                        modifier = Modifier.padding(start = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = {
                        onOpenMaps(ward.centerLat, ward.centerLon, "${ward.name}, ${ward.provinceName}")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = palette.surfaceLow,
                        contentColor = palette.textPrimary
                    )
                ) {
                    Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(
                        text = stringResource(R.string.action_open_maps),
                        modifier = Modifier.padding(start = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        val oldSummary = detail.mappings
                            .filterNot { it.isRecent2026 }
                            .joinToString("; ") { it.formatOldFull() }
                        val shareBody = buildString {
                            append(formattedAddress)
                            if (ward.postalCode.isNotBlank()) append("\nMã bưu chính: ${ward.postalCode}")
                            if (oldSummary.isNotBlank()) append("\nSáp nhập từ: $oldSummary")
                            if (ward.resolution.isNotBlank()) append("\nCăn cứ: ${ward.resolution}")
                        }
                        onShare(shareBody)
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.surfaceStroke),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.action_share),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Crowdsourced accuracy issue report (GitHub Issues, zero backend, opens browser only on click)
            TextButton(
                onClick = {
                    val issueTitle = Uri.encode("[Sai sót địa danh] ${ward.name}, ${ward.provinceName} (${ward.code})")
                    val issueBody = Uri.encode("Đơn vị: ${ward.name} (${ward.code})\nTỉnh: ${ward.provinceName}\nMã bưu chính hiện tại: ${ward.postalCode}\nNội dung cần chỉnh sửa:\n")
                    onReportIssueUrl("https://github.com/yeusaigon/DiaChiConnect-APK/issues/new?title=$issueTitle&body=$issueBody")
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.textSecondary)
                Text(
                    text = stringResource(R.string.report_issue_button),
                    modifier = Modifier.padding(start = 6.dp),
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun InlineMetricPill(
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrandPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = palette.bgPrimary,
        border = BorderStroke(1.dp, palette.surfaceStroke)
    ) {
        Text(
            text = value,
            color = palette.textPrimary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun LegacySourceRow(mapping: MappingEntry) {
    val palette = LocalBrandPalette.current
    val isPartial = !mapping.scope.equals("toàn bộ", ignoreCase = true) && !mapping.isRecent2026
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = palette.surfaceLowest,
        border = BorderStroke(1.dp, palette.surfaceStroke)
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = mapping.oldWardName,
                    color = palette.textPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                StatusPill(
                    text = if (mapping.isRecent2026) {
                        stringResource(R.string.badge_upgrade_2026)
                    } else {
                        mapping.scope.replaceFirstChar { it.uppercase() }
                    },
                    backgroundColor = when {
                        mapping.isRecent2026 -> palette.badgeUpdateBg
                        isPartial -> palette.badgeSplitBg
                        else -> palette.badgeKeptBg
                    },
                    textColor = when {
                        mapping.isRecent2026 -> palette.badgeUpdateText
                        isPartial -> palette.badgeSplitText
                        else -> palette.badgeKeptText
                    }
                )
            }
            val subLine = listOf(mapping.oldDistrictName, mapping.oldProvinceName)
                .filter { it.isNotBlank() }
                .joinToString(", ")
            if (subLine.isNotBlank()) {
                Text(
                    text = subLine,
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )
            }
            if (mapping.oldAltName.isNotBlank()) {
                Text(
                    text = stringResource(R.string.detail_old_alt, mapping.oldAltName),
                    color = palette.textSecondary,
                    fontSize = 11.5.sp
                )
            }
        }
    }
}
