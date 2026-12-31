package vn.connectopen.diachi.ui

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.connectopen.diachi.BuildConfig
import vn.connectopen.diachi.R
import vn.connectopen.diachi.data.AdminDatabaseHelper
import vn.connectopen.diachi.data.AppReleaseUpdate
import vn.connectopen.diachi.data.BatchConversionItem
import vn.connectopen.diachi.data.ContextCopyTemplate
import vn.connectopen.diachi.data.CopyFormatMode
import vn.connectopen.diachi.data.DataSyncOutcome
import vn.connectopen.diachi.data.DatabaseMeta
import vn.connectopen.diachi.data.GitHubUpdateChecker
import vn.connectopen.diachi.data.GpsLookupResult
import vn.connectopen.diachi.data.LegacyDistrictSummary
import vn.connectopen.diachi.data.LegacyProvinceSummary
import vn.connectopen.diachi.data.LocationAttempt
import vn.connectopen.diachi.data.LocationFinder
import vn.connectopen.diachi.data.MappingEntry
import vn.connectopen.diachi.data.ParsedAddressResult
import vn.connectopen.diachi.data.PinnedAddress
import vn.connectopen.diachi.data.PreferencesStore
import vn.connectopen.diachi.data.ProvinceUnit
import vn.connectopen.diachi.data.QrAddressPayload
import vn.connectopen.diachi.data.SearchFilterMode
import vn.connectopen.diachi.data.ThemeMode
import vn.connectopen.diachi.data.UpdateCheckOutcome
import vn.connectopen.diachi.data.WardUnit
import vn.connectopen.diachi.domain.VnTextNormalizer
import java.util.UUID

enum class MainTab { LOOKUP, CATALOG, PINNED, SETTINGS }

enum class LookupSubMode { SINGLE, BATCH, SPLIT }

enum class CatalogMode { NEW_34, LEGACY_63, PAPERWORK_GUIDE }

enum class NewProvinceFilter { ALL, MERGED, KEPT, CITIES }

data class WardDetailState(
    val ward: WardUnit,
    val mappings: List<MappingEntry>,
    val streetContext: String = "",
    val gpsLookup: GpsLookupResult? = null
)

data class PinDraft(
    val ward: WardUnit,
    val streetNote: String = "",
    val oldAddressHint: String = ""
)

data class DiaChiUiState(
    val currentTab: MainTab = MainTab.LOOKUP,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val copyFormatMode: CopyFormatMode = CopyFormatMode.FULL,
    val dbReady: Boolean = false,
    val dbMeta: DatabaseMeta = DatabaseMeta("2026.09.20-v1", "20/09/2026", 34, 3321, 10613),

    // Lookup tab
    val lookupSubMode: LookupSubMode = LookupSubMode.SINGLE,
    val query: String = "",
    val filterMode: SearchFilterMode = SearchFilterMode.ALL,
    val isSearching: Boolean = false,
    val parsedAddress: ParsedAddressResult? = null,
    val matchedWards: List<WardUnit> = emptyList(),
    val matchedMappings: List<MappingEntry> = emptyList(),
    val splitShowcaseMappings: List<MappingEntry> = emptyList(),
    val recentQueries: List<String> = emptyList(),
    val batchInput: String = "",
    val isConvertingBatch: Boolean = false,
    val batchResults: List<BatchConversionItem> = emptyList(),

    // Offline GPS
    val isLocatingGps: Boolean = false,
    val lastGpsResult: GpsLookupResult? = null,
    @StringRes val gpsNoticeRes: Int? = null,

    // Catalog tab
    val catalogMode: CatalogMode = CatalogMode.NEW_34,
    val newProvinceFilter: NewProvinceFilter = NewProvinceFilter.ALL,
    val newProvinces: List<ProvinceUnit> = emptyList(),
    val catalogFilterQuery: String = "",
    val selectedNewProvince: ProvinceUnit? = null,
    val selectedProvinceWards: List<WardUnit> = emptyList(),
    val legacyProvinces: List<LegacyProvinceSummary> = emptyList(),
    val selectedLegacyProvince: LegacyProvinceSummary? = null,
    val legacyDistricts: List<LegacyDistrictSummary> = emptyList(),
    val selectedLegacyDistrict: LegacyDistrictSummary? = null,
    val legacyDistrictMappings: List<MappingEntry> = emptyList(),

    // Pinned tab
    val pinnedAddresses: List<PinnedAddress> = emptyList(),
    val pinnedFilterQuery: String = "",

    // Modals & sheets
    val wardDetail: WardDetailState? = null,
    val pinDraft: PinDraft? = null,
    val qrCardPayload: QrAddressPayload? = null,

    // GitHub app & data OTA update checker (disabled in play flavor)
    val isCheckingUpdate: Boolean = false,
    val isSyncingData: Boolean = false,
    val latestFoundTag: String? = null,
    val availableUpdate: AppReleaseUpdate? = null,
    val updateStatusMessage: String? = null
)

class DiaChiViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = AdminDatabaseHelper(application)
    private val prefsStore = PreferencesStore(application)

    private val _uiState = MutableStateFlow(DiaChiUiState())
    val uiState: StateFlow<DiaChiUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var autoCheckedUpdateThisSession = false

    init {
        viewModelScope.launch {
            prefsStore.prefsFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        themeMode = prefs.themeMode,
                        dynamicColorEnabled = prefs.dynamicColorEnabled,
                        copyFormatMode = prefs.copyFormatMode,
                        recentQueries = prefs.recentQueries,
                        pinnedAddresses = prefs.pinnedAddresses
                    )
                }
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            val meta = dbHelper.getMeta()
            val newProvs = dbHelper.getAllProvinces()
            val legProvs = dbHelper.getLegacyProvinces()
            val initialSplits = dbHelper.getSplitMappings(limit = 40)
            _uiState.update {
                it.copy(
                    dbReady = true,
                    dbMeta = meta,
                    newProvinces = newProvs,
                    legacyProvinces = legProvs,
                    splitShowcaseMappings = initialSplits
                )
            }
        }
    }

    fun selectLookupSubMode(mode: LookupSubMode) {
        _uiState.update { it.copy(lookupSubMode = mode) }
        if (mode == LookupSubMode.SPLIT) {
            refreshSplitMappings(_uiState.value.query)
        } else if (mode == LookupSubMode.BATCH && _uiState.value.batchInput.isNotBlank() && _uiState.value.batchResults.isEmpty()) {
            runBatchConvert()
        }
    }

    private fun refreshSplitMappings(rawQuery: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val splits = dbHelper.getSplitMappings(rawQuery = rawQuery, limit = 50)
            _uiState.update { it.copy(splitShowcaseMappings = splits) }
        }
    }

    fun updateBatchInput(text: String) {
        _uiState.update { it.copy(batchInput = text) }
        if (text.trim().length >= 2) {
            runBatchConvert()
        } else {
            _uiState.update { it.copy(batchResults = emptyList(), isConvertingBatch = false) }
        }
    }

    fun runBatchConvert() {
        val raw = _uiState.value.batchInput
        if (raw.trim().length < 2) {
            _uiState.update { it.copy(batchResults = emptyList(), isConvertingBatch = false) }
            return
        }
        val mode = _uiState.value.copyFormatMode
        viewModelScope.launch {
            _uiState.update { it.copy(isConvertingBatch = true) }
            val converted = withContext(Dispatchers.IO) {
                dbHelper.convertBatchAddresses(raw, mode)
            }
            _uiState.update { it.copy(isConvertingBatch = false, batchResults = converted) }
        }
    }

    fun handleIncomingSharedText(sharedRaw: String) {
        val clean = sharedRaw.trim()
        if (clean.isEmpty()) return
        val lines = VnTextNormalizer.extractBatchLines(clean)
        _uiState.update { it.copy(currentTab = MainTab.LOOKUP) }
        if (lines.size >= 2) {
            _uiState.update { it.copy(lookupSubMode = LookupSubMode.BATCH, batchInput = clean) }
            runBatchConvert()
        } else {
            _uiState.update { it.copy(lookupSubMode = LookupSubMode.SINGLE) }
            updateQuery(clean, recordHistory = true)
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(currentTab = tab) }
        if (tab == MainTab.SETTINGS && BuildConfig.ENABLE_GITHUB_UPDATES && !autoCheckedUpdateThisSession) {
            autoCheckedUpdateThisSession = true
            checkForUpdates(userTriggered = false)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsStore.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setDynamicColor(enabled) }
    }

    fun setCopyFormatMode(mode: CopyFormatMode) {
        viewModelScope.launch { prefsStore.setCopyFormatMode(mode) }
    }

    fun updateQuery(newQuery: String, recordHistory: Boolean = false) {
        _uiState.update { it.copy(query = newQuery, gpsNoticeRes = null) }
        if (_uiState.value.lookupSubMode == LookupSubMode.SPLIT) {
            refreshSplitMappings(newQuery)
        }
        searchJob?.cancel()
        if (newQuery.trim().length < 2) {
            _uiState.update {
                it.copy(
                    isSearching = false,
                    parsedAddress = null,
                    matchedWards = emptyList(),
                    matchedMappings = emptyList()
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            if (!recordHistory) delay(140L)
            val mode = _uiState.value.filterMode
            val (parsed, wards, mappings) = withContext(Dispatchers.IO) {
                val p = dbHelper.parseAndConvertAddress(newQuery)
                val w = if (mode == SearchFilterMode.ALL || mode == SearchFilterMode.NEW_UNITS) {
                    dbHelper.searchWards(newQuery, limit = 30)
                } else {
                    emptyList()
                }
                val m = if (mode != SearchFilterMode.NEW_UNITS) {
                    dbHelper.searchMappings(
                        newQuery,
                        splitOnly = mode == SearchFilterMode.SPLIT_ONLY,
                        limit = 40
                    )
                } else {
                    emptyList()
                }
                Triple(p, w, m)
            }
            if (recordHistory) {
                prefsStore.addRecentQuery(newQuery)
            }
            _uiState.update {
                it.copy(
                    isSearching = false,
                    parsedAddress = parsed,
                    matchedWards = wards,
                    matchedMappings = mappings
                )
            }
        }
    }

    fun setSearchFilterMode(mode: SearchFilterMode) {
        _uiState.update { it.copy(filterMode = mode) }
        val q = _uiState.value.query
        if (q.trim().length >= 2) {
            updateQuery(q, recordHistory = false)
        }
    }

    fun submitCurrentQueryToHistory() {
        val q = _uiState.value.query.trim()
        if (q.length >= 2) {
            viewModelScope.launch { prefsStore.addRecentQuery(q) }
        }
    }

    fun clearRecentHistory() {
        viewModelScope.launch { prefsStore.clearRecentQueries() }
    }

    fun runOfflineGpsLookup() {
        if (_uiState.value.isLocatingGps) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLocatingGps = true, gpsNoticeRes = null) }
            val attempt = withContext(Dispatchers.IO) {
                LocationFinder.fetchOneShotCoordinate(getApplication())
            }
            when (attempt) {
                is LocationAttempt.ProviderDisabled -> {
                    _uiState.update {
                        it.copy(
                            isLocatingGps = false,
                            gpsNoticeRes = R.string.gps_provider_disabled
                        )
                    }
                }
                is LocationAttempt.Unavailable -> {
                    _uiState.update {
                        it.copy(
                            isLocatingGps = false,
                            gpsNoticeRes = R.string.gps_not_found
                        )
                    }
                }
                is LocationAttempt.Success -> {
                    val result = withContext(Dispatchers.IO) {
                        dbHelper.findWardByGps(attempt.latitude, attempt.longitude)
                    }
                    if (result == null) {
                        _uiState.update {
                            it.copy(
                                isLocatingGps = false,
                                gpsNoticeRes = R.string.gps_not_found
                            )
                        }
                    } else {
                        val mappings = withContext(Dispatchers.IO) {
                            dbHelper.getMappingsForNewWard(result.ward.code)
                        }
                        _uiState.update {
                            it.copy(
                                isLocatingGps = false,
                                lastGpsResult = result,
                                wardDetail = WardDetailState(
                                    ward = result.ward,
                                    mappings = mappings,
                                    gpsLookup = result
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun showGpsPermissionDeniedNotice() {
        _uiState.update { it.copy(gpsNoticeRes = R.string.gps_permission_denied) }
    }

    fun openWardDetail(
        wardCode: String,
        streetContext: String = "",
        gpsResult: GpsLookupResult? = null
    ) {
        submitCurrentQueryToHistory()
        viewModelScope.launch(Dispatchers.IO) {
            val ward = dbHelper.getWardByCode(wardCode) ?: return@launch
            val mappings = dbHelper.getMappingsForNewWard(wardCode)
            _uiState.update {
                it.copy(
                    wardDetail = WardDetailState(
                        ward = ward,
                        mappings = mappings,
                        streetContext = streetContext,
                        gpsLookup = gpsResult
                    )
                )
            }
        }
    }

    fun openWardDetail(ward: WardUnit, streetContext: String = "") {
        openWardDetail(ward.code, streetContext)
    }

    fun closeWardDetail() {
        _uiState.update { it.copy(wardDetail = null) }
    }

    fun startPinWard(ward: WardUnit, streetNote: String = "", oldHint: String = "") {
        val hint = oldHint.ifBlank { ward.legacySummary }
        _uiState.update {
            it.copy(pinDraft = PinDraft(ward = ward, streetNote = streetNote, oldAddressHint = hint))
        }
    }

    fun dismissPinDialog() {
        _uiState.update { it.copy(pinDraft = null) }
    }

    fun openQrCard(payload: QrAddressPayload) {
        _uiState.update { it.copy(qrCardPayload = payload) }
    }

    fun dismissQrCard() {
        _uiState.update { it.copy(qrCardPayload = null) }
    }

    fun savePinnedAddress(label: String, streetNote: String) {
        val draft = _uiState.value.pinDraft ?: return
        val cleanLabel = label.trim().ifEmpty { draft.ward.shortName }
        val cleanStreet = streetNote.trim()
        val id = "${draft.ward.code}_${VnTextNormalizer.normalize(cleanLabel)}_${UUID.randomUUID().toString().take(6)}"
        val item = PinnedAddress(
            id = id,
            label = cleanLabel,
            streetNote = cleanStreet,
            wardCode = draft.ward.code,
            wardName = draft.ward.name,
            provinceName = draft.ward.provinceName,
            postalCode = draft.ward.postalCode,
            oldAddressHint = draft.oldAddressHint,
            centerLat = draft.ward.centerLat,
            centerLon = draft.ward.centerLon,
            createdAtMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            prefsStore.savePinnedAddress(item)
            _uiState.update { it.copy(pinDraft = null) }
        }
    }

    fun removePinnedAddress(id: String) {
        viewModelScope.launch { prefsStore.removePinnedAddress(id) }
    }

    fun updatePinnedFilter(query: String) {
        _uiState.update { it.copy(pinnedFilterQuery = query) }
    }

    // Catalog navigation
    fun setCatalogMode(mode: CatalogMode) {
        _uiState.update {
            it.copy(
                catalogMode = mode,
                catalogFilterQuery = "",
                selectedNewProvince = null,
                selectedProvinceWards = emptyList(),
                selectedLegacyProvince = null,
                legacyDistricts = emptyList(),
                selectedLegacyDistrict = null,
                legacyDistrictMappings = emptyList()
            )
        }
    }

    fun setNewProvinceFilter(filter: NewProvinceFilter) {
        _uiState.update { it.copy(newProvinceFilter = filter) }
    }

    fun updateCatalogFilterQuery(query: String) {
        _uiState.update { it.copy(catalogFilterQuery = query) }
    }

    fun openNewProvince(province: ProvinceUnit) {
        viewModelScope.launch(Dispatchers.IO) {
            val wards = dbHelper.getWardsByProvince(province.code)
            _uiState.update {
                it.copy(
                    selectedNewProvince = province,
                    selectedProvinceWards = wards,
                    catalogFilterQuery = ""
                )
            }
        }
    }

    fun openLegacyProvince(province: LegacyProvinceSummary) {
        viewModelScope.launch(Dispatchers.IO) {
            val districts = dbHelper.getLegacyDistricts(province.name)
            _uiState.update {
                it.copy(
                    selectedLegacyProvince = province,
                    legacyDistricts = districts,
                    selectedLegacyDistrict = null,
                    legacyDistrictMappings = emptyList(),
                    catalogFilterQuery = ""
                )
            }
        }
    }

    fun openLegacyDistrict(district: LegacyDistrictSummary) {
        viewModelScope.launch(Dispatchers.IO) {
            val mappings = dbHelper.getMappingsByLegacyDistrict(
                district.oldProvinceName,
                district.districtName
            )
            _uiState.update {
                it.copy(
                    selectedLegacyDistrict = district,
                    legacyDistrictMappings = mappings,
                    catalogFilterQuery = ""
                )
            }
        }
    }

    fun navigateCatalogBack(): Boolean {
        val state = _uiState.value
        if (state.currentTab != MainTab.CATALOG) return false
        return when {
            state.catalogMode == CatalogMode.NEW_34 && state.selectedNewProvince != null -> {
                _uiState.update {
                    it.copy(
                        selectedNewProvince = null,
                        selectedProvinceWards = emptyList(),
                        catalogFilterQuery = ""
                    )
                }
                true
            }
            state.catalogMode == CatalogMode.LEGACY_63 && state.selectedLegacyDistrict != null -> {
                _uiState.update {
                    it.copy(
                        selectedLegacyDistrict = null,
                        legacyDistrictMappings = emptyList(),
                        catalogFilterQuery = ""
                    )
                }
                true
            }
            state.catalogMode == CatalogMode.LEGACY_63 && state.selectedLegacyProvince != null -> {
                _uiState.update {
                    it.copy(
                        selectedLegacyProvince = null,
                        legacyDistricts = emptyList(),
                        catalogFilterQuery = ""
                    )
                }
                true
            }
            else -> false
        }
    }

    // Updates (github flavor only)
    fun checkForUpdates(userTriggered: Boolean) {
        if (!BuildConfig.ENABLE_GITHUB_UPDATES || _uiState.value.isCheckingUpdate) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingUpdate = true, updateStatusMessage = null) }
            val outcome = withContext(Dispatchers.IO) {
                GitHubUpdateChecker.checkLatestOutcome(BuildConfig.VERSION_NAME)
            }
            val app = getApplication<Application>()
            when (outcome) {
                is UpdateCheckOutcome.UpdateAvailable -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            latestFoundTag = outcome.update.latestVersion,
                            availableUpdate = if (userTriggered) outcome.update else null
                        )
                    }
                }
                is UpdateCheckOutcome.UpToDate -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            latestFoundTag = null,
                            updateStatusMessage = if (userTriggered) app.getString(R.string.update_up_to_date) else null
                        )
                    }
                }
                is UpdateCheckOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            updateStatusMessage = if (userTriggered) {
                                app.getString(R.string.update_check_failed, outcome.reason)
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }
    }

    fun openPendingUpdateDialog() {
        val currentTag = _uiState.value.latestFoundTag
        if (currentTag != null) {
            checkForUpdates(userTriggered = true)
        }
    }

    fun dismissUpdateDialog() {
        _uiState.update { it.copy(availableUpdate = null) }
    }

    fun clearUpdateStatusMessage() {
        _uiState.update { it.copy(updateStatusMessage = null) }
    }

    fun syncDatabaseOta() {
        if (!BuildConfig.ENABLE_GITHUB_UPDATES || _uiState.value.isSyncingData) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingData = true, updateStatusMessage = null) }
            val currentDbVer = _uiState.value.dbMeta.dbVersion
            val outcome = withContext(Dispatchers.IO) {
                GitHubUpdateChecker.syncDataOtaIfNeeded(
                    context = getApplication(),
                    dbHelper = dbHelper,
                    currentDbVersion = currentDbVer
                )
            }
            val app = getApplication<Application>()
            when (outcome) {
                is DataSyncOutcome.UpToDate -> {
                    _uiState.update {
                        it.copy(
                            isSyncingData = false,
                            updateStatusMessage = app.getString(R.string.data_ota_up_to_date, outcome.currentDbVersion)
                        )
                    }
                }
                is DataSyncOutcome.Updated -> {
                    val refreshedProvs = withContext(Dispatchers.IO) { dbHelper.getAllProvinces() }
                    val refreshedLeg = withContext(Dispatchers.IO) { dbHelper.getLegacyProvinces() }
                    val refreshedSplits = withContext(Dispatchers.IO) { dbHelper.getSplitMappings(limit = 40) }
                    _uiState.update {
                        it.copy(
                            isSyncingData = false,
                            dbMeta = outcome.newMeta,
                            newProvinces = refreshedProvs,
                            legacyProvinces = refreshedLeg,
                            splitShowcaseMappings = refreshedSplits,
                            updateStatusMessage = app.getString(R.string.data_ota_updated, outcome.newMeta.dbVersion)
                        )
                    }
                }
                is DataSyncOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isSyncingData = false,
                            updateStatusMessage = app.getString(R.string.data_ota_failed, outcome.reason)
                        )
                    }
                }
            }
        }
    }

    fun formatAddressForCopy(
        streetPrefix: String,
        wardName: String,
        provinceName: String,
        postalCode: String
    ): String = VnTextNormalizer.formatWardAddress(
        streetPrefix = streetPrefix,
        wardName = wardName,
        provinceName = provinceName,
        postalCode = postalCode,
        mode = _uiState.value.copyFormatMode
    )

    fun formatContextCopy(
        streetPrefix: String,
        wardName: String,
        provinceName: String,
        postalCode: String,
        oldHint: String,
        template: ContextCopyTemplate
    ): String = VnTextNormalizer.formatContextualCopy(
        streetPrefix = streetPrefix,
        wardName = wardName,
        provinceName = provinceName,
        postalCode = postalCode,
        oldHint = oldHint,
        template = template,
        baseMode = _uiState.value.copyFormatMode
    )
}
