package vn.connectopen.diachi.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.connectopen.diachi.BuildConfig
import vn.connectopen.diachi.R
import vn.connectopen.diachi.data.CopyFormatMode
import vn.connectopen.diachi.data.ThemeMode
import vn.connectopen.diachi.ui.DiaChiUiState
import vn.connectopen.diachi.ui.components.ConnectAuthorCard
import vn.connectopen.diachi.ui.components.StatusPill
import vn.connectopen.diachi.ui.theme.LocalBrandPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: DiaChiUiState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onCopyFormatChange: (CopyFormatMode) -> Unit,
    onOpenUrl: (String) -> Unit,
    onSyncDataOta: () -> Unit,
    onCheckUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrandPalette.current
    val privacyUrl = stringResource(R.string.privacy_url)
    val disclaimerUrl = stringResource(R.string.disclaimer_url)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bgPrimary),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Card 1: Theme & Accent
                SettingsCard(title = stringResource(R.string.settings_appearance)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple(ThemeMode.SYSTEM, R.string.theme_system, Icons.Outlined.BrightnessAuto),
                                Triple(ThemeMode.LIGHT, R.string.theme_light, Icons.Outlined.LightMode),
                                Triple(ThemeMode.DARK, R.string.theme_dark, Icons.Outlined.DarkMode)
                            ).forEach { (mode, labelRes, icon) ->
                                val selected = state.themeMode == mode
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 52.dp)
                                        .clickable { onThemeModeChange(mode) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) palette.accentContainer else palette.surfaceLowest,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) palette.accentPrimary else palette.surfaceStroke
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) palette.accentPrimary else palette.textSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Text(
                                            text = stringResource(labelRes),
                                            color = if (selected) palette.accentPrimary else palette.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.brand_color_label),
                                    color = palette.textSecondary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 40.dp)
                                            .clickable { onDynamicColorChange(false) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (!state.dynamicColorEnabled) palette.accentContainer else palette.surfaceLowest,
                                        border = BorderStroke(
                                            1.dp,
                                            if (!state.dynamicColorEnabled) palette.accentPrimary else palette.surfaceStroke
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.accentPrimary)
                                            )
                                            Text(
                                                text = stringResource(R.string.brand_palette_name),
                                                modifier = Modifier.padding(start = 6.dp),
                                                color = if (!state.dynamicColorEnabled) palette.accentPrimary else palette.textPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 40.dp)
                                            .clickable { onDynamicColorChange(true) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (state.dynamicColorEnabled) palette.accentContainer else palette.surfaceLowest,
                                        border = BorderStroke(
                                            1.dp,
                                            if (state.dynamicColorEnabled) palette.accentPrimary else palette.surfaceStroke
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = stringResource(R.string.color_material_you),
                                                color = if (state.dynamicColorEnabled) palette.accentPrimary else palette.textPrimary,
                                                fontSize = 12.sp,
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
                }

                // Card 2: Copy Format
                SettingsCard(title = stringResource(R.string.settings_copy_format)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        listOf(
                            CopyFormatMode.FULL to R.string.copy_format_full,
                            CopyFormatMode.SHORT to R.string.copy_format_short,
                            CopyFormatMode.WITH_POSTAL to R.string.copy_format_postal
                        ).forEach { (mode, labelRes) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onCopyFormatChange(mode) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = state.copyFormatMode == mode,
                                    onClick = { onCopyFormatChange(mode) }
                                )
                                Text(
                                    text = stringResource(labelRes),
                                    color = palette.textPrimary,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }

                // Card 3: Offline Database Info & Data OTA Sync
                SettingsCard(title = stringResource(R.string.data_sync_title)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storage,
                                contentDescription = null,
                                tint = palette.cyanPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    StatusPill(
                                        text = "DB ${state.dbMeta.dbVersion}",
                                        backgroundColor = palette.cyanContainer,
                                        textColor = palette.onCyanContainer
                                    )
                                    StatusPill(
                                        text = "SHA-256",
                                        backgroundColor = palette.badgeKeptBg,
                                        textColor = palette.badgeKeptText
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        R.string.db_stats_summary,
                                        state.dbMeta.provinceCount,
                                        state.dbMeta.wardCount,
                                        state.dbMeta.mappingCount
                                    ),
                                    color = palette.textPrimary,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stringResource(R.string.db_law_date, state.dbMeta.lawDate),
                                    color = palette.textSecondary,
                                    fontSize = 12.5.sp
                                )
                            }
                        }

                        if (BuildConfig.ENABLE_GITHUB_UPDATES) {
                            FilledTonalButton(
                                onClick = onSyncDataOta,
                                enabled = !state.isSyncingData,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 44.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (state.isSyncingData) {
                                        stringResource(R.string.data_sync_running)
                                    } else {
                                        stringResource(R.string.data_sync_action)
                                    },
                                    modifier = Modifier.padding(start = 6.dp),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.data_sync_play_note),
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                lineHeight = 17.5.sp
                            )
                        }
                    }
                }

                // Card 4: Google Play Legal, Non-Government Disclaimer, Privacy & Open Data Attribution
                SettingsCard(title = stringResource(R.string.settings_legal_privacy)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Gavel,
                                contentDescription = null,
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.disclaimer_non_gov_title),
                                color = palette.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = stringResource(R.string.disclaimer_non_gov_body),
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 18.5.sp
                        )

                        HorizontalDivider(color = palette.dividerSep)

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.privacy_summary_title),
                                color = palette.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = stringResource(R.string.privacy_summary_body),
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 18.5.sp
                        )

                        HorizontalDivider(color = palette.dividerSep)

                        Text(
                            text = stringResource(R.string.open_data_sources_title),
                            color = palette.textPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.open_data_sources_body),
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 18.5.sp
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenUrl(privacyUrl) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(stringResource(R.string.view_online_privacy), fontSize = 12.5.sp)
                                Icon(
                                    Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.padding(start = 5.dp).size(14.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenUrl(disclaimerUrl) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(stringResource(R.string.view_online_disclaimer), fontSize = 12.5.sp)
                                Icon(
                                    Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.padding(start = 5.dp).size(14.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenUrl("https://github.com/yeusaigon/DiaChiConnect-APK/issues/new?title=%5BSai+s%C3%B3t+d%E1%BB%AF+li%E1%BB%87u%5D") },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Flag,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 5.dp).size(14.dp)
                                )
                                Text(stringResource(R.string.report_issue_button), fontSize = 12.5.sp)
                            }
                        }
                    }
                }

                // Card 5: Standard Connect Open 2-line · 1-button Author & Update Card
                ConnectAuthorCard(
                    latestFoundTag = state.latestFoundTag,
                    isChecking = state.isCheckingUpdate,
                    onCheckOrUpdateClick = onCheckUpdates
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LocalBrandPalette.current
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
                text = title,
                color = palette.textPrimary,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
