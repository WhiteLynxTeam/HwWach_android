package ed.maevski.hwwach.data.mappers

import ed.maevski.hwwach.data.remote.model.asset.AssetDto
import ed.maevski.hwwach.domain.models.Asset
import ed.maevski.hwwach.domain.models.AssetLocationKind
import ed.maevski.hwwach.domain.models.AssetStatusEnum
import ed.maevski.hwwach.domain.models.ModerationStatusEnum
import ed.maevski.hwwach.domain.models.UploadStatusEnum
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

class AssetDtoToDomainMapper @Inject constructor() {
    fun map(dto: AssetDto): Asset {
        return Asset(
            // карточки, заведённые не с телефона (панель администратора), приходят без client_id
            clientId = (dto.clientId as String?) ?: dto.uuid,
            serverUuid = dto.uuid,
            name = dto.name ?: "",
            category = dto.category,
            categoryUuid = dto.categoryUuid,
            inventoryNum = dto.inventoryNum,
            description = dto.description,
            assetStatus = AssetStatusEnum.fromServer(dto.accountingStatus),
            moderationStatus = ModerationStatusEnum.SYNCED,
            adminComment = dto.adminComment,
            createdAt = parseIsoDate(dto.createdAt),
            updatedAt = parseIsoDate(dto.updatedAt),
            localCreatedAt = System.currentTimeMillis(),
            lastUpdatedLocally = System.currentTimeMillis(),
            status = UploadStatusEnum.SYNCED,
            locationKind = AssetLocationKind.fromServer(dto.locationKind),
            locationId = dto.locationId,
            locationPath = dto.locationPath,
        )
    }

    private fun parseIsoDate(dateString: String?): Long? {
        if (dateString.isNullOrBlank()) return null
        val normalized = dateString.replace(Regex("""\.(\d+)(?=Z|[+-])""")) {
            "." + it.groupValues[1].take(3).padEnd(3, '0')
        }
        val pattern = if ('.' in normalized) "yyyy-MM-dd'T'HH:mm:ss.SSSXXX" else "yyyy-MM-dd'T'HH:mm:ssXXX"
        return runCatching { SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(normalized)?.time }.getOrNull()
    }
}
