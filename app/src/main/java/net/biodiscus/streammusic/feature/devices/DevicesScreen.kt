package net.biodiscus.streammusic.feature.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import net.biodiscus.streammusic.R
import net.biodiscus.streammusic.core.model.DeviceGroup
import net.biodiscus.streammusic.core.model.DeviceGroupColor
import net.biodiscus.streammusic.core.model.DeviceGroupIcon
import net.biodiscus.streammusic.core.model.DeviceGroupMember
import net.biodiscus.streammusic.core.model.DeviceProtocol
import net.biodiscus.streammusic.core.model.DeviceStreamStatus
import net.biodiscus.streammusic.core.model.NetworkDevice
import net.biodiscus.streammusic.core.model.StreamingDevice
import net.biodiscus.streammusic.core.model.groupIntoNetworkDevices
import net.biodiscus.streammusic.ui.ThemePreviews
import net.biodiscus.streammusic.ui.theme.StreamMusicTheme

@Composable
internal fun DevicesRoute(
    onSettingsClicked: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DevicesViewModel = hiltViewModel(),
) {
    val localNetworkPermission = rememberLocalNetworkPermission()
    if (!localNetworkPermission.isGranted) {
        LocalNetworkPermissionScreen(onAllowClicked = localNetworkPermission.request, modifier = modifier)
        return
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hidesSingleAppCapture by viewModel.hidesSingleAppCapture.collectAsStateWithLifecycle()
    val volumeLevels by viewModel.volumeLevels.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val recordAudioDeniedMessage = stringResource(R.string.devices_record_audio_denied)

    val startStreaming = rememberStreamStarter(
        hidesSingleAppCapture = hidesSingleAppCapture,
        onRecordAudioDenied = {
            coroutineScope.launch { snackbarHostState.showSnackbar(recordAudioDeniedMessage) }
        },
    )

    DevicesScreen(
        uiState = uiState,
        volumeLevels = volumeLevels,
        snackbarHostState = snackbarHostState,
        onDeviceClicked = viewModel::onDeviceClicked,
        onVolumeChanged = viewModel::onVolumeChanged,
        onProtocolChosen = viewModel::onProtocolChosen,
        onSaveGroupClicked = viewModel::onSaveGroupClicked,
        onGroupEdited = viewModel::onGroupEdited,
        onDeleteGroupClicked = viewModel::onDeleteGroupClicked,
        onGroupClicked = { group, streamingDeviceIds ->
            viewModel.onGroupClicked(group)
            if (!uiState.isStreaming) startStreaming(streamingDeviceIds)
        },
        onRefreshClicked = viewModel::onRefreshClicked,
        onSettingsClicked = onSettingsClicked,
        onContinueClicked = startStreaming,
        onStopClicked = viewModel::onStopClicked,
        modifier = modifier,
    )
}

@Composable
internal fun LocalNetworkPermissionScreen(
    onAllowClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.devices_permission_title), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.padding(8.dp))
        Text(stringResource(R.string.devices_permission_body), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.padding(12.dp))
        Button(onClick = onAllowClicked) { Text(stringResource(R.string.devices_permission_button)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DevicesScreen(
    uiState: DevicesUiState,
    volumeLevels: Map<String, Float>,
    snackbarHostState: SnackbarHostState,
    onDeviceClicked: (NetworkDevice) -> Unit,
    onVolumeChanged: (NetworkDevice, Float) -> Unit,
    onProtocolChosen: (NetworkDevice, DeviceProtocol) -> Unit,
    onSaveGroupClicked: (String, DeviceGroupIcon, DeviceGroupColor) -> Unit,
    onGroupEdited: (DeviceGroup, String, DeviceGroupIcon, List<DeviceGroupMember>) -> Unit,
    onDeleteGroupClicked: (DeviceGroup) -> Unit,
    onGroupClicked: (DeviceGroup, Set<String>) -> Unit,
    onRefreshClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    onContinueClicked: (Set<String>) -> Unit,
    onStopClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var protocolChoiceDeviceId by rememberSaveable { mutableStateOf<String?>(null) }
    var isSaveGroupDialogShown by rememberSaveable { mutableStateOf(false) }
    var editedGroupName by rememberSaveable { mutableStateOf<String?>(null) }
    var groupNameToDelete by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onRefreshClicked) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.devices_search_again))
                    }
                    IconButton(onClick = onSettingsClicked) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.devices_settings))
                    }
                },
            )
        },
        bottomBar = {
            ActionButtons(
                uiState = uiState,
                onSaveGroupClicked = { isSaveGroupDialogShown = true },
                onContinueClicked = onContinueClicked,
                onStopClicked = onStopClicked,
            )
        },
    ) { contentPadding ->
        Column(Modifier.padding(contentPadding)) {
            if (uiState is DevicesUiState.Searching) SearchingPlaceholder()
            if (uiState is DevicesUiState.DevicesFound) {
                DeviceList(
                    uiState = uiState,
                    volumeLevels = volumeLevels,
                    onDeviceClicked = onDeviceClicked,
                    onVolumeChanged = onVolumeChanged,
                    onChooseProtocolClicked = { device -> protocolChoiceDeviceId = device.id },
                    onGroupClicked = onGroupClicked,
                    onEditGroupClicked = { group -> editedGroupName = group.name },
                    onDeleteGroupClicked = { group -> groupNameToDelete = group.name },
                )
            }
        }
    }

    if (isSaveGroupDialogShown) {
        SaveGroupDialog(
            onSaveClicked = { name, icon, color ->
                onSaveGroupClicked(name, icon, color)
                isSaveGroupDialogShown = false
            },
            onDismiss = { isSaveGroupDialogShown = false },
        )
    }

    if (uiState is DevicesUiState.DevicesFound) {
        val groupToDelete = uiState.groups.firstOrNull { group -> group.name == groupNameToDelete }
        if (groupToDelete != null) {
            DeleteGroupDialog(
                group = groupToDelete,
                onConfirmed = {
                    onDeleteGroupClicked(groupToDelete)
                    groupNameToDelete = null
                },
                onDismiss = { groupNameToDelete = null },
            )
        }
    }

    if (uiState is DevicesUiState.DevicesFound) {
        val groupToEdit = uiState.groups.firstOrNull { group -> group.name == editedGroupName }
        if (groupToEdit != null) {
            EditGroupDialog(
                group = groupToEdit,
                protocolChoicesFor = uiState::protocolChoicesFor,
                onSaveClicked = { name, icon, members ->
                    onGroupEdited(groupToEdit, name, icon, members)
                    editedGroupName = null
                },
                onDismiss = { editedGroupName = null },
            )
        }
    }

    if (uiState is DevicesUiState.DevicesFound) {
        val deviceToChooseFor = uiState.devices.firstOrNull { device -> device.id == protocolChoiceDeviceId }
        if (deviceToChooseFor != null) {
            ProtocolChoiceDialog(
                device = deviceToChooseFor,
                protocolInUse = uiState.streamingOptionOf(deviceToChooseFor)?.protocol,
                onProtocolChosen = { protocol ->
                    onProtocolChosen(deviceToChooseFor, protocol)
                    protocolChoiceDeviceId = null
                },
                onDismiss = { protocolChoiceDeviceId = null },
            )
        }
    }
}

/** The save button is a smaller, secondary button next to the main stream button. */
@Composable
private fun ActionButtons(
    uiState: DevicesUiState,
    onSaveGroupClicked: () -> Unit,
    onContinueClicked: (Set<String>) -> Unit,
    onStopClicked: () -> Unit,
) {
    if (!uiState.hasStreamingButton()) return
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (uiState is DevicesUiState.DevicesFound && uiState.canSaveGroup) {
            SmallFloatingActionButton(
                onClick = onSaveGroupClicked,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Icon(Icons.Filled.CreateNewFolder, contentDescription = stringResource(R.string.devices_save_group))
            }
        }
        StreamingButton(uiState, onContinueClicked, onStopClicked)
    }
}

@Composable
private fun StreamingButton(
    uiState: DevicesUiState,
    onContinueClicked: (Set<String>) -> Unit,
    onStopClicked: () -> Unit,
) {
    if (uiState.isStreaming) {
        ExtendedFloatingActionButton(
            onClick = onStopClicked,
            icon = { Icon(Icons.Filled.Stop, contentDescription = null) },
            text = { Text(stringResource(R.string.devices_stop)) },
        )
    } else if (uiState is DevicesUiState.DevicesFound && uiState.selectedCount > 0) {
        ExtendedFloatingActionButton(
            onClick = { onContinueClicked(uiState.selectedStreamingDeviceIds) },
            icon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) },
            text = { Text(pluralStringResource(R.plurals.devices_continue, uiState.selectedCount, uiState.selectedCount)) },
        )
    }
}

@Composable
private fun SearchingPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.size(24.dp))
        Text(
            text = stringResource(R.string.devices_searching_title),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.size(8.dp))
        Text(
            text = stringResource(R.string.devices_searching_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DeviceList(
    uiState: DevicesUiState.DevicesFound,
    volumeLevels: Map<String, Float>,
    onDeviceClicked: (NetworkDevice) -> Unit,
    onVolumeChanged: (NetworkDevice, Float) -> Unit,
    onChooseProtocolClicked: (NetworkDevice) -> Unit,
    onGroupClicked: (DeviceGroup, Set<String>) -> Unit,
    onEditGroupClicked: (DeviceGroup) -> Unit,
    onDeleteGroupClicked: (DeviceGroup) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (uiState.showsGroups) {
            item(key = "groups-header") { SectionHeader(stringResource(R.string.devices_groups_header)) }
            items(items = uiState.groups, key = { group -> "group-${group.name}" }) { group ->
                val streamingDeviceIds = uiState.streamingOptionsOf(group).map { option -> option.id }.toSet()
                DeviceGroupRow(
                    group = group,
                    isOnNetwork = streamingDeviceIds.isNotEmpty(),
                    onPlayClicked = { onGroupClicked(group, streamingDeviceIds) },
                    onEditClicked = { onEditGroupClicked(group) },
                    onDeleteClicked = { onDeleteGroupClicked(group) },
                )
            }
            item(key = "devices-header") { SectionHeader(stringResource(R.string.devices_devices_header)) }
        }
        items(items = uiState.devices, key = { device -> device.id }) { device ->
            DeviceRow(
                device = device,
                isSelected = device.id in uiState.selectedDeviceIds,
                protocolInUse = uiState.streamingOptionOf(device)?.protocol,
                streamStatus = uiState.streamStatusByDeviceId[device.id],
                volumeLevel = if (uiState.canSetVolumeOf(device)) volumeLevels[device.id] ?: UNSET_VOLUME_LEVEL else null,
                onVolumeChanged = { level -> onVolumeChanged(device, level) },
                onClick = { onDeviceClicked(device) },
                onChooseProtocolClicked = { onChooseProtocolClicked(device) },
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
internal fun DeviceRow(
    device: NetworkDevice,
    isSelected: Boolean,
    protocolInUse: DeviceProtocol?,
    streamStatus: DeviceStreamStatus?,
    volumeLevel: Float?,
    onVolumeChanged: (Float) -> Unit,
    onClick: () -> Unit,
    onChooseProtocolClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val clickableModifier = if (device.canReceiveStream) Modifier.clickable(onClick = onClick) else Modifier
    val containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
    ListItem(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).then(clickableModifier),
        colors = ListItemDefaults.colors(containerColor = containerColor),
        leadingContent = { DeviceIcon(device, isSelected) },
        headlineContent = { Text(device.name) },
        supportingContent = { DeviceDetails(device, protocolInUse, streamStatus, volumeLevel, onVolumeChanged) },
        trailingContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (streamStatus != null) StreamStatusIcon(streamStatus)
                if (canChooseProtocol(device, streamStatus)) {
                    IconButton(onClick = onChooseProtocolClicked) {
                        Icon(Icons.Filled.Tune, contentDescription = stringResource(R.string.devices_choose_protocol))
                    }
                }
                Checkbox(checked = isSelected, onCheckedChange = null, enabled = device.canReceiveStream)
            }
        },
    )
}

@Composable
private fun DeviceIcon(device: NetworkDevice, isSelected: Boolean) {
    val circleColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val iconColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    val icon = if (device.canReceiveStream) Icons.Filled.Speaker else Icons.Filled.DevicesOther
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(circleColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = iconColor)
    }
}

@Composable
private fun DeviceDetails(
    device: NetworkDevice,
    protocolInUse: DeviceProtocol?,
    streamStatus: DeviceStreamStatus?,
    volumeLevel: Float?,
    onVolumeChanged: (Float) -> Unit,
) {
    Column {
        Text(deviceSubtitle(device, protocolInUse))
        if (streamStatus != null) {
            Text(streamStatusText(streamStatus), color = streamStatusColor(streamStatus))
        } else if (!device.canReceiveStream) {
            Text(stringResource(R.string.devices_discovery_only))
        }
        if (volumeLevel != null) VolumeSlider(volumeLevel, onVolumeChanged)
    }
}

@Composable
private fun VolumeSlider(level: Float, onLevelChanged: (Float) -> Unit) {
    val description = stringResource(R.string.devices_volume)
    Slider(
        value = level,
        onValueChange = onLevelChanged,
        modifier = Modifier.semantics { contentDescription = description },
    )
}

private fun deviceSubtitle(device: NetworkDevice, protocolInUse: DeviceProtocol?): String {
    val protocolNames = if (protocolInUse != null) {
        protocolInUse.displayName
    } else {
        device.protocols.joinToString(" · ") { protocol -> protocol.displayName }
    }
    return "$protocolNames · ${device.host}"
}

@Composable
private fun streamStatusColor(status: DeviceStreamStatus): Color =
    when (status) {
        DeviceStreamStatus.Connecting -> MaterialTheme.colorScheme.onSurfaceVariant
        DeviceStreamStatus.Streaming -> MaterialTheme.colorScheme.primary
        is DeviceStreamStatus.Failed -> MaterialTheme.colorScheme.error
    }

@Composable
private fun streamStatusText(status: DeviceStreamStatus): String =
    when (status) {
        DeviceStreamStatus.Connecting -> stringResource(R.string.devices_status_connecting)
        DeviceStreamStatus.Streaming -> stringResource(R.string.devices_status_playing)
        is DeviceStreamStatus.Failed -> stringResource(R.string.devices_status_failed, status.reason)
    }

@Composable
private fun StreamStatusIcon(status: DeviceStreamStatus) {
    when (status) {
        DeviceStreamStatus.Connecting -> CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
        DeviceStreamStatus.Streaming -> Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = MaterialTheme.colorScheme.primary)
        is DeviceStreamStatus.Failed -> Icon(Icons.Filled.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun ProtocolChoiceDialog(
    device: NetworkDevice,
    protocolInUse: DeviceProtocol?,
    onProtocolChosen: (DeviceProtocol) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.devices_choose_protocol_title, device.name)) },
        text = {
            Column {
                device.streamingOptions.forEach { option ->
                    ListItem(
                        modifier = Modifier.clickable { onProtocolChosen(option.protocol) },
                        headlineContent = { Text(option.protocol.displayName) },
                        trailingContent = { RadioButton(selected = option.protocol == protocolInUse, onClick = null) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.devices_choose_protocol_cancel)) }
        },
    )
}

@ThemePreviews
@Composable
private fun DevicesScreenPreview() {
    StreamMusicTheme {
        DevicesScreen(
            snackbarHostState = remember { SnackbarHostState() },
            volumeLevels = emptyMap(),
            onVolumeChanged = { _, _ -> },
            uiState = DevicesUiState.DevicesFound(
                devices = previewDevices.groupIntoNetworkDevices(),
                selectedDeviceIds = setOf("192.168.1.20", "192.168.1.30"),
                groups = listOf(previewGroup),
            ),
            onDeviceClicked = {},
            onProtocolChosen = { _, _ -> },
            onSaveGroupClicked = { _, _, _ -> },
            onGroupEdited = { _, _, _, _ -> },
            onDeleteGroupClicked = {},
            onGroupClicked = { _, _ -> },
            onRefreshClicked = {},
            onSettingsClicked = {},
            onContinueClicked = {},
            onStopClicked = {},
        )
    }
}

@ThemePreviews
@Composable
private fun DevicesScreenSearchingPreview() {
    StreamMusicTheme {
        DevicesScreen(
            snackbarHostState = remember { SnackbarHostState() },
            volumeLevels = emptyMap(),
            onVolumeChanged = { _, _ -> },
            uiState = DevicesUiState.Searching(),
            onDeviceClicked = {},
            onProtocolChosen = { _, _ -> },
            onSaveGroupClicked = { _, _, _ -> },
            onGroupEdited = { _, _, _, _ -> },
            onDeleteGroupClicked = {},
            onGroupClicked = { _, _ -> },
            onRefreshClicked = {},
            onSettingsClicked = {},
            onContinueClicked = {},
            onStopClicked = {},
        )
    }
}

@ThemePreviews
@Composable
private fun DevicesScreenStreamingPreview() {
    StreamMusicTheme {
        DevicesScreen(
            snackbarHostState = remember { SnackbarHostState() },
            volumeLevels = emptyMap(),
            onVolumeChanged = { _, _ -> },
            uiState = DevicesUiState.DevicesFound(
                devices = previewDevices.groupIntoNetworkDevices(),
                selectedDeviceIds = setOf("192.168.1.20", "192.168.1.30"),
                streamStatusByDeviceId = mapOf(
                    "192.168.1.20" to DeviceStreamStatus.Streaming,
                    "192.168.1.30" to DeviceStreamStatus.Failed("Connection refused"),
                ),
                isStreaming = true,
            ),
            onDeviceClicked = {},
            onProtocolChosen = { _, _ -> },
            onSaveGroupClicked = { _, _, _ -> },
            onGroupEdited = { _, _, _, _ -> },
            onDeleteGroupClicked = {},
            onGroupClicked = { _, _ -> },
            onRefreshClicked = {},
            onSettingsClicked = {},
            onContinueClicked = {},
            onStopClicked = {},
        )
    }
}

private val previewGroup = DeviceGroup(
    name = "Downstairs",
    icon = DeviceGroupIcon.FOLDER,
    color = DeviceGroupColor.TEAL,
    members = listOf(
        DeviceGroupMember("192.168.1.20", "Kitchen", DeviceProtocol.SONOS),
        DeviceGroupMember("192.168.1.30", "Living room TV", DeviceProtocol.CHROMECAST),
    ),
)

private val previewDevices = listOf(
    StreamingDevice("Kitchen", DeviceProtocol.SONOS, "192.168.1.20", 1400),
    StreamingDevice("Kitchen", DeviceProtocol.DLNA, "192.168.1.20", 1400),
    StreamingDevice("Living room TV", DeviceProtocol.CHROMECAST, "192.168.1.30", 8009),
    StreamingDevice("Fire TV Stick", DeviceProtocol.FIRE_TV, "192.168.1.40", 8009),
)
