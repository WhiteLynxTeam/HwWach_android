package ed.maevski.hwwach.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ed.maevski.hwwach.R
import ed.maevski.hwwach.domain.models.AckStatus

object AssetLabels {
    @Composable
    fun accounting(code: String?): String = stringResource(when (code) {
        "in_use" -> R.string.ui_active_asset
        "in_stock" -> R.string.ui_in_stock
        "repair" -> R.string.ui_repair_asset
        "lost" -> R.string.ui_lost_asset
        "decommissioned" -> R.string.ui_decommissioned_asset
        else -> R.string.ui_not_specified
    })

    @Composable
    fun condition(code: String?): String = stringResource(when (code) {
        "ok" -> R.string.ui_condition_ok
        "needs_attention" -> R.string.ui_needs_attention
        "faulty" -> R.string.ui_faulty
        "unusable" -> R.string.ui_unusable
        else -> R.string.ui_not_specified_n
    })

    @Composable
    fun ack(status: AckStatus): String = stringResource(when (status) {
        AckStatus.PENDING -> R.string.ui_ack_pending
        AckStatus.ACCEPTED -> R.string.ui_ack_accepted
        AckStatus.DISPUTED -> R.string.ui_ack_disputed
    })
}
