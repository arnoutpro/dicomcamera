package nl.dicomcamera.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import nl.dicomcamera.app.BuildConfig
import nl.dicomcamera.app.R
import nl.dicomcamera.app.settings.PacsSettings
import nl.dicomcamera.app.settings.ThemeMode
import nl.dicomcamera.app.ui.components.DicomTextField
import nl.dicomcamera.app.ui.components.ChoiceRow
import nl.dicomcamera.app.ui.components.ForestButton
import nl.dicomcamera.app.ui.components.QuietOutlinedButton
import nl.dicomcamera.app.ui.components.ScreenTitle
import nl.dicomcamera.app.ui.components.SectionLabel
import nl.dicomcamera.app.ui.components.SoftPanel
import nl.dicomcamera.app.ui.components.StatusBanner
import nl.dicomcamera.app.ui.components.StatusTone
import nl.dicomcamera.app.ui.theme.DicomColors
import nl.dicomcamera.dicom.TransportMode
import nl.dicomcamera.identity.IdentityLookupMode

private enum class SettingsSection {
    Hub,
    Transport,
    LocalAe,
    RemoteDicom,
    Mwl,
    EhrIdentity,
    Logging,
}

/**
 * Settings hub: Transport, Local AE, Remote DICOM (C-STORE), MWL, EHR identity, Logging/ATNA.
 * Draft edits auto-save when leaving a section or leaving Settings entirely.
 */
@Composable
fun SettingsFlow(
    initial: PacsSettings,
    connectivityStatus: String,
    logSummary: String,
    onSave: (PacsSettings) -> Unit,
    onPing: (PacsSettings) -> Unit,
    onEcho: (PacsSettings) -> Unit,
    onMwlPing: (PacsSettings) -> Unit,
    onMwlEcho: (PacsSettings) -> Unit,
    onLoggingEnabledChange: (PacsSettings, Boolean) -> Unit,
    onDownloadLog: () -> Unit,
    onClearLog: () -> Unit,
    onExportAtna: () -> Unit,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onTitleChange: (String) -> Unit = {},
) {
    var section by remember { mutableStateOf(SettingsSection.Hub) }
    var draft by remember(initial) { mutableStateOf(initial) }
    val locked = !draft.settingsEditable()
    val latestDraft = rememberUpdatedState(draft)

    // Persist when leaving the Settings tab (composition disposed).
    DisposableEffect(Unit) {
        onDispose {
            onSave(latestDraft.value)
        }
    }

    fun persistAnd(block: () -> Unit = {}) {
        onSave(draft)
        block()
    }

    fun goHub(persist: Boolean = true) {
        if (persist) onSave(draft)
        section = SettingsSection.Hub
    }

    SideEffect {
        onTitleChange(
            when (section) {
                SettingsSection.Hub -> "Settings"
                SettingsSection.Transport -> "Transport"
                SettingsSection.LocalAe -> "Local AE"
                SettingsSection.RemoteDicom -> "Remote DICOM"
                SettingsSection.Mwl -> "MWL"
                SettingsSection.EhrIdentity -> "EHR identity"
                SettingsSection.Logging -> "Logging"
            },
        )
    }

    when (section) {
        SettingsSection.Hub -> SettingsHub(
            draft = draft,
            themeMode = themeMode,
            onThemeModeChange = onThemeModeChange,
            onOpenTransport = { section = SettingsSection.Transport },
            onOpenLocal = { section = SettingsSection.LocalAe },
            onOpenRemote = { section = SettingsSection.RemoteDicom },
            onOpenMwl = { section = SettingsSection.Mwl },
            onOpenEhr = { section = SettingsSection.EhrIdentity },
            onOpenLogging = { section = SettingsSection.Logging },
            onSave = { persistAnd() },
            connectivityStatus = connectivityStatus,
        )
        SettingsSection.Transport -> TransportSection(
            draft = draft,
            locked = locked,
            onChange = { draft = it },
            onBack = { goHub() },
            onSave = { persistAnd() },
        )
        SettingsSection.LocalAe -> LocalAeSection(
            draft = draft,
            locked = locked,
            onChange = { draft = it },
            onBack = { goHub() },
            onSave = { persistAnd() },
        )
        SettingsSection.RemoteDicom -> RemoteDicomSection(
            draft = draft,
            locked = locked,
            connectivityStatus = connectivityStatus,
            onChange = { draft = it },
            onPing = { onPing(draft) },
            onEcho = { onEcho(draft) },
            onBack = { goHub() },
            onSave = { persistAnd() },
        )
        SettingsSection.Mwl -> MwlSection(
            draft = draft,
            locked = locked,
            connectivityStatus = connectivityStatus,
            onChange = { draft = it },
            onPing = { onMwlPing(draft) },
            onEcho = { onMwlEcho(draft) },
            onBack = { goHub() },
            onSave = { persistAnd() },
        )
        SettingsSection.EhrIdentity -> EhrIdentitySection(
            draft = draft,
            locked = locked,
            onChange = { draft = it },
            onBack = { goHub() },
            onSave = { persistAnd() },
        )
        SettingsSection.Logging -> LoggingSection(
            draft = draft,
            logSummary = logSummary,
            connectivityStatus = connectivityStatus,
            onEnabledChange = { enabled ->
                draft = draft.copy(loggingEnabled = enabled)
                onLoggingEnabledChange(draft.copy(loggingEnabled = enabled), enabled)
            },
            onDownloadLog = onDownloadLog,
            onClearLog = onClearLog,
            onExportAtna = onExportAtna,
            onBack = { goHub() },
        )
    }
}

@Composable
private fun SettingsHub(
    draft: PacsSettings,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onOpenTransport: () -> Unit,
    onOpenLocal: () -> Unit,
    onOpenRemote: () -> Unit,
    onOpenMwl: () -> Unit,
    onOpenEhr: () -> Unit,
    onOpenLogging: () -> Unit,
    onSave: () -> Unit,
    connectivityStatus: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        StatusBanner(
            text = if (draft.isConfigured()) {
                "PACS ready — ${draft.remoteSummary()}"
            } else {
                "Remote PACS not fully configured yet"
            },
            tone = if (draft.isConfigured()) StatusTone.Success else StatusTone.Warn,
        )
        if (draft.managedByMdm || draft.adminConfigLocked) {
            StatusBanner(
                text = when {
                    draft.managedByMdm -> "Managed by MDM — PACS/EHR fields are locked."
                    else -> "Operator mode — config locked (admin / MDM)."
                },
                tone = StatusTone.Info,
            )
        }

        SoftPanel {
            SectionLabel("Appearance")
            ChoiceRow(
                options = ThemeMode.entries.map { it.label },
                selectedIndex = themeMode.ordinal,
                onSelect = { onThemeModeChange(ThemeMode.entries[it]) },
            )
            Text(
                when (themeMode) {
                    ThemeMode.SYSTEM -> "Follows your phone setting."
                    ThemeMode.LIGHT -> "Always light."
                    ThemeMode.DARK -> "Always dark."
                },
                style = MaterialTheme.typography.bodySmall,
            )
        }

        SoftPanel {
            SectionLabel("Configuration")
            SettingsNavRow(
                title = "Transport",
                subtitle = draft.transportSummary(),
                onClick = onOpenTransport,
            )
            SettingsNavRow(
                title = "Local AE",
                subtitle = draft.localSummary(),
                onClick = onOpenLocal,
            )
            SettingsNavRow(
                title = "Remote DICOM",
                subtitle = draft.remoteSummary(),
                onClick = onOpenRemote,
            )
            SettingsNavRow(
                title = "MWL (worklist)",
                subtitle = draft.mwlSummary(),
                onClick = onOpenMwl,
            )
            SettingsNavRow(
                title = "EHR identity",
                subtitle = draft.identitySummary(),
                onClick = onOpenEhr,
            )
            SettingsNavRow(
                title = "Logging",
                subtitle = draft.loggingSummary(),
                onClick = onOpenLogging,
            )
        }

        ForestButton(
            text = "Save all settings",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !draft.managedByMdm,
        )

        if (connectivityStatus.isNotBlank()) {
            StatusBanner(text = connectivityStatus, tone = connectivityTone(connectivityStatus))
        }

        SoftPanel {
            SectionLabel("About")
            Text(
                stringResource(R.string.brand_name),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            Text(
                BuildConfig.FLAVOR.replaceFirstChar { it.uppercase() } + " build",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate500,
            )
        }

        SoftPanel {
            SectionLabel(stringResource(R.string.about_purpose_title))
            Text(
                stringResource(R.string.about_purpose_body),
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
        }

        SoftPanel {
            SectionLabel(stringResource(R.string.about_privacy_title))
            Text(
                stringResource(R.string.about_privacy_body),
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
        }

        SoftPanel {
            SectionLabel(stringResource(R.string.about_compliance_title))
            StatusBanner(
                text = "Not for clinical use — lab & pilot prep only (not CE-marked / not DPIA-signed)",
                tone = StatusTone.Warn,
            )
            Text(
                stringResource(R.string.about_compliance_body),
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
        }

        SoftPanel {
            SectionLabel(stringResource(R.string.about_roles_title))
            Text(
                stringResource(R.string.about_roles_body),
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
        }
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = DicomColors.Slate500,
        )
    }
}

@Composable
private fun TransportSection(
    draft: PacsSettings,
    locked: Boolean,
    onChange: (PacsSettings) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        QuietOutlinedButton(text = "← Back & save", onClick = onBack)
        ScreenTitle(
            title = "Transport",
            subtitle = "How this device talks to the archive (Phase 4 dual stack).",
        )
        SoftPanel {
            SectionLabel("Mode")
            listOf(
                TransportMode.DIMSE to "DIMSE — classic DICOM (C-ECHO, C-STORE, Study FIND)",
                TransportMode.DICOMWEB to "DICOMweb — QIDO-RS query + STOW-RS store",
            ).forEach { (mode, label) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = draft.transportMode == mode,
                            onClick = { if (!locked) onChange(draft.copy(transportMode = mode)) },
                            role = Role.RadioButton,
                            enabled = !locked,
                        )
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = draft.transportMode == mode,
                        onClick = null,
                        enabled = !locked,
                        colors = RadioButtonDefaults.colors(selectedColor = DicomColors.Forest),
                    )
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
            Text(
                "MWL always uses DIMSE against the MWL destination (or archive DIMSE fallback if MWL is empty).",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
        }
        ForestButton(
            text = "Save",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !locked,
        )
    }
}

@Composable
private fun LocalAeSection(
    draft: PacsSettings,
    locked: Boolean,
    onChange: (PacsSettings) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        QuietOutlinedButton(text = "← Back & save", onClick = onBack)
        ScreenTitle(
            title = "Local AE",
            subtitle = "How this device identifies itself on the DICOM network.",
        )
        SoftPanel {
            SectionLabel("Application Entity")
            DicomTextField(
                value = draft.callingAeTitle,
                onValueChange = { if (!locked) onChange(draft.copy(callingAeTitle = it)) },
                label = "Calling AE Title",
                enabled = !locked,
            )
            Text(
                "Register this AE Title on the PACS (e.g. DICOMCAM).",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            DicomTextField(
                value = draft.modality,
                onValueChange = {
                    if (!locked) onChange(draft.copy(modality = it.uppercase().take(16)))
                },
                label = "Modality code",
                enabled = !locked,
            )
            Text(
                "Usually XC for clinical photography / video.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            DicomTextField(
                value = draft.stationName,
                onValueChange = { if (!locked) onChange(draft.copy(stationName = it)) },
                label = "Station name (optional)",
                enabled = !locked,
            )
        }
        SoftPanel {
            SectionLabel("Summary")
            Text(draft.localSummary(), style = MaterialTheme.typography.bodyMedium)
        }
        ForestButton(
            text = "Save",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !locked,
        )
    }
}

@Composable
private fun RemoteDicomSection(
    draft: PacsSettings,
    locked: Boolean,
    connectivityStatus: String,
    onChange: (PacsSettings) -> Unit,
    onPing: () -> Unit,
    onEcho: () -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val hostReady = draft.host.isNotBlank()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        QuietOutlinedButton(text = "← Back & save", onClick = onBack)
        ScreenTitle(
            title = "Remote DICOM",
            subtitle = "Archive / PACS for C-STORE, C-ECHO, and study query. Worklist has its own destination.",
        )
        SoftPanel {
            SectionLabel("Archive DIMSE (C-STORE)")
            DimseDestinationFields(
                host = draft.host,
                port = draft.port,
                calledAeTitle = draft.calledAeTitle,
                locked = locked,
                onHostChange = { onChange(draft.copy(host = it)) },
                onPortChange = { onChange(draft.copy(port = it)) },
                onCalledChange = { onChange(draft.copy(calledAeTitle = it)) },
            )
            Text(
                "Remote archive AE (e.g. ORTHANC, PACS). Used for C-STORE and Study FIND, not MWL.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
        }
        SoftPanel {
            SectionLabel("DICOMweb")
            DicomTextField(
                value = draft.dicomWebBaseUrl,
                onValueChange = { if (!locked) onChange(draft.copy(dicomWebBaseUrl = it)) },
                label = "DICOMweb base URL",
                enabled = !locked,
            )
            Text(
                "Example: https://pacs.example/dicom-web — used for QIDO-RS and STOW-RS when Transport is DICOMweb.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
        }
        SoftPanel {
            SectionLabel("Security")
            Text(
                "DICOM TLS uses the Android system trust store. Install a hospital CA via MDM when required.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            TlsSwitchRow(
                enabledLabel = "TLS enabled",
                disabledLabel = "TLS disabled",
                checked = draft.useTls,
                locked = locked,
                onCheckedChange = { onChange(draft.copy(useTls = it)) },
            )
        }
        SoftPanel {
            SectionLabel("Connectivity tests")
            Text(
                when (draft.transportMode) {
                    TransportMode.DIMSE ->
                        "${draft.host.ifBlank { "?" }}:${draft.port} → ${draft.calledAeTitle.ifBlank { "?" }}"
                    TransportMode.DICOMWEB ->
                        draft.dicomWebBaseUrl.ifBlank { "DICOMweb URL not set" }
                },
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            Text(
                "Ping checks host reachability (DIMSE host). Archive test uses C-ECHO or DICOMweb ping depending on Transport.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            QuietOutlinedButton(
                text = "Ping host",
                onClick = onPing,
                modifier = Modifier.fillMaxWidth(),
                enabled = hostReady,
            )
            QuietOutlinedButton(
                text = when (draft.transportMode) {
                    TransportMode.DIMSE -> "C-ECHO (DICOM)"
                    TransportMode.DICOMWEB -> "Ping DICOMweb"
                },
                onClick = onEcho,
                modifier = Modifier.fillMaxWidth(),
                enabled = draft.isConfigured(),
            )
            if (!hostReady && draft.transportMode == TransportMode.DIMSE) {
                Text(
                    "Enter Host / IP to enable Ping.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DicomColors.Slate500,
                )
            }
            if (!draft.isConfigured()) {
                Text(
                    when (draft.transportMode) {
                        TransportMode.DIMSE ->
                            "Fill host, port, Calling AE, and Called AE Title to enable C-ECHO."
                        TransportMode.DICOMWEB ->
                            "Set a DICOMweb base URL (http/https) to enable ping."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = DicomColors.Slate500,
                )
            }
            if (connectivityStatus.isNotBlank()) {
                StatusBanner(text = connectivityStatus, tone = connectivityTone(connectivityStatus))
            }
        }
        ForestButton(
            text = "Save Remote DICOM",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !locked,
        )
        Text(
            "Changes also save when you tap Back or leave Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = DicomColors.Slate500,
        )
    }
}

@Composable
private fun MwlSection(
    draft: PacsSettings,
    locked: Boolean,
    connectivityStatus: String,
    onChange: (PacsSettings) -> Unit,
    onPing: () -> Unit,
    onEcho: () -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val pingHost = draft.mwlHost.trim().ifBlank { draft.host.trim() }
    val pingReady = pingHost.isNotBlank()
    val mwlReady = draft.isMwlConfigured()
    val usingFallback = !draft.toEndpoint().hasDedicatedMwl() && mwlReady
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        QuietOutlinedButton(text = "← Back & save", onClick = onBack)
        ScreenTitle(
            title = "MWL (worklist)",
            subtitle = "Modality Worklist C-FIND SCP. Often a RIS/broker AE, not the archive.",
        )
        if (usingFallback) {
            StatusBanner(
                text = "MWL fields empty — worklist uses archive DIMSE (${draft.host}:${draft.port} → ${draft.calledAeTitle}).",
                tone = StatusTone.Info,
            )
        }
        SoftPanel {
            SectionLabel("MWL DIMSE (C-FIND)")
            DimseDestinationFields(
                host = draft.mwlHost,
                port = draft.mwlPort,
                calledAeTitle = draft.mwlCalledAeTitle,
                locked = locked,
                onHostChange = { onChange(draft.copy(mwlHost = it)) },
                onPortChange = { onChange(draft.copy(mwlPort = it)) },
                onCalledChange = { onChange(draft.copy(mwlCalledAeTitle = it)) },
            )
            Text(
                "Leave host and called AE blank to reuse the archive DIMSE node (lab Orthanc). Calling AE is the Local AE.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            QuietOutlinedButton(
                text = "Copy from archive DIMSE",
                onClick = { if (!locked) onChange(draft.copyArchiveDimseToMwl()) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !locked && draft.host.isNotBlank(),
            )
        }
        SoftPanel {
            SectionLabel("Security")
            TlsSwitchRow(
                enabledLabel = "MWL TLS enabled",
                disabledLabel = "MWL TLS disabled",
                checked = draft.mwlUseTls,
                locked = locked,
                onCheckedChange = { onChange(draft.copy(mwlUseTls = it)) },
            )
            Text(
                "Independent of archive TLS. Fallback to archive DIMSE also reuses the archive TLS flag.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
        }
        SoftPanel {
            SectionLabel("Connectivity tests")
            Text(
                if (usingFallback) {
                    "Fallback ${draft.host.ifBlank { "?" }}:${draft.port} → ${draft.calledAeTitle.ifBlank { "?" }}"
                } else {
                    "${draft.mwlHost.ifBlank { "?" }}:${draft.mwlPort} → ${draft.mwlCalledAeTitle.ifBlank { "?" }}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            QuietOutlinedButton(
                text = "Ping MWL host",
                onClick = onPing,
                modifier = Modifier.fillMaxWidth(),
                enabled = pingReady,
            )
            QuietOutlinedButton(
                text = "C-ECHO (MWL)",
                onClick = onEcho,
                modifier = Modifier.fillMaxWidth(),
                enabled = mwlReady,
            )
            if (!mwlReady) {
                Text(
                    "Fill MWL host, port, and called AE — or archive DIMSE as fallback — plus Local Calling AE.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DicomColors.Slate500,
                )
            }
            if (connectivityStatus.isNotBlank()) {
                StatusBanner(text = connectivityStatus, tone = connectivityTone(connectivityStatus))
            }
        }
        ForestButton(
            text = "Save MWL",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !locked,
        )
        Text(
            "Changes also save when you tap Back or leave Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = DicomColors.Slate500,
        )
    }
}

@Composable
private fun DimseDestinationFields(
    host: String,
    port: Int,
    calledAeTitle: String,
    locked: Boolean,
    onHostChange: (String) -> Unit,
    onPortChange: (Int) -> Unit,
    onCalledChange: (String) -> Unit,
) {
    DicomTextField(
        value = host,
        onValueChange = { if (!locked) onHostChange(it) },
        label = "Host / IP",
        enabled = !locked,
    )
    DicomTextField(
        value = port.toString(),
        onValueChange = { text ->
            if (!locked) {
                onPortChange(text.filter { it.isDigit() }.toIntOrNull() ?: port)
            }
        },
        label = "DIMSE port",
        enabled = !locked,
    )
    DicomTextField(
        value = calledAeTitle,
        onValueChange = { if (!locked) onCalledChange(it) },
        label = "Called AE Title",
        enabled = !locked,
    )
}

@Composable
private fun TlsSwitchRow(
    enabledLabel: String,
    disabledLabel: String,
    checked: Boolean,
    locked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (checked) enabledLabel else disabledLabel,
            style = MaterialTheme.typography.titleSmall,
        )
        Switch(
            checked = checked,
            onCheckedChange = { if (!locked) onCheckedChange(it) },
            enabled = !locked,
            colors = SwitchDefaults.colors(
                checkedTrackColor = DicomColors.Forest,
                checkedThumbColor = DicomColors.OnFill,
                uncheckedTrackColor = DicomColors.Hairline,
                uncheckedThumbColor = DicomColors.Slate500,
            ),
        )
    }
}

@Composable
private fun EhrIdentitySection(
    draft: PacsSettings,
    locked: Boolean,
    onChange: (PacsSettings) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        QuietOutlinedButton(text = "← Back & save", onClick = onBack)
        ScreenTitle(
            title = "EHR identity",
            subtitle = "Resolve demographics from the EPD via FHIR and/or HL7 façade. Pixels still go to PACS only.",
        )
        if (draft.ehrUsesCleartextHttp()) {
            StatusBanner(
                text = "Cleartext HTTP EHR URL — bearer tokens travel unprotected. Use HTTPS in pilots.",
                tone = StatusTone.Warn,
            )
        }
        SoftPanel {
            SectionLabel("Lookup order")
            listOf(
                IdentityLookupMode.FHIR_THEN_HL7 to "FHIR first, then HL7",
                IdentityLookupMode.HL7_THEN_FHIR to "HL7 first, then FHIR",
                IdentityLookupMode.FHIR_ONLY to "FHIR only",
                IdentityLookupMode.HL7_ONLY to "HL7 only",
            ).forEach { (mode, label) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = draft.identityLookupMode == mode,
                            onClick = { if (!locked) onChange(draft.copy(identityLookupMode = mode)) },
                            role = Role.RadioButton,
                            enabled = !locked,
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = draft.identityLookupMode == mode,
                        onClick = null,
                        enabled = !locked,
                        colors = RadioButtonDefaults.colors(selectedColor = DicomColors.Forest),
                    )
                    Text(label, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        SoftPanel {
            SectionLabel("FHIR R4")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (draft.fhirEnabled) "FHIR lookup enabled" else "FHIR lookup disabled",
                    style = MaterialTheme.typography.titleSmall,
                )
                Switch(
                    checked = draft.fhirEnabled,
                    onCheckedChange = { if (!locked) onChange(draft.copy(fhirEnabled = it)) },
                    enabled = !locked,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = DicomColors.Forest,
                        checkedThumbColor = DicomColors.OnFill,
                        uncheckedTrackColor = DicomColors.Hairline,
                        uncheckedThumbColor = DicomColors.Slate500,
                    ),
                )
            }
            DicomTextField(
                value = draft.fhirBaseUrl,
                onValueChange = { if (!locked) onChange(draft.copy(fhirBaseUrl = it)) },
                label = "FHIR base URL",
                enabled = !locked,
            )
            Text(
                "Example: https://ehr.hospital.local/fhir — GET Patient?identifier=",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            DicomTextField(
                value = draft.fhirBearerToken,
                onValueChange = { if (!locked) onChange(draft.copy(fhirBearerToken = it)) },
                label = "Bearer token (optional)",
                enabled = !locked,
                visualTransformation = PasswordVisualTransformation(),
            )
            Text(draft.fhirSummary(), style = MaterialTheme.typography.bodyMedium)
        }
        SoftPanel {
            SectionLabel("HL7 façade")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (draft.hl7Enabled) "HL7 lookup enabled" else "HL7 lookup disabled",
                    style = MaterialTheme.typography.titleSmall,
                )
                Switch(
                    checked = draft.hl7Enabled,
                    onCheckedChange = { if (!locked) onChange(draft.copy(hl7Enabled = it)) },
                    enabled = !locked,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = DicomColors.Forest,
                        checkedThumbColor = DicomColors.OnFill,
                        uncheckedTrackColor = DicomColors.Hairline,
                        uncheckedThumbColor = DicomColors.Slate500,
                    ),
                )
            }
            DicomTextField(
                value = draft.hl7BaseUrl,
                onValueChange = { if (!locked) onChange(draft.copy(hl7BaseUrl = it)) },
                label = "Façade base URL",
                enabled = !locked,
            )
            Text(
                "HTTPS only — no raw MLLP on the phone. See docs/connector for optional on-prem bridge.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            DicomTextField(
                value = draft.hl7BearerToken,
                onValueChange = { if (!locked) onChange(draft.copy(hl7BearerToken = it)) },
                label = "Bearer token (optional)",
                enabled = !locked,
                visualTransformation = PasswordVisualTransformation(),
            )
            Text(draft.hl7Summary(), style = MaterialTheme.typography.bodyMedium)
        }
        SoftPanel {
            SectionLabel("Operator lock")
            Text(
                "When locked, operators can capture but cannot change PACS/EHR settings (also set via MDM).",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (draft.adminConfigLocked) "Config locked for operators" else "Config editable",
                    style = MaterialTheme.typography.titleSmall,
                )
                Switch(
                    checked = draft.adminConfigLocked,
                    onCheckedChange = { if (!draft.managedByMdm) onChange(draft.copy(adminConfigLocked = it)) },
                    enabled = !draft.managedByMdm,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = DicomColors.Forest,
                        checkedThumbColor = DicomColors.OnFill,
                        uncheckedTrackColor = DicomColors.Hairline,
                        uncheckedThumbColor = DicomColors.Slate500,
                    ),
                )
            }
        }
        ForestButton(
            text = "Save",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !draft.managedByMdm,
        )
        Text(
            "Changes also save when you tap Back or leave Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = DicomColors.Slate500,
        )
    }
}

@Composable
private fun LoggingSection(
    draft: PacsSettings,
    logSummary: String,
    connectivityStatus: String,
    onEnabledChange: (Boolean) -> Unit,
    onDownloadLog: () -> Unit,
    onClearLog: () -> Unit,
    onExportAtna: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        QuietOutlinedButton(text = "← Back & save", onClick = onBack)
        ScreenTitle(
            title = "Logging",
            subtitle = "Diagnostic log for support. Off by default — turn on only when troubleshooting.",
        )
        SoftPanel {
            SectionLabel("Activation")
            Text(
                "Logging stays off until you enable it here. No diagnostic file is written while disabled.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (draft.loggingEnabled) "Logging enabled" else "Logging disabled",
                    style = MaterialTheme.typography.titleSmall,
                )
                Switch(
                    checked = draft.loggingEnabled,
                    onCheckedChange = onEnabledChange,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = DicomColors.Forest,
                        checkedThumbColor = DicomColors.OnFill,
                        uncheckedTrackColor = DicomColors.Hairline,
                        uncheckedThumbColor = DicomColors.Slate500,
                    ),
                )
            }
        }
        SoftPanel {
            SectionLabel("Export")
            Text(
                logSummary,
                style = MaterialTheme.typography.bodyMedium,
            )
            ForestButton(
                text = "Download log",
                onClick = onDownloadLog,
                modifier = Modifier.fillMaxWidth(),
            )
            QuietOutlinedButton(
                text = "Clear log",
                onClick = onClearLog,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Download opens the system save dialog (Files / Drive). The log may include hostnames and patient IDs used during troubleshooting.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate500,
            )
        }
        SoftPanel {
            SectionLabel("ATNA audit")
            Text(
                "Local audit stays on device. Export creates ATNA-style syslog lines for SIEM hand-off.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate700,
            )
            QuietOutlinedButton(
                text = "Export ATNA audit log",
                onClick = onExportAtna,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Export opens the system save dialog (Files / Drive / email). A local copy is also kept under app storage for MDM sync.",
                style = MaterialTheme.typography.bodySmall,
                color = DicomColors.Slate500,
            )
            if (connectivityStatus.isNotBlank() && connectivityStatus.contains("ATNA", ignoreCase = true)) {
                StatusBanner(text = connectivityStatus, tone = StatusTone.Info)
            }
        }
    }
}

private fun connectivityTone(status: String): StatusTone = when {
    status.contains("OK", ignoreCase = false) -> StatusTone.Success
    status.contains("failed", ignoreCase = true) ||
        status.contains("timed out", ignoreCase = true) ||
        status.contains("unreachable", ignoreCase = true) -> StatusTone.Error
    else -> StatusTone.Info
}
