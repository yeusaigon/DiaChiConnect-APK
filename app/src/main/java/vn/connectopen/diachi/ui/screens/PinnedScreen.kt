package vn.connectopen.diachi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.connectopen.diachi.R
import vn.connectopen.diachi.data.PinnedAddress
import vn.connectopen.diachi.data.QrAddressPayload
import vn.connectopen.diachi.domain.VnTextNormalizer
import vn.connectopen.diachi.ui.DiaChiUiState
import vn.connectopen.diachi.ui.components.QrCodeCanvas
import vn.connectopen.diachi.ui.components.QrShareHelper
import vn.connectopen.diachi.ui.components.StatusPill
import vn.connectopen.diachi.ui.theme.LocalBrandPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PinnedScreen(
    state: DiaChiUiState,
    formatCopy: (street: String, wardName: String, provinceName: String, postalCode: String) -> String,
    onFilterChange: (String) -> Unit,
    onOpenWardDetail: (PinnedAddress) -> Unit,
    onOpenQrCard: (QrAddressPayload) -> Unit,
    onCopyAddress: (String) -> Unit,
    onOpenMaps: (lat: Double, lon: Double, label: String) -> Unit,
    onRemovePinned: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrandPalette.current
    val context = LocalContext.current
    val normQuery = remember(state.pinnedFilterQuery) {
        VnTextNormalizer.normalize(state.pinnedFilterQuery)
    }
    val filtered = remember(state.pinnedAddresses, normQuery) {
        state.pinnedAddresses.filter { p ->
            normQuery.isEmpty() || VnTextNormalizer.normalize(
                "${p.label} ${p.streetNote} ${p.wardName} ${p.provinceName} ${p.oldAddressHint}"
            ).contains(normQuery)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bgPrimary),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.pinnedAddresses.isNotEmpty()) {
            item {
                OutlinedTextField(
                    value = state.pinnedFilterQuery,
                    onValueChange = onFilterChange,
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.pinned_search_hint),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.accentPrimary)
                    },
                    trailingIcon = {
                        if (state.pinnedFilterQuery.isNotEmpty()) {
                            IconButton(onClick = { onFilterChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.action_clear))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.accentPrimary,
                        unfocusedBorderColor = palette.surfaceStroke,
                        focusedContainerColor = palette.surfaceLow,
                        unfocusedContainerColor = palette.surfaceLow
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surfaceLow,
                    border = BorderStroke(1.dp, palette.surfaceStroke)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = stringResource(R.string.pinned_empty_title),
                            color = palette.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.pinned_empty_body),
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        } else {
            val lead = filtered.first()
            val leadPayload = QrAddressPayload(
                title = lead.label,
                wardCode = lead.wardCode,
                wardName = lead.wardName,
                provinceName = lead.provinceName,
                postalCode = lead.postalCode,
                streetNote = lead.streetNote,
                oldHint = lead.oldAddressHint
            )
            item {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surfaceLow,
                    border = BorderStroke(1.5.dp, palette.cyanPrimary)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = "${stringResource(R.string.template_qr_card)} · ${lead.label}",
                                backgroundColor = palette.cyanContainer,
                                textColor = palette.onCyanContainer
                            )
                            if (lead.postalCode.isNotBlank()) {
                                Text(
                                    text = stringResource(R.string.badge_postal, lead.postalCode),
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QrCodeCanvas(
                                content = QrShareHelper.buildQrText(leadPayload),
                                modifier = Modifier
                                    .size(92.dp)
                                    .clickable { onOpenQrCard(leadPayload) }
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = lead.wardName,
                                    color = palette.textPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = lead.provinceName,
                                    color = palette.cyanPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (lead.oldAddressHint.isNotBlank()) {
                                    Text(
                                        text = stringResource(R.string.arrow_old_to_new, lead.oldAddressHint),
                                        color = palette.textSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { QrShareHelper.shareQrCardPng(context, leadPayload) },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 42.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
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
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onCopyAddress(
                                        formatCopy(lead.streetNote, lead.wardName, lead.provinceName, lead.postalCode)
                                    )
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 42.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(
                                    text = stringResource(R.string.action_copy),
                                    modifier = Modifier.padding(start = 5.dp),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { item ->
                val formattedNew = formatCopy(
                    item.streetNote,
                    item.wardName,
                    item.provinceName,
                    item.postalCode
                )
                Surface(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .clickable { onOpenWardDetail(item) },
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surfaceLow,
                    border = BorderStroke(1.dp, palette.surfaceStroke)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FlowRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatusPill(
                                    text = item.label,
                                    backgroundColor = palette.accentContainer,
                                    textColor = palette.onAccentContainer
                                )
                                if (item.postalCode.isNotBlank()) {
                                    StatusPill(
                                        text = stringResource(R.string.badge_postal, item.postalCode),
                                        backgroundColor = palette.surface,
                                        textColor = palette.textSecondary
                                    )
                                }
                            }
                            IconButton(onClick = { onRemovePinned(item.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = palette.textSecondary
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            StatusPill(
                                text = stringResource(R.string.pinned_label_new),
                                backgroundColor = palette.badgeKeptBg,
                                textColor = palette.badgeKeptText
                            )
                            Text(
                                text = formattedNew,
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (item.oldAddressHint.isNotBlank()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                StatusPill(
                                    text = stringResource(R.string.pinned_label_old),
                                    backgroundColor = palette.tonalButtonBg,
                                    textColor = palette.textSecondary
                                )
                                Text(
                                    text = item.oldAddressHint,
                                    color = palette.textSecondary,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        HorizontalDivider(color = palette.dividerSep)

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = { onCopyAddress(formattedNew) },
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accentPrimary,
                                    contentColor = palette.onCtaInk
                                )
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(
                                    text = stringResource(R.string.action_copy),
                                    modifier = Modifier.padding(start = 5.dp),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onOpenQrCard(
                                        QrAddressPayload(
                                            title = item.label,
                                            wardCode = item.wardCode,
                                            wardName = item.wardName,
                                            provinceName = item.provinceName,
                                            postalCode = item.postalCode,
                                            streetNote = item.streetNote,
                                            oldHint = item.oldAddressHint
                                        )
                                    )
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.QrCode2, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(
                                    text = stringResource(R.string.template_qr_card),
                                    modifier = Modifier.padding(start = 4.dp),
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onOpenMaps(
                                        item.centerLat,
                                        item.centerLon,
                                        "${item.wardName}, ${item.provinceName}"
                                    )
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(
                                    text = stringResource(R.string.action_open_maps),
                                    modifier = Modifier.padding(start = 4.dp),
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
