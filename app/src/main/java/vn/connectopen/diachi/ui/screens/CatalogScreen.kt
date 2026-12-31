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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.draw.clip
import vn.connectopen.diachi.ui.components.ProvinceSceneBanner
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.connectopen.diachi.R
import vn.connectopen.diachi.data.LegacyDistrictSummary
import vn.connectopen.diachi.data.LegacyProvinceSummary
import vn.connectopen.diachi.data.ProvinceUnit
import vn.connectopen.diachi.data.WardUnit
import vn.connectopen.diachi.domain.VnTextNormalizer
import vn.connectopen.diachi.ui.CatalogMode
import vn.connectopen.diachi.ui.DiaChiUiState
import vn.connectopen.diachi.ui.NewProvinceFilter
import vn.connectopen.diachi.ui.components.ProvinceSceneBanner
import vn.connectopen.diachi.ui.components.StatusPill
import vn.connectopen.diachi.ui.components.getProvinceVisualSpec
import vn.connectopen.diachi.ui.theme.LocalBrandPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogScreen(
    state: DiaChiUiState,
    formatCopy: (street: String, wardName: String, provinceName: String, postalCode: String) -> String,
    onCatalogModeChange: (CatalogMode) -> Unit,
    onNewProvinceFilterChange: (NewProvinceFilter) -> Unit,
    onFilterQueryChange: (String) -> Unit,
    onOpenNewProvince: (ProvinceUnit) -> Unit,
    onOpenLegacyProvince: (LegacyProvinceSummary) -> Unit,
    onOpenLegacyDistrict: (LegacyDistrictSummary) -> Unit,
    onNavigateBack: () -> Unit,
    onOpenWardDetail: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onPinWard: (WardUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrandPalette.current
    val normQuery = remember(state.catalogFilterQuery) {
        VnTextNormalizer.normalize(state.catalogFilterQuery)
    }

    val totalProvs = state.newProvinces.size
    val mergedCount = remember(state.newProvinces) { state.newProvinces.count { it.isMerged } }
    val keptCount = remember(state.newProvinces) { state.newProvinces.count { !it.isMerged } }
    val citiesCount = remember(state.newProvinces) {
        state.newProvinces.count { it.type.equals("Thành phố", ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bgPrimary),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Mode Switcher & Search Header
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            CatalogMode.NEW_34 to R.string.catalog_mode_new,
                            CatalogMode.LEGACY_63 to R.string.catalog_mode_legacy,
                            CatalogMode.PAPERWORK_GUIDE to R.string.catalog_mode_guide
                        ).forEach { (mode, labelRes) ->
                            val selected = state.catalogMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 42.dp)
                                    .clickable { onCatalogModeChange(mode) },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) palette.cyanPrimary else palette.tonalButtonBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(labelRes),
                                        color = if (selected) palette.onCyanInk else palette.textPrimary,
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

                    // Breadcrumb Back button when inside drill-down
                    val inSubLevel = (state.catalogMode == CatalogMode.NEW_34 && state.selectedNewProvince != null) ||
                        (state.catalogMode == CatalogMode.LEGACY_63 && state.selectedLegacyProvince != null)

                    if (inSubLevel) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = onNavigateBack) {
                                val backLabel = when {
                                    state.catalogMode == CatalogMode.LEGACY_63 && state.selectedLegacyDistrict != null ->
                                        stringResource(R.string.catalog_back_districts)
                                    else -> stringResource(R.string.catalog_back_provinces)
                                }
                                Text(
                                    text = backLabel,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            val titleText = when {
                                state.selectedNewProvince != null -> state.selectedNewProvince.fullName
                                state.selectedLegacyDistrict != null ->
                                    "${state.selectedLegacyDistrict.districtName}, ${state.selectedLegacyDistrict.oldProvinceName}"
                                state.selectedLegacyProvince != null -> state.selectedLegacyProvince.name
                                else -> ""
                            }
                            Text(
                                text = titleText,
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (state.catalogMode != CatalogMode.PAPERWORK_GUIDE) {
                        val hintRes = if (inSubLevel) {
                            R.string.catalog_search_ward_hint
                        } else {
                            R.string.catalog_search_province_hint
                        }

                        OutlinedTextField(
                            value = state.catalogFilterQuery,
                            onValueChange = onFilterQueryChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = stringResource(hintRes),
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.cyanPrimary)
                            },
                            trailingIcon = {
                                if (state.catalogFilterQuery.isNotEmpty()) {
                                    IconButton(onClick = { onFilterQueryChange("") }) {
                                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.action_clear))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.cyanPrimary,
                                unfocusedBorderColor = palette.surfaceStroke,
                                focusedContainerColor = palette.surface,
                                unfocusedContainerColor = palette.surface
                            )
                        )
                    }

                    if (state.catalogMode == CatalogMode.NEW_34 && state.selectedNewProvince == null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                NewProvinceFilter.ALL to stringResource(R.string.catalog_filter_all, totalProvs),
                                NewProvinceFilter.MERGED to stringResource(R.string.catalog_filter_merged, mergedCount),
                                NewProvinceFilter.KEPT to stringResource(R.string.catalog_filter_kept, keptCount),
                                NewProvinceFilter.CITIES to stringResource(R.string.catalog_filter_cities, citiesCount)
                            ).forEach { (filter, label) ->
                                val selected = state.newProvinceFilter == filter
                                FilterChip(
                                    selected = selected,
                                    onClick = { onNewProvinceFilterChange(filter) },
                                    label = { Text(label, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accentContainer,
                                        selectedLabelColor = palette.onAccentContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.catalogMode == CatalogMode.NEW_34) {
            val selectedProv = state.selectedNewProvince
            if (selectedProv == null) {
                val filtered = state.newProvinces.filter { p ->
                    val passFilter = when (state.newProvinceFilter) {
                        NewProvinceFilter.ALL -> true
                        NewProvinceFilter.MERGED -> p.isMerged
                        NewProvinceFilter.KEPT -> !p.isMerged
                        NewProvinceFilter.CITIES -> p.type.equals("Thành phố", ignoreCase = true)
                    }
                    val passQuery = normQuery.isEmpty() ||
                        VnTextNormalizer.normalize("${p.fullName} ${p.legacyProvinces}").contains(normQuery)
                    passFilter && passQuery
                }

                val paired = filtered.chunked(2)
                items(paired, key = { row -> row.joinToString("_") { it.code } }) { rowProvs ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowProvs.forEach { prov ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenNewProvince(prov) },
                                shape = RoundedCornerShape(18.dp),
                                color = palette.surfaceLow,
                                border = BorderStroke(1.dp, palette.surfaceStroke)
                            ) {
                                Column {
                                    val visualSpec = getProvinceVisualSpec(prov.code)
                                    ProvinceSceneBanner(
                                        provinceCode = prov.code,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(78.dp)
                                    )
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = prov.name,
                                            color = palette.textPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append("${prov.wardCount} xã")
                                                if (prov.postalPrefix.isNotBlank()) append(" · BC ${prov.postalPrefix.substringBefore(',')}")
                                            },
                                            color = palette.cyanPrimary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = visualSpec.landmarkLabel,
                                            color = palette.textSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        StatusPill(
                                            text = stringResource(
                                                if (prov.isMerged) R.string.badge_merged_province else R.string.badge_kept_province
                                            ),
                                            backgroundColor = if (prov.isMerged) palette.badgeMergedBg else palette.badgeKeptBg,
                                            textColor = if (prov.isMerged) palette.badgeMergedText else palette.badgeKeptText
                                        )
                                    }
                                }
                            }
                        }
                        if (rowProvs.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                val filteredWards = state.selectedProvinceWards.filter { w ->
                    normQuery.isEmpty() ||
                        VnTextNormalizer.normalize("${w.name} ${w.legacySummary} ${w.postalCode}").contains(normQuery)
                }
                items(filteredWards, key = { "pw_${it.code}" }) { ward ->
                    WardResultCard(
                        ward = ward,
                        formattedAddress = formatCopy("", ward.name, ward.provinceName, ward.postalCode),
                        onClick = { onOpenWardDetail(ward.code) },
                        onCopy = onCopyText,
                        onPin = { onPinWard(ward) }
                    )
                }
            }
        } else if (state.catalogMode == CatalogMode.PAPERWORK_GUIDE) {
            item {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cyanContainer,
                    border = BorderStroke(1.dp, palette.surfaceStroke)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = palette.onCyanContainer,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.guide_header_title),
                                color = palette.onCyanContainer,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.guide_header_subtitle, state.dbMeta.lawDate),
                                color = palette.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            val guideItems = listOf(
                "1. CCCD / Thẻ Căn cước đang còn hạn" to
                    "Người dân tiếp tục sử dụng bình thường cho đến hết thời hạn ghi trên thẻ. Chỉ cập nhật địa chỉ mới trên CSDL Quốc gia về Dân cư / VNeID hoặc khi làm thủ tục cấp đổi định kỳ.",
                "2. Giấy chứng nhận QSDĐ (Sổ đỏ) & Hợp đồng dân sự" to
                    "Các giấy tờ đã cấp theo địa giới cũ giữ nguyên giá trị pháp lý, không bắt buộc đi chỉnh lý đồng loạt. Cơ quan đăng ký đất đai chỉ cập nhật tên đơn vị mới khi phát sinh biến động chuyển nhượng, thế chấp hoặc người dân có nhu cầu.",
                "3. Hóa đơn điện tử, Thuế & Đăng ký kinh doanh" to
                    "Doanh nghiệp và hộ kinh doanh nên dùng tính năng Sao chép mẫu Form VNeID / Hóa đơn trong app để cập nhật tên phường/xã, tỉnh/thành mới theo danh mục 34 tỉnh & 3.321 đơn vị hành chính.",
                "4. Đăng ký xe, GPLX, Bảo hiểm xã hội & Ngân hàng" to
                    "VNeID, Bảo hiểm và Ngân hàng cho phép đồng bộ trực tuyến hoặc cập nhật khi giao dịch tại quầy. Khi gửi chuyển phát nhanh, hãy dùng nút Gửi Ship để đính kèm cả tên cũ đối chiếu."
            )
            items(guideItems, key = { it.first }) { (question, answer) ->
                Surface(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceLow,
                    border = BorderStroke(1.dp, palette.surfaceStroke)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = question,
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = answer,
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 18.5.sp
                        )
                    }
                }
            }
        } else {
            // LEGACY 63 TREE
            val selLegProv = state.selectedLegacyProvince
            val selLegDist = state.selectedLegacyDistrict
            when {
                selLegProv == null -> {
                    val filtered = state.legacyProvinces.filter { p ->
                        normQuery.isEmpty() ||
                            VnTextNormalizer.normalize("${p.name} ${p.targetProvinces.joinToString(" ")}").contains(normQuery)
                    }
                    items(filtered, key = { "legp_${it.name}" }) { legProv ->
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .clickable { onOpenLegacyProvince(legProv) },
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
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = legProv.name,
                                        color = palette.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "→ ${legProv.targetProvinces.joinToString(", ")}",
                                        color = palette.accentPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.legacy_districts_count,
                                            legProv.districtCount.coerceAtLeast(1),
                                            legProv.wardCount
                                        ),
                                        color = palette.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = null,
                                    tint = palette.textSecondary
                                )
                            }
                        }
                    }
                }
                selLegDist == null -> {
                    val filtered = state.legacyDistricts.filter { d ->
                        normQuery.isEmpty() || VnTextNormalizer.normalize(d.districtName).contains(normQuery)
                    }
                    items(filtered, key = { "legd_${it.districtName}" }) { dist ->
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .clickable { onOpenLegacyDistrict(dist) },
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
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = dist.districtName,
                                        color = palette.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.legacy_district_wards_count, dist.wardCount),
                                        color = palette.textSecondary,
                                        fontSize = 12.5.sp
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = null,
                                    tint = palette.textSecondary
                                )
                            }
                        }
                    }
                }
                else -> {
                    val filtered = state.legacyDistrictMappings.filter { m ->
                        normQuery.isEmpty() ||
                            VnTextNormalizer.normalize("${m.oldWardName} ${m.newWardName} ${m.newProvinceName}").contains(normQuery)
                    }
                    items(filtered, key = { "legm_${it.id}" }) { mapping ->
                        MappingResultCard(
                            mapping = mapping,
                            formattedNew = formatCopy("", mapping.newWardName, mapping.newProvinceName, ""),
                            onClick = { onOpenWardDetail(mapping.newWardCode) },
                            onCopy = onCopyText
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
