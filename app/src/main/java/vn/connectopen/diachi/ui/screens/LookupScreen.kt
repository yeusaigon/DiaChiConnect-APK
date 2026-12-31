package vn.connectopen.diachi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.connectopen.diachi.R
import vn.connectopen.diachi.data.MappingEntry
import vn.connectopen.diachi.data.ParsedAddressResult
import vn.connectopen.diachi.data.PinnedAddress
import vn.connectopen.diachi.data.SearchFilterMode
import vn.connectopen.diachi.data.WardUnit
import vn.connectopen.diachi.ui.DiaChiUiState
import vn.connectopen.diachi.ui.components.StatusPill
import vn.connectopen.diachi.ui.theme.LocalBrandPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LookupScreen(
    state: DiaChiUiState,
    formatCopy: (street: String, wardName: String, provinceName: String, postalCode: String) -> String,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: () -> Unit,
    onClearHistory: () -> Unit,
    onFilterModeChange: (SearchFilterMode) -> Unit,
    onRequestGpsLookup: () -> Unit,
    onOpenWardDetail: (wardCode: String, streetContext: String) -> Unit,
    onCopyText: (String) -> Unit,
    onPinWard: (WardUnit, streetNote: String, oldHint: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrandPalette.current
    val clipboard = LocalClipboardManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    val sampleQueries = listOf(
        stringResource(R.string.sample_query_1),
        stringResource(R.string.sample_query_2),
        stringResource(R.string.sample_query_3),
        stringResource(R.string.sample_query_4)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bgPrimary),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Search & Offline GPS Card
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceLowest,
                border = BorderStroke(1.dp, palette.surfaceStroke)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.lookup_hero_subtitle),
                        color = palette.textSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )

                    OutlinedTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_hint),
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = palette.accentPrimary
                            )
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (state.query.isEmpty()) {
                                    TextButton(
                                        onClick = {
                                            val clip = clipboard.getText()?.text?.trim().orEmpty()
                                            if (clip.isNotEmpty()) {
                                                onQueryChange(clip)
                                                keyboard?.hide()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentPaste,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.action_paste_convert),
                                            modifier = Modifier.padding(start = 4.dp),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    IconButton(onClick = { onQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = stringResource(R.string.action_clear)
                                        )
                                    }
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
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                onSubmitQuery()
                                keyboard?.hide()
                            }
                        )
                    )

                    // Filter chips + GPS One-Tap button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val filters = listOf(
                            SearchFilterMode.ALL to R.string.filter_all,
                            SearchFilterMode.OLD_TO_NEW to R.string.filter_old_to_new,
                            SearchFilterMode.NEW_UNITS to R.string.filter_new_only,
                            SearchFilterMode.SPLIT_ONLY to R.string.filter_split_only
                        )
                        filters.forEach { (mode, labelRes) ->
                            val selected = state.filterMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onFilterModeChange(mode) },
                                label = {
                                    Text(
                                        text = stringResource(labelRes),
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentContainer,
                                    selectedLabelColor = palette.onAccentContainer
                                )
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onRequestGpsLookup,
                        enabled = !state.isLocatingGps && state.dbReady,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = palette.accentContainer,
                            contentColor = palette.onAccentContainer
                        )
                    ) {
                        if (state.isLocatingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = palette.onAccentContainer
                            )
                            Text(
                                text = stringResource(R.string.action_gps_checking),
                                modifier = Modifier.padding(start = 8.dp),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_gps_here),
                                modifier = Modifier.padding(start = 8.dp),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    state.gpsNoticeRes?.let { noticeRes ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.badgeSplitBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = palette.badgeSplitText,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = stringResource(noticeRes),
                                    color = palette.badgeSplitText,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        val trimmed = state.query.trim()
        if (trimmed.length < 2) {
            // Quick Pinned Strip when user has saved addresses
            if (state.pinnedAddresses.isNotEmpty()) {
                item {
                    QuickPinnedStrip(
                        pinned = state.pinnedAddresses.take(4),
                        formatCopy = formatCopy,
                        onCopyText = onCopyText,
                        onOpenWardDetail = { p -> onOpenWardDetail(p.wardCode, p.streetNote) }
                    )
                }
            }

            // Recent Lookups
            if (state.recentQueries.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceLowest,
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
                                Text(
                                    text = stringResource(R.string.section_recent_lookups),
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = onClearHistory) {
                                    Text(
                                        text = stringResource(R.string.clear_history_short),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.recentQueries.forEach { q ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = palette.tonalButtonBg,
                                        modifier = Modifier.clickable { onQueryChange(q) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.History,
                                                contentDescription = null,
                                                tint = palette.textSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = q,
                                                color = palette.textPrimary,
                                                fontSize = 12.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Try Samples
            item {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceLowest,
                    border = BorderStroke(1.dp, palette.surfaceStroke)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.section_quick_samples),
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sampleQueries.forEach { sample ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.surfaceLow,
                                    border = BorderStroke(1.dp, palette.surfaceStroke),
                                    modifier = Modifier.clickable { onQueryChange(sample) }
                                ) {
                                    Text(
                                        text = sample,
                                        color = palette.accentPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Smart Parsed Address Banner (when pasted/comma-separated address matches)
            state.parsedAddress?.let { parsed ->
                item {
                    ParsedAddressConversionCard(
                        parsed = parsed,
                        formatCopy = formatCopy,
                        onCopyText = onCopyText,
                        onOpenWardDetail = { ward -> onOpenWardDetail(ward.code, parsed.streetPrefix) },
                        onPinWard = { ward, hint -> onPinWard(ward, parsed.streetPrefix, hint) }
                    )
                }
            }

            // Old-to-New Mapping Hits
            if (state.matchedMappings.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        title = stringResource(R.string.section_old_mappings, state.matchedMappings.size)
                    )
                }
                items(state.matchedMappings, key = { "map_${it.id}" }) { mapping ->
                    MappingResultCard(
                        mapping = mapping,
                        formattedNew = formatCopy("", mapping.newWardName, mapping.newProvinceName, ""),
                        onClick = { onOpenWardDetail(mapping.newWardCode, "") },
                        onCopy = { onCopyText(it) }
                    )
                }
            }

            // New Ward Hits
            if (state.matchedWards.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        title = stringResource(R.string.section_new_units, state.matchedWards.size)
                    )
                }
                items(state.matchedWards, key = { "ward_${it.code}" }) { ward ->
                    WardResultCard(
                        ward = ward,
                        formattedAddress = formatCopy("", ward.name, ward.provinceName, ward.postalCode),
                        onClick = { onOpenWardDetail(ward.code, "") },
                        onCopy = { onCopyText(it) },
                        onPin = { onPinWard(ward, "", ward.legacySummary) }
                    )
                }
            }

            // Empty State
            if (!state.isSearching &&
                state.parsedAddress == null &&
                state.matchedMappings.isEmpty() &&
                state.matchedWards.isEmpty()
            ) {
                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceLowest,
                        border = BorderStroke(1.dp, palette.surfaceStroke)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.empty_search_title),
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.empty_search_body),
                                color = palette.textSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun SectionHeaderRow(title: String) {
    val palette = LocalBrandPalette.current
    Text(
        text = title,
        color = palette.textSecondary,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
private fun QuickPinnedStrip(
    pinned: List<PinnedAddress>,
    formatCopy: (String, String, String, String) -> String,
    onCopyText: (String) -> Unit,
    onOpenWardDetail: (PinnedAddress) -> Unit
) {
    val palette = LocalBrandPalette.current
    Surface(
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceLowest,
        border = BorderStroke(1.dp, palette.surfaceStroke)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.nav_pinned),
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            pinned.forEachIndexed { idx, item ->
                if (idx > 0) HorizontalDivider(color = palette.dividerSep)
                val full = formatCopy(item.streetNote, item.wardName, item.provinceName, item.postalCode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenWardDetail(item) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = palette.accentPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.label,
                            color = palette.accentPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = full,
                            color = palette.textPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onCopyText(full) }) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.action_copy),
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParsedAddressConversionCard(
    parsed: ParsedAddressResult,
    formatCopy: (String, String, String, String) -> String,
    onCopyText: (String) -> Unit,
    onOpenWardDetail: (WardUnit) -> Unit,
    onPinWard: (WardUnit, String) -> Unit
) {
    val palette = LocalBrandPalette.current
    Surface(
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceLowest,
        border = BorderStroke(1.5.dp, palette.accentPrimary.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(
                    text = stringResource(R.string.converter_card_title),
                    backgroundColor = palette.accentContainer,
                    textColor = palette.onAccentContainer
                )
            }

            if (parsed.streetPrefix.isNotBlank()) {
                Text(
                    text = stringResource(R.string.converter_street_kept, parsed.streetPrefix),
                    color = palette.textSecondary,
                    fontSize = 12.5.sp
                )
            }

            if (parsed.isMultiSplit) {
                Text(
                    text = stringResource(R.string.converter_multi_split_note),
                    color = palette.badgeSplitText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            val wardsByCode = parsed.wards.associateBy { it.code }
            val candidateWards = if (parsed.mappings.isNotEmpty()) {
                parsed.mappings.mapNotNull { m ->
                    wardsByCode[m.newWardCode]?.let { w -> w to m }
                }.distinctBy { (w, m) -> "${w.code}_${m.scope}" }
            } else {
                parsed.wards.map { it to null }
            }

            candidateWards.take(4).forEachIndexed { idx, (ward, mapping) ->
                if (idx > 0) HorizontalDivider(color = palette.dividerSep)
                val formatted = formatCopy(
                    parsed.streetPrefix,
                    ward.name,
                    ward.provinceName,
                    ward.postalCode
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatted,
                            color = palette.textPrimary,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        mapping?.let {
                            val isPartial = !it.scope.equals("toàn bộ", ignoreCase = true)
                            StatusPill(
                                text = it.scope.replaceFirstChar { c -> c.uppercase() },
                                backgroundColor = if (isPartial) palette.badgeSplitBg else palette.badgeKeptBg,
                                textColor = if (isPartial) palette.badgeSplitText else palette.badgeKeptText
                            )
                        }
                    }

                    val oldLine = mapping?.formatOldFull() ?: ward.legacySummary
                    Text(
                        text = stringResource(R.string.arrow_old_to_new, oldLine),
                        color = palette.textSecondary,
                        fontSize = 12.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onCopyText(formatted) },
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text(
                                text = stringResource(R.string.action_copy),
                                modifier = Modifier.padding(start = 5.dp),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        FilledTonalButton(
                            onClick = { onPinWard(ward, oldLine) },
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = palette.tonalButtonBg,
                                contentColor = palette.textPrimary
                            )
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text(
                                text = stringResource(R.string.action_pin),
                                modifier = Modifier.padding(start = 5.dp),
                                fontSize = 12.5.sp
                            )
                        }

                        TextButton(
                            onClick = { onOpenWardDetail(ward) },
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_details),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MappingResultCard(
    mapping: MappingEntry,
    formattedNew: String,
    onClick: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrandPalette.current
    val isPartial = !mapping.scope.equals("toàn bộ", ignoreCase = true) && !mapping.isRecent2026
    Surface(
        modifier = modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceLowest,
        border = BorderStroke(1.dp, palette.surfaceStroke)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = mapping.formatOldFull(),
                    color = palette.textSecondary,
                    fontSize = 12.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = palette.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${mapping.newWardName}, ${mapping.newProvinceName}",
                        color = palette.textPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }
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

            IconButton(onClick = { onCopy(formattedNew) }) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = stringResource(R.string.action_copy),
                    tint = palette.accentPrimary
                )
            }
        }
    }
}

@Composable
fun WardResultCard(
    ward: WardUnit,
    formattedAddress: String,
    onClick: () -> Unit,
    onCopy: (String) -> Unit,
    onPin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrandPalette.current
    Surface(
        modifier = modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceLowest,
        border = BorderStroke(1.dp, palette.surfaceStroke)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = ward.name,
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (ward.postalCode.isNotBlank()) {
                        StatusPill(
                            text = stringResource(R.string.badge_postal, ward.postalCode),
                            backgroundColor = palette.surface,
                            textColor = palette.accentPrimary
                        )
                    }
                }
                Text(
                    text = ward.provinceName,
                    color = palette.accentPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = ward.legacySummary,
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onPin) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkAdd,
                    contentDescription = stringResource(R.string.action_pin),
                    tint = palette.textSecondary
                )
            }
            IconButton(onClick = { onCopy(formattedAddress) }) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = stringResource(R.string.action_copy),
                    tint = palette.accentPrimary
                )
            }
        }
    }
}
