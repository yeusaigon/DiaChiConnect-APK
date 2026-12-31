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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import vn.connectopen.diachi.R
import vn.connectopen.diachi.data.ContextCopyTemplate
import vn.connectopen.diachi.data.MappingEntry
import vn.connectopen.diachi.data.ParsedAddressResult
import vn.connectopen.diachi.data.PinnedAddress
import vn.connectopen.diachi.data.QrAddressPayload
import vn.connectopen.diachi.data.SearchFilterMode
import vn.connectopen.diachi.data.WardUnit
import vn.connectopen.diachi.ui.DiaChiUiState
import vn.connectopen.diachi.ui.LookupSubMode
import vn.connectopen.diachi.ui.components.StatusPill
import vn.connectopen.diachi.ui.theme.LocalBrandPalette
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.WarningAmber

private data class HeroConversionCandidate(
    val wardCode: String,
    val wardUnit: WardUnit?,
    val headlineShort: String,
    val formattedNew: String,
    val provinceLine: String,
    val streetContext: String,
    val oldSourceLine: String,
    val scopeBadge: String?,
    val isPartial: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LookupScreen(
    state: DiaChiUiState,
    formatCopy: (street: String, wardName: String, provinceName: String, postalCode: String) -> String,
    formatContextCopy: (
        street: String,
        wardName: String,
        provinceName: String,
        postalCode: String,
        oldHint: String,
        template: ContextCopyTemplate
    ) -> String,
    onSelectSubMode: (LookupSubMode) -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: () -> Unit,
    onClearHistory: () -> Unit,
    onFilterModeChange: (SearchFilterMode) -> Unit,
    onBatchInputChange: (String) -> Unit,
    onRunBatchConvert: () -> Unit,
    onRequestGpsLookup: () -> Unit,
    onOpenWardDetail: (wardCode: String, streetContext: String) -> Unit,
    onOpenQrCard: (QrAddressPayload) -> Unit,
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

    val trimmed = state.query.trim()
    val heroMatch = if (trimmed.length >= 2) {
        resolveHeroCandidate(state, formatCopy)
    } else {
        null
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to palette.heroSkyStart.copy(alpha = if (palette.isDark) 0.48f else 0.42f),
                    0.32f to palette.bgPrimary,
                    1f to palette.bgPrimary
                )
            ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Expressive Segmented Mode Switch: [1 Địa chỉ] | [Hàng loạt] | [Xã tách]
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(999.dp),
                color = palette.surfaceLow,
                border = BorderStroke(1.dp, palette.surfaceStroke)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        LookupSubMode.SINGLE to R.string.submode_single,
                        LookupSubMode.BATCH to R.string.submode_batch,
                        LookupSubMode.SPLIT to R.string.submode_split
                    ).forEach { (subMode, labelRes) ->
                        val selected = state.lookupSubMode == subMode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 38.dp)
                                .clickable { onSelectSubMode(subMode) },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) palette.cyanPrimary else Color.Transparent
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    color = if (selected) palette.onCyanInk else palette.textSecondary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.lookupSubMode == LookupSubMode.BATCH) {
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surfaceLow,
                        border = BorderStroke(1.5.dp, palette.surfaceStroke)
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
                                    text = stringResource(R.string.submode_batch),
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.batch_load_sample),
                                        color = palette.cyanPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clickable {
                                                onBatchInputChange(
                                                    "1. Phường 4, Quận Gò Vấp, TP.HCM\n2. Phường Bến Nghé, Quận 1, TP.HCM\n3. Thuận An, Bình Dương"
                                                )
                                            }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                    Text(
                                        text = if (state.batchInput.isEmpty()) stringResource(R.string.converter_paste_short)
                                        else stringResource(R.string.action_clear),
                                        color = palette.accentPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clickable {
                                                if (state.batchInput.isEmpty()) {
                                                    val clip = clipboard.getText()?.text?.trim().orEmpty()
                                                    if (clip.isNotEmpty()) onBatchInputChange(clip)
                                                } else {
                                                    onBatchInputChange("")
                                                }
                                            }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = state.batchInput,
                                onValueChange = onBatchInputChange,
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.batch_input_hint),
                                        fontSize = 12.5.sp
                                    )
                                },
                                minLines = 3,
                                maxLines = 6,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = palette.cyanPrimary,
                                    unfocusedBorderColor = palette.surfaceStroke,
                                    focusedContainerColor = palette.surface,
                                    unfocusedContainerColor = palette.surface
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (state.batchResults.isNotEmpty()) {
                        val matchedOnly = state.batchResults.filter { it.matched }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = palette.surfaceLow,
                            border = BorderStroke(1.5.dp, palette.cyanPrimary)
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
                                        text = stringResource(
                                            R.string.batch_result_summary,
                                            matchedOnly.size,
                                            state.batchResults.size
                                        ),
                                        color = palette.cyanPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = stringResource(R.string.batch_lines_count, state.batchResults.size),
                                        color = palette.textSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                state.batchResults.forEach { row ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = row.wardCode != null) {
                                                row.wardCode?.let { onOpenWardDetail(it, "") }
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (row.isSplitWarning) palette.badgeSplitText else palette.surfaceStroke
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (row.matched) {
                                                        "${row.lineIndex}. ${row.convertedLine}" +
                                                            if (row.postalCode.isNotBlank()) " · ${row.postalCode}" else ""
                                                    } else {
                                                        "${row.lineIndex}. ${row.rawLine}"
                                                    },
                                                    color = palette.textPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (row.isSplitWarning) {
                                                    StatusPill(
                                                        text = stringResource(R.string.submode_split),
                                                        backgroundColor = palette.badgeSplitBg,
                                                        textColor = palette.badgeSplitText
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (row.matched) {
                                                    stringResource(R.string.arrow_old_to_new, row.rawLine)
                                                } else {
                                                    stringResource(R.string.batch_unmatched)
                                                },
                                                color = if (row.matched) palette.textSecondary else palette.badgeMergedText,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }

                                if (matchedOnly.isNotEmpty()) {
                                    Button(
                                        onClick = {
                                            val allText = matchedOnly.joinToString("\n") {
                                                if (it.postalCode.isNotBlank()) "${it.convertedLine} (${it.postalCode})"
                                                else it.convertedLine
                                            }
                                            onCopyText(allText)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 46.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accentPrimary,
                                            contentColor = palette.onCtaInk
                                        )
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = stringResource(R.string.batch_copy_all, matchedOnly.size),
                                            modifier = Modifier.padding(start = 6.dp),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (state.lookupSubMode == LookupSubMode.SPLIT) {
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.badgeSplitBg,
                        border = BorderStroke(1.dp, palette.badgeSplitText.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = palette.badgeSplitText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.split_showcase_title, state.splitShowcaseMappings.size),
                                    color = palette.badgeSplitText,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = stringResource(R.string.split_showcase_subtitle),
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                lineHeight = 17.5.sp
                            )
                            FilledTonalButton(
                                onClick = onRequestGpsLookup,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = palette.cyanContainer,
                                    contentColor = palette.onCyanContainer
                                )
                            ) {
                                Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(
                                    text = stringResource(R.string.split_gps_cta),
                                    modifier = Modifier.padding(start = 6.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(text = stringResource(R.string.search_hint), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.cyanPrimary,
                            unfocusedBorderColor = palette.surfaceStroke,
                            focusedContainerColor = palette.surfaceLow,
                            unfocusedContainerColor = palette.surfaceLow
                        )
                    )
                }
            }
            items(state.splitShowcaseMappings, key = { "splitlist_${it.id}" }) { mapping ->
                MappingResultCard(
                    mapping = mapping,
                    formattedNew = formatCopy("", mapping.newWardName, mapping.newProvinceName, ""),
                    onClick = { onOpenWardDetail(mapping.newWardCode, "") },
                    onCopy = onCopyText
                )
            }
        } else {
        // 1. Option A Split Converter Bento Block (Old Input ⇅ New Result)
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
            ) {
                // TOP BOX: Input Old or New Address
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surfaceLow,
                    border = BorderStroke(1.dp, palette.surfaceStroke)
                ) {
                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.converter_input_label),
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (state.query.isEmpty()) {
                                    stringResource(R.string.converter_paste_short)
                                } else {
                                    stringResource(R.string.action_clear)
                                },
                                color = palette.accentPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .clickable {
                                        if (state.query.isEmpty()) {
                                            val clip = clipboard.getText()?.text?.trim().orEmpty()
                                            if (clip.isNotEmpty()) {
                                                onQueryChange(clip)
                                                keyboard?.hide()
                                            }
                                        } else {
                                            onQueryChange("")
                                        }
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (state.query.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.search_hint),
                                    color = palette.textSecondary.copy(alpha = 0.65f),
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = state.query,
                                onValueChange = onQueryChange,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                cursorBrush = SolidColor(palette.accentPrimary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        onSubmitQuery()
                                        keyboard?.hide()
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // OVERLAPPING CENTER SWAP PILL (⇅) ON THE CUT LINE
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .zIndex(2f),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .requiredSize(38.dp)
                            .clickable {
                                val nextMode = when (state.filterMode) {
                                    SearchFilterMode.ALL -> SearchFilterMode.OLD_TO_NEW
                                    SearchFilterMode.OLD_TO_NEW -> SearchFilterMode.NEW_UNITS
                                    SearchFilterMode.NEW_UNITS -> SearchFilterMode.SPLIT_ONLY
                                    SearchFilterMode.SPLIT_ONLY -> SearchFilterMode.ALL
                                }
                                onFilterModeChange(nextMode)
                            },
                        shape = CircleShape,
                        color = palette.swapRingBg,
                        border = BorderStroke(3.dp, palette.swapRingBorder),
                        shadowElevation = 5.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.SwapVert,
                                contentDescription = stringResource(R.string.filter_old_to_new),
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                // BOTTOM BOX: Converted Output Bento Card
                if (trimmed.length < 2) {
                    // Clean Interactive Example / Idle Bento Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onQueryChange(sampleQueries.first()) },
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        border = BorderStroke(1.5.dp, palette.accentPrimary.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.converter_output_label),
                                    color = palette.mintAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = stringResource(R.string.bento_sample_title) + " ›",
                                    color = palette.accentPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Text(
                                text = stringResource(R.string.converter_idle_hint),
                                color = palette.textPrimary,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 20.sp
                            )
                            Text(
                                text = stringResource(R.string.lookup_hero_subtitle),
                                color = palette.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else if (heroMatch != null) {
                    // Live Matched Output Bento Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        border = BorderStroke(1.5.dp, palette.accentPrimary)
                    ) {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.converter_output_label),
                                    color = palette.mintAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = stringResource(R.string.action_details),
                                    color = palette.accentPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier
                                        .clickable {
                                            onOpenWardDetail(heroMatch.wardCode, heroMatch.streetContext)
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }

                            heroMatch.scopeBadge?.let { badge ->
                                StatusPill(
                                    text = badge,
                                    backgroundColor = if (heroMatch.isPartial) palette.badgeSplitBg else palette.badgeKeptBg,
                                    textColor = if (heroMatch.isPartial) palette.badgeSplitText else palette.badgeKeptText
                                )
                            }

                            Text(
                                text = heroMatch.headlineShort,
                                color = palette.textPrimary,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 26.sp
                            )

                            if (heroMatch.provinceLine.isNotBlank()) {
                                Text(
                                    text = heroMatch.provinceLine,
                                    color = palette.textSecondary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            if (heroMatch.oldSourceLine.isNotBlank()) {
                                Text(
                                    text = stringResource(R.string.arrow_old_to_new, heroMatch.oldSourceLine),
                                    color = palette.textSecondary,
                                    fontSize = 12.sp
                                )
                            }

                            if (state.parsedAddress?.isMultiSplit == true) {
                                Text(
                                    text = stringResource(R.string.converter_multi_split_note),
                                    color = palette.badgeSplitText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // 1-Tap Context Templates: Form VNeID · Gửi Ship · Thẻ QR
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    ContextCopyTemplate.FORM_VNEID to R.string.template_vneid,
                                    ContextCopyTemplate.SHIP_COMPARE to R.string.template_ship
                                ).forEach { (tpl, labelRes) ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = palette.cyanContainer,
                                        border = BorderStroke(1.dp, palette.surfaceStroke),
                                        modifier = Modifier.clickable {
                                            val ward = heroMatch.wardUnit
                                            val text = formatContextCopy(
                                                heroMatch.streetContext,
                                                ward?.name ?: heroMatch.headlineShort,
                                                ward?.provinceName ?: "",
                                                ward?.postalCode ?: "",
                                                heroMatch.oldSourceLine,
                                                tpl
                                            )
                                            onCopyText(text)
                                        }
                                    ) {
                                        Text(
                                            text = stringResource(labelRes),
                                            color = palette.onCyanContainer,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                heroMatch.wardUnit?.let { unit ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = palette.surfaceLow,
                                        border = BorderStroke(1.dp, palette.surfaceStroke),
                                        modifier = Modifier.clickable {
                                            onOpenQrCard(
                                                QrAddressPayload(
                                                    title = heroMatch.streetContext.ifBlank { unit.shortName },
                                                    wardCode = unit.code,
                                                    wardName = unit.name,
                                                    provinceName = unit.provinceName,
                                                    postalCode = unit.postalCode,
                                                    streetNote = heroMatch.streetContext,
                                                    oldHint = heroMatch.oldSourceLine
                                                )
                                            )
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = palette.cyanPrimary, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = stringResource(R.string.template_qr_card),
                                                color = palette.textPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onCopyText(heroMatch.formattedNew) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 44.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accentPrimary,
                                        contentColor = palette.onCtaInk
                                    )
                                ) {
                                    Icon(
                                        Icons.Outlined.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.converter_copy_full_cta),
                                        modifier = Modifier.padding(start = 6.dp),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                heroMatch.wardUnit?.let { unit ->
                                    FilledTonalButton(
                                        onClick = {
                                            onPinWard(unit, heroMatch.streetContext, heroMatch.oldSourceLine)
                                        },
                                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = palette.bgPrimary,
                                            contentColor = palette.textPrimary
                                        )
                                    ) {
                                        Icon(
                                            Icons.Outlined.BookmarkAdd,
                                            contentDescription = stringResource(R.string.action_pin),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Searching or Empty State inside Bottom Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surfaceLow,
                        border = BorderStroke(1.dp, palette.surfaceStroke)
                    ) {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (state.isSearching) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = palette.accentPrimary
                                    )
                                    Text(
                                        text = stringResource(R.string.checking_updates),
                                        color = palette.textSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            } else {
                                Text(
                                    text = stringResource(R.string.empty_search_title),
                                    color = palette.textPrimary,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.empty_search_body),
                                    color = palette.textSecondary,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. 2-Column 1-Tap Bento Shortcuts (GPS Offline + Quick Pinned / Sample)
        item {
            val topPin = state.pinnedAddresses.firstOrNull()
            Row(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 68.dp)
                        .clickable(enabled = !state.isLocatingGps && state.dbReady) {
                            onRequestGpsLookup()
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceLow,
                    border = BorderStroke(1.dp, palette.surfaceStroke)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (state.isLocatingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = palette.accentPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.MyLocation,
                                    contentDescription = null,
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.bento_gps_title),
                                color = palette.accentPrimary,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (state.isLocatingGps) {
                                stringResource(R.string.action_gps_checking)
                            } else {
                                stringResource(R.string.bento_gps_sub)
                            },
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (topPin != null) {
                    val quickCopy = formatCopy(
                        topPin.streetNote,
                        topPin.wardName,
                        topPin.provinceName,
                        topPin.postalCode
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 68.dp)
                            .clickable { onCopyText(quickCopy) },
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceLow,
                        border = BorderStroke(1.dp, palette.surfaceStroke)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = palette.mintAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = topPin.label,
                                    color = palette.mintAccent,
                                    fontSize = 12.5.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = topPin.wardName,
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 68.dp)
                            .clickable { onQueryChange(sampleQueries[2]) },
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceLow,
                        border = BorderStroke(1.dp, palette.surfaceStroke)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.bento_sample_title),
                                color = palette.mintAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Text(
                                text = sampleQueries[2],
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // GPS Permission / Boundary Notice
        state.gpsNoticeRes?.let { noticeRes ->
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.badgeSplitBg,
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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

        // Filter Chips Strip (always crisp and 1-tap accessible)
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 760.dp)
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
                        shape = RoundedCornerShape(10.dp),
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
        }

        if (trimmed.length < 2) {
            if (state.pinnedAddresses.size > 1) {
                item {
                    QuickPinnedStrip(
                        pinned = state.pinnedAddresses.take(4),
                        formatCopy = formatCopy,
                        onCopyText = onCopyText,
                        onOpenWardDetail = { p -> onOpenWardDetail(p.wardCode, p.streetNote) }
                    )
                }
            }

            if (state.recentQueries.isNotEmpty()) {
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
                                        color = palette.surfaceLowest,
                                        border = BorderStroke(1.dp, palette.surfaceStroke),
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
                                    color = palette.surfaceLowest,
                                    border = BorderStroke(1.dp, palette.surfaceStroke),
                                    modifier = Modifier.clickable { onQueryChange(sample) }
                                ) {
                                    Text(
                                        text = sample,
                                        color = palette.accentPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            state.parsedAddress?.let { parsed ->
                val wardsByCode = parsed.wards.associateBy { it.code }
                val candidates = if (parsed.mappings.isNotEmpty()) {
                    parsed.mappings.mapNotNull { m ->
                        wardsByCode[m.newWardCode]?.let { w -> w to m }
                    }.distinctBy { (w, m) -> "${w.code}_${m.scope}" }
                } else {
                    parsed.wards.map { it to null }
                }
                if (candidates.size > 1) {
                    item {
                        SectionHeaderRow(title = stringResource(R.string.converter_card_title))
                    }
                    items(candidates.drop(1).take(4), key = { (w, m) -> "split_${w.code}_${m?.id ?: 0L}" }) { (ward, mapping) ->
                        val formatted = formatCopy(
                            parsed.streetPrefix,
                            ward.name,
                            ward.provinceName,
                            ward.postalCode
                        )
                        WardResultCard(
                            ward = ward,
                            formattedAddress = formatted,
                            onClick = { onOpenWardDetail(ward.code, parsed.streetPrefix) },
                            onCopy = onCopyText,
                            onPin = { onPinWard(ward, parsed.streetPrefix, mapping?.formatOldFull() ?: ward.legacySummary) }
                        )
                    }
                }
            }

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
                        onCopy = onCopyText
                    )
                }
            }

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
                        onCopy = onCopyText,
                        onPin = { onPinWard(ward, "", ward.legacySummary) }
                    )
                }
            }
        }

        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

private fun resolveHeroCandidate(
    state: DiaChiUiState,
    formatCopy: (String, String, String, String) -> String
): HeroConversionCandidate? {
    state.parsedAddress?.let { parsed ->
        val wardsByCode = parsed.wards.associateBy { it.code }
        val firstPair = if (parsed.mappings.isNotEmpty()) {
            parsed.mappings.firstNotNullOfOrNull { m ->
                wardsByCode[m.newWardCode]?.let { w -> w to m }
            }
        } else {
            parsed.wards.firstOrNull()?.let { it to null }
        }
        if (firstPair != null) {
            val (ward, mapping) = firstPair
            val isPartial = mapping != null &&
                !mapping.scope.equals("toàn bộ", ignoreCase = true) &&
                !mapping.isRecent2026
            return HeroConversionCandidate(
                wardCode = ward.code,
                wardUnit = ward,
                headlineShort = listOf(parsed.streetPrefix, ward.name)
                    .filter { it.isNotBlank() }
                    .joinToString(", "),
                formattedNew = formatCopy(parsed.streetPrefix, ward.name, ward.provinceName, ward.postalCode),
                provinceLine = listOf(ward.provinceName, ward.postalCode.takeIf { it.isNotBlank() }?.let { "Mã BC $it" })
                    .filterNotNull()
                    .joinToString(" · "),
                streetContext = parsed.streetPrefix,
                oldSourceLine = mapping?.formatOldFull() ?: ward.legacySummary,
                scopeBadge = mapping?.scope?.replaceFirstChar { it.uppercase() },
                isPartial = isPartial
            )
        }
    }

    state.matchedMappings.firstOrNull()?.let { m ->
        val ward = state.matchedWards.firstOrNull { it.code == m.newWardCode }
        val isPartial = !m.scope.equals("toàn bộ", ignoreCase = true) && !m.isRecent2026
        return HeroConversionCandidate(
            wardCode = m.newWardCode,
            wardUnit = ward,
            headlineShort = m.newWardName,
            formattedNew = formatCopy("", m.newWardName, m.newProvinceName, ward?.postalCode.orEmpty()),
            provinceLine = m.newProvinceName,
            streetContext = "",
            oldSourceLine = m.formatOldFull(),
            scopeBadge = m.scope.replaceFirstChar { it.uppercase() },
            isPartial = isPartial
        )
    }

    state.matchedWards.firstOrNull()?.let { w ->
        return HeroConversionCandidate(
            wardCode = w.code,
            wardUnit = w,
            headlineShort = w.name,
            formattedNew = formatCopy("", w.name, w.provinceName, w.postalCode),
            provinceLine = listOf(w.provinceName, w.postalCode.takeIf { it.isNotBlank() }?.let { "Mã BC $it" })
                .filterNotNull()
                .joinToString(" · "),
            streetContext = "",
            oldSourceLine = w.legacySummary,
            scopeBadge = null,
            isPartial = false
        )
    }

    return null
}

@Composable
private fun SectionHeaderRow(title: String) {
    val palette = LocalBrandPalette.current
    Text(
        text = title,
        color = palette.textSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.3.sp,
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
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceLow,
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
                        tint = palette.mintAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.label,
                            color = palette.mintAccent,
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
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceLow,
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
                        fontWeight = FontWeight.ExtraBold,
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

@OptIn(ExperimentalLayoutApi::class)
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
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceLow,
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = ward.name,
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (ward.postalCode.isNotBlank()) {
                        StatusPill(
                            text = stringResource(R.string.badge_postal, ward.postalCode),
                            backgroundColor = palette.surfaceLowest,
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
