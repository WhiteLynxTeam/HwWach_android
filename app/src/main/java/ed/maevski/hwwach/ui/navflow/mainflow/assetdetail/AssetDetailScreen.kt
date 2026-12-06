package ed.maevski.hwwach.ui.navflow.mainflow.assetdetail

import androidx.compose.ui.res.stringResource
import ed.maevski.hwwach.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ed.maevski.hwwach.domain.models.Asset
import ed.maevski.hwwach.ui.common.AssetLabels
import ed.maevski.hwwach.domain.models.AssetServerInfo
import ed.maevski.hwwach.ui.components.ImageGallery

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetDetailScreen(
    state: AssetDetailScreenState,
    onAction: (AssetDetailScreenAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.ui_asset_details)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(AssetDetailScreenAction.OnBackPressed) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = stringResource(R.string.ui_back))
                    }
                },
                actions = {
                    IconButton(
                        enabled = state.asset != null,
                        onClick = { onAction(AssetDetailScreenAction.EditClicked) },
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = stringResource(R.string.ui_edit))
                    }
                    IconButton(onClick = { onAction(AssetDetailScreenAction.DeleteClicked) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.ui_delete))
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.asset == null) {
                Text(
                    text = stringResource(R.string.ui_asset_not_found),
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.titleMedium
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    AssetInfoCard(asset = state.asset, serverInfo = state.serverInfo)

                    Spacer(modifier = Modifier.height(16.dp))

                    AssetRolesCard(state = state, onAction = onAction)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = stringResource(R.string.ui_photos),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    if (state.photos.isEmpty()) {
                        Text(
                            text = state.photoListMessage?.takeIf { state.asset?.serverUuid != null }
                                ?: stringResource(R.string.ui_no_attached_photos),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        ImageGallery(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp),
                            photos = state.photos,
                            onImageClick = { clientId -> onAction(AssetDetailScreenAction.PhotoClicked(clientId)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetInfoCard(asset: Asset, serverInfo: AssetServerInfo?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            DetailRow(label = stringResource(R.string.ui_asset_name), value = asset.name)
            DetailRow(label = stringResource(R.string.ui_category), value = asset.category ?: stringResource(R.string.ui_not_specified_f))
            DetailRow(label = stringResource(R.string.ui_asset_tag), value = asset.inventoryNum ?: stringResource(R.string.ui_not_specified))
            DetailRow(
                label = stringResource(R.string.ui_location),
                value = when (asset.locationKind) {
                    ed.maevski.hwwach.domain.models.AssetLocationKind.PLACE ->
                        asset.locationPath?.replace(" / ", " › ") ?: stringResource(R.string.ui_not_specified_n)
                    else -> asset.locationKind.title
                }
            )
            if (asset.status == ed.maevski.hwwach.domain.models.UploadStatusEnum.FAILED) {
                DetailRow(label = stringResource(R.string.ui_not_uploaded), value = asset.errorMessage ?: stringResource(R.string.ui_upload_failure_hint))
            } else if (asset.serverUuid == null) {
                DetailRow(label = stringResource(R.string.ui_uploading), value = stringResource(R.string.ui_waiting_network))
            }
            DetailRow(label = stringResource(R.string.ui_description), value = asset.description ?: stringResource(R.string.ui_no_description))
            val statusDisplay = when (asset.assetStatus) {
                ed.maevski.hwwach.domain.models.AssetStatusEnum.ACTIVE -> stringResource(R.string.ui_active_asset)
                ed.maevski.hwwach.domain.models.AssetStatusEnum.INACTIVE -> stringResource(R.string.ui_inactive_asset)
                ed.maevski.hwwach.domain.models.AssetStatusEnum.MAINTENANCE -> stringResource(R.string.ui_maintenance_asset)
                ed.maevski.hwwach.domain.models.AssetStatusEnum.REPAIR -> stringResource(R.string.ui_repair_asset)
                ed.maevski.hwwach.domain.models.AssetStatusEnum.DECOMMISSIONED -> stringResource(R.string.ui_decommissioned_asset)
                ed.maevski.hwwach.domain.models.AssetStatusEnum.LOST -> stringResource(R.string.ui_lost_asset)
                null -> stringResource(R.string.ui_not_specified)
            }
            // с сервера — свежий учётный статус и техническое состояние; офлайн — локальный статус
            DetailRow(label = stringResource(R.string.ui_status), value = serverInfo?.let { AssetLabels.accounting(it.accountingStatus) } ?: statusDisplay)
            serverInfo?.let {
                DetailRow(label = stringResource(R.string.ui_condition), value = AssetLabels.condition(it.condition))
                if (it.inRepairOverdue) {
                    DetailRow(label = stringResource(R.string.ui_repair), value = stringResource(R.string.ui_repair_overdue))
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
