package com.example.data.repository

import com.example.data.local.CloudNoteDao
import com.example.data.local.CloudOtpDao
import com.example.data.local.CloudPhoneDao
import com.example.data.local.CustomCloudAppDao
import com.example.data.local.InstalledVirtualAppDao
import com.example.data.local.WorkspacePrefs
import com.example.data.model.CloudNoteEntity
import com.example.data.model.CloudOtpMessageEntity
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.CountryCatalog
import com.example.data.model.CountryProfile
import com.example.data.model.CustomCloudAppEntity
import com.example.data.model.DeviceCatalog
import com.example.data.model.DeviceTemplate
import com.example.data.model.InstalledVirtualAppEntity
import com.example.data.model.NumberRangeOption
import com.example.data.model.PerformanceProfile
import com.example.data.model.PlayStoreCatalogItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class CloudPhoneRepository(
    private val phoneDao: CloudPhoneDao,
    private val noteDao: CloudNoteDao,
    private val appDao: CustomCloudAppDao,
    private val installedAppDao: InstalledVirtualAppDao? = null,
    private val otpDao: CloudOtpDao? = null,
    private val workspacePrefs: WorkspacePrefs? = null
) {
    val allPhones: Flow<List<CloudPhoneEntity>> = phoneDao.observeAllPhones()
    val miniDesktopPhones: Flow<List<CloudPhoneEntity>> = phoneDao.observeMiniDesktopPhones()
    val customCloudApps: Flow<List<CustomCloudAppEntity>> = appDao.observeAllApps()

    fun observePhone(phoneId: Long): Flow<CloudPhoneEntity?> =
        phoneDao.observePhoneById(phoneId)

    fun observeNotes(phoneId: Long): Flow<List<CloudNoteEntity>> =
        noteDao.observeNotesForPhone(phoneId)

    fun observeInstalledApps(phoneId: Long): Flow<List<InstalledVirtualAppEntity>> =
        installedAppDao?.observeForPhone(phoneId) ?: flowOf(emptyList())

    fun observeOtpMessages(phoneId: Long): Flow<List<CloudOtpMessageEntity>> =
        otpDao?.observeForPhone(phoneId) ?: flowOf(emptyList())

    suspend fun ensureSeeded() {
        val alreadySeeded = workspacePrefs?.hasSeededInitial == true
        if (!alreadySeeded && phoneDao.getCount() == 0) {
            val infinix = DeviceCatalog.findById("infinix_gt20_pro")
            val realme = DeviceCatalog.findById("realme_gt6t")
            val bd = CountryCatalog.findByCode("BD")
            val bdRange = bd.ranges.first()
            val us = CountryCatalog.findByCode("US")
            val usRange = us.ranges.first()
            val now = System.currentTimeMillis()
            val insertedIds = phoneDao.insertAll(
                listOf(
                    CloudPhoneEntity(
                        name = "Infinix Node 01",
                        brand = infinix.brand.id,
                        modelId = infinix.id,
                        modelName = infinix.modelName,
                        osSkin = infinix.brand.osSkin,
                        androidVersion = infinix.brand.androidVersion,
                        ramGb = 12,
                        storageGb = 256,
                        performanceMode = PerformanceProfile.SMOOTH_120.id,
                        isRunning = true,
                        isMiniDesktopOpen = true,
                        miniX = 16f,
                        miniY = 16f,
                        wallpaperKey = infinix.brand.defaultWallpaperKey,
                        countryCode = bd.code,
                        countryName = bd.name,
                        countryFlag = bd.flag,
                        dialCode = bd.dialCode,
                        numberRange = bdRange.label,
                        phoneNumber = CountryCatalog.generatePhoneNumber(bd, bdRange),
                        createdAt = now
                    ),
                    CloudPhoneEntity(
                        name = "Realme Node 02",
                        brand = realme.brand.id,
                        modelId = realme.id,
                        modelName = realme.modelName,
                        osSkin = realme.brand.osSkin,
                        androidVersion = realme.brand.androidVersion,
                        ramGb = 12,
                        storageGb = 256,
                        performanceMode = PerformanceProfile.SMOOTH_120.id,
                        isRunning = true,
                        isMiniDesktopOpen = true,
                        miniX = 212f,
                        miniY = 16f,
                        wallpaperKey = realme.brand.defaultWallpaperKey,
                        countryCode = us.code,
                        countryName = us.name,
                        countryFlag = us.flag,
                        dialCode = us.dialCode,
                        numberRange = usRange.label,
                        phoneNumber = CountryCatalog.generatePhoneNumber(us, usRange),
                        createdAt = now - 1000L
                    )
                )
            )
            insertedIds.forEach { phoneId ->
                seedStarterPlayAppsForPhone(phoneId)
            }
            workspacePrefs?.hasSeededInitial = true
        } else if (phoneDao.getCount() > 0 && workspacePrefs?.hasSeededInitial == false) {
            workspacePrefs.hasSeededInitial = true
        }

        if (appDao.getCount() == 0) {
            appDao.insertAll(
                listOf(
                    CustomCloudAppEntity(
                        name = "YouTube",
                        url = "https://m.youtube.com",
                        category = "Media",
                        badgeColorHex = 0xFFFF3D57
                    ),
                    CustomCloudAppEntity(
                        name = "Google",
                        url = "https://www.google.com",
                        category = "Search",
                        badgeColorHex = 0xFF00E5FF
                    ),
                    CustomCloudAppEntity(
                        name = "Wikipedia",
                        url = "https://en.m.wikipedia.org",
                        category = "Reference",
                        badgeColorHex = 0xFF7C4DFF
                    ),
                    CustomCloudAppEntity(
                        name = "DuckDuckGo",
                        url = "https://duckduckgo.com",
                        category = "Privacy",
                        badgeColorHex = 0xFFFFC400
                    )
                )
            )
        }
    }

    private suspend fun seedStarterPlayAppsForPhone(phoneId: Long) {
        val dao = installedAppDao ?: return
        val defaults = DeviceCatalog.playStoreCatalog.take(3).map { item ->
            InstalledVirtualAppEntity(
                phoneId = phoneId,
                appKey = item.appKey,
                name = item.name,
                url = item.url,
                category = item.category,
                badgeColorHex = item.badgeColorHex
            )
        }
        dao.insertAll(defaults)
    }

    suspend fun cloneCloudPhone(
        sourcePhoneId: Long,
        copyCount: Int = 1,
        enableMirrorSync: Boolean = true,
        openInMiniDesktop: Boolean = true
    ): List<Long> {
        val source = phoneDao.getPhoneById(sourcePhoneId) ?: return emptyList()
        val clamped = copyCount.coerceIn(DeviceCatalog.MIN_BATCH_COUNT, DeviceCatalog.MAX_BATCH_COUNT)
        val groupId = source.syncGroupId ?: "sync_${source.id}"

        if (enableMirrorSync && (source.syncGroupId != groupId || !source.isMirrorSyncEnabled)) {
            phoneDao.setSyncGroup(source.id, groupId)
        }

        val country = CountryCatalog.findByCode(source.countryCode)
        val range = CountryCatalog.findRange(country, source.numberRange)

        val existingTotal = phoneDao.getCount()
        var currentMiniCount = phoneDao.getOpenMiniDesktopCount()
        val now = System.currentTimeMillis()

        val clones = (1..clamped).map { idx ->
            val canOpenMini = openInMiniDesktop &&
                currentMiniCount < DeviceCatalog.MAX_ACTIVE_MINI_DESKTOPS
            if (canOpenMini) {
                currentMiniCount++
            }
            val number = existingTotal + idx
            source.copy(
                id = 0,
                name = "${source.name} Copy #${number.toString().padStart(2, '0')}",
                isRunning = true,
                isMiniDesktopOpen = canOpenMini,
                miniX = (source.miniX + idx * 34f).coerceAtMost(240f),
                miniY = (source.miniY + idx * 42f).coerceAtMost(280f),
                clonedFromPhoneId = source.id,
                syncGroupId = if (enableMirrorSync) groupId else null,
                isMirrorSyncEnabled = enableMirrorSync,
                countryCode = country.code,
                countryName = country.name,
                countryFlag = country.flag,
                dialCode = country.dialCode,
                numberRange = range.label,
                phoneNumber = CountryCatalog.generatePhoneNumber(country, range),
                createdAt = now + idx
            )
        }

        val insertedIds = phoneDao.insertAll(clones)

        val sourceApps = installedAppDao?.getForPhoneOnce(source.id).orEmpty()
        val sourceNotes = noteDao.getNotesForPhoneOnce(source.id)
        val sourceOtps = otpDao?.getForPhoneOnce(source.id).orEmpty()

        insertedIds.forEach { cloneId ->
            if (sourceApps.isNotEmpty()) {
                installedAppDao?.insertAll(
                    sourceApps.map { app -> app.copy(id = 0, phoneId = cloneId) }
                )
            }
            if (sourceNotes.isNotEmpty()) {
                noteDao.insertAll(
                    sourceNotes.map { note -> note.copy(id = 0, phoneId = cloneId) }
                )
            }
            if (sourceOtps.isNotEmpty()) {
                otpDao?.insertAll(
                    sourceOtps.map { otp -> otp.copy(id = 0, phoneId = cloneId) }
                )
            }
        }

        workspacePrefs?.hasSeededInitial = true
        return insertedIds
    }

    suspend fun setMirrorSyncEnabled(phoneId: Long, enabled: Boolean) {
        val phone = phoneDao.getPhoneById(phoneId) ?: return
        if (enabled && phone.syncGroupId == null) {
            phoneDao.setSyncGroup(phoneId, "sync_${phone.clonedFromPhoneId ?: phone.id}")
        } else {
            phoneDao.setMirrorSyncEnabled(phoneId, enabled)
        }
    }

    private suspend fun resolveSyncedTargetIds(phoneId: Long): List<Long> {
        val phone = phoneDao.getPhoneById(phoneId) ?: return listOf(phoneId)
        val groupId = phone.syncGroupId
        if (!phone.isMirrorSyncEnabled || groupId.isNullOrBlank()) {
            return listOf(phoneId)
        }
        val groupIds = phoneDao.getSyncedGroupPhones(groupId).map { it.id }
        return if (groupIds.contains(phoneId)) groupIds else (groupIds + phoneId)
    }

    suspend fun updateCountryAndRange(
        phoneId: Long,
        country: CountryProfile,
        range: NumberRangeOption
    ): String {
        val primaryNumber = CountryCatalog.generatePhoneNumber(country, range)
        val phone = phoneDao.getPhoneById(phoneId)
        val groupId = phone?.syncGroupId
        if (phone != null && phone.isMirrorSyncEnabled && !groupId.isNullOrBlank()) {
            phoneDao.updateCountryRegionForSyncGroup(
                groupId = groupId,
                countryCode = country.code,
                countryName = country.name,
                countryFlag = country.flag,
                dialCode = country.dialCode,
                numberRange = range.label
            )
            val synced = phoneDao.getSyncedGroupPhones(groupId)
            synced.forEach { target ->
                val num = if (target.id == phoneId) primaryNumber else CountryCatalog.generatePhoneNumber(country, range)
                phoneDao.updateCountryAndNumber(
                    phoneId = target.id,
                    countryCode = country.code,
                    countryName = country.name,
                    countryFlag = country.flag,
                    dialCode = country.dialCode,
                    numberRange = range.label,
                    phoneNumber = num
                )
            }
        } else {
            phoneDao.updateCountryAndNumber(
                phoneId = phoneId,
                countryCode = country.code,
                countryName = country.name,
                countryFlag = country.flag,
                dialCode = country.dialCode,
                numberRange = range.label,
                phoneNumber = primaryNumber
            )
        }
        return primaryNumber
    }

    suspend fun regeneratePhoneNumber(phoneId: Long): String? {
        val phone = phoneDao.getPhoneById(phoneId) ?: return null
        val country = CountryCatalog.findByCode(phone.countryCode)
        val range = CountryCatalog.findRange(country, phone.numberRange)
        val newNumber = CountryCatalog.generatePhoneNumber(country, range)
        phoneDao.updateCountryAndNumber(
            phoneId = phoneId,
            countryCode = country.code,
            countryName = country.name,
            countryFlag = country.flag,
            dialCode = country.dialCode,
            numberRange = range.label,
            phoneNumber = newNumber
        )
        return newNumber
    }

    suspend fun sendAccountOtp(
        phoneId: Long,
        accountName: String,
        serviceName: String
    ): String? {
        val phone = phoneDao.getPhoneById(phoneId) ?: return null
        val country = CountryCatalog.findByCode(phone.countryCode)
        val cleanAccount = accountName.trim().ifBlank {
            "${phone.name.lowercase().replace(" ", "")}@cloud.local"
        }
        val cleanService = serviceName.trim().ifBlank { "Cloud Account" }
        val otpCode = CountryCatalog.generateOtpCode()

        phoneDao.updateAccountStatus(phoneId, cleanAccount, false)

        val messageBody = "[$cleanService] Your verification OTP for ${country.flag} ${phone.phoneNumber} ($cleanAccount) is $otpCode. Valid for 10 mins."
        val targets = resolveSyncedTargetIds(phoneId)
        targets.forEach { targetId ->
            val targetPhone = phoneDao.getPhoneById(targetId) ?: phone
            otpDao?.insert(
                CloudOtpMessageEntity(
                    phoneId = targetId,
                    sender = "$cleanService Verify",
                    serviceName = cleanService,
                    otpCode = otpCode,
                    messageBody = messageBody,
                    countryFlag = country.flag,
                    countryName = country.name,
                    recipientNumber = targetPhone.phoneNumber,
                    isVerified = false
                )
            )
        }
        return otpCode
    }

    suspend fun verifyAccountOtp(phoneId: Long, otpInput: String): Boolean {
        val cleanOtp = otpInput.trim()
        if (cleanOtp.length < 4) return false
        val dao = otpDao ?: return false
        val phone = phoneDao.getPhoneById(phoneId) ?: return false
        val matches = dao.getForPhoneOnce(phoneId).any { it.otpCode == cleanOtp }
        if (!matches) return false

        val targets = resolveSyncedTargetIds(phoneId)
        targets.forEach { targetId ->
            dao.markOtpVerified(targetId, cleanOtp)
            val target = phoneDao.getPhoneById(targetId) ?: phone
            val handle = target.accountName.ifBlank { phone.accountName.ifBlank { target.phoneNumber } }
            phoneDao.updateAccountStatus(targetId, handle, true)
        }
        return true
    }

    suspend fun installPlayStoreApp(phoneId: Long, item: PlayStoreCatalogItem) {
        val dao = installedAppDao ?: return
        val targets = resolveSyncedTargetIds(phoneId)
        targets.forEach { targetId ->
            if (dao.isInstalled(targetId, item.appKey) == 0) {
                dao.insert(
                    InstalledVirtualAppEntity(
                        phoneId = targetId,
                        appKey = item.appKey,
                        name = item.name,
                        url = item.url,
                        category = item.category,
                        badgeColorHex = item.badgeColorHex
                    )
                )
            }
        }
    }

    suspend fun uninstallPlayStoreApp(phoneId: Long, appKey: String) {
        val dao = installedAppDao ?: return
        val targets = resolveSyncedTargetIds(phoneId)
        targets.forEach { targetId ->
            dao.uninstall(targetId, appKey)
        }
    }

    suspend fun createCloudPhoneBatch(
        template: DeviceTemplate,
        batchCount: Int,
        namePrefix: String,
        ramGb: Int,
        performanceMode: PerformanceProfile,
        openInMiniDesktop: Boolean,
        country: CountryProfile = CountryCatalog.defaultCountry(),
        numberRange: NumberRangeOption = country.ranges.first()
    ): List<Long> {
        val clampedCount = batchCount.coerceIn(
            DeviceCatalog.MIN_BATCH_COUNT,
            DeviceCatalog.MAX_BATCH_COUNT
        )
        val existingTotal = phoneDao.getCount()
        var currentMiniCount = phoneDao.getOpenMiniDesktopCount()
        val now = System.currentTimeMillis()
        val prefix = namePrefix.trim().ifBlank { template.brand.displayName }

        val toInsert = (1..clampedCount).map { idx ->
            val canOpenMini = openInMiniDesktop &&
                currentMiniCount < DeviceCatalog.MAX_ACTIVE_MINI_DESKTOPS
            if (canOpenMini) {
                currentMiniCount++
            }
            val number = existingTotal + idx
            val offsetIndex = (idx - 1)
            CloudPhoneEntity(
                name = "$prefix #${number.toString().padStart(2, '0')}",
                brand = template.brand.id,
                modelId = template.id,
                modelName = template.modelName,
                osSkin = template.brand.osSkin,
                androidVersion = template.brand.androidVersion,
                ramGb = ramGb,
                storageGb = template.defaultStorageGb,
                performanceMode = performanceMode.id,
                isRunning = true,
                isMiniDesktopOpen = canOpenMini,
                miniX = 18f + (offsetIndex * 28f),
                miniY = 18f + (offsetIndex * 36f),
                wallpaperKey = template.brand.defaultWallpaperKey,
                countryCode = country.code,
                countryName = country.name,
                countryFlag = country.flag,
                dialCode = country.dialCode,
                numberRange = numberRange.label,
                phoneNumber = CountryCatalog.generatePhoneNumber(country, numberRange),
                createdAt = now + idx
            )
        }
        val ids = phoneDao.insertAll(toInsert)
        ids.forEach { phoneId -> seedStarterPlayAppsForPhone(phoneId) }
        workspacePrefs?.hasSeededInitial = true
        return ids
    }

    suspend fun getPhoneById(id: Long): CloudPhoneEntity? = phoneDao.getPhoneById(id)

    suspend fun openInMiniDesktop(phoneId: Long): Boolean {
        val phone = phoneDao.getPhoneById(phoneId) ?: return false
        if (phone.isMiniDesktopOpen) return true
        val openCount = phoneDao.getOpenMiniDesktopCount()
        if (openCount >= DeviceCatalog.MAX_ACTIVE_MINI_DESKTOPS) {
            return false
        }
        phoneDao.setMiniDesktopOpen(phoneId, true)
        return true
    }

    suspend fun closeMiniDesktop(phoneId: Long) {
        phoneDao.setMiniDesktopOpen(phoneId, false)
    }

    suspend fun updateMiniPosition(phoneId: Long, x: Float, y: Float) {
        phoneDao.updateMiniPosition(phoneId, x, y)
    }

    suspend fun setRunning(phoneId: Long, running: Boolean) {
        phoneDao.setRunning(phoneId, running)
        if (!running) {
            phoneDao.setMiniDesktopOpen(phoneId, false)
        }
    }

    suspend fun updateActiveApp(phoneId: Long, appId: String) {
        val phone = phoneDao.getPhoneById(phoneId)
        val groupId = phone?.syncGroupId
        if (phone != null && phone.isMirrorSyncEnabled && !groupId.isNullOrBlank()) {
            phoneDao.updateActiveAppForSyncGroup(groupId, appId)
        } else {
            phoneDao.updateActiveApp(phoneId, appId)
        }
    }

    suspend fun launchBrowserUrl(phoneId: Long, url: String) {
        val phone = phoneDao.getPhoneById(phoneId)
        val groupId = phone?.syncGroupId
        if (phone != null && phone.isMirrorSyncEnabled && !groupId.isNullOrBlank()) {
            phoneDao.launchBrowserUrlForSyncGroup(groupId, url)
        } else {
            phoneDao.launchBrowserUrl(phoneId, url)
        }
    }

    suspend fun updateBrowserUrlOnly(phoneId: Long, url: String) {
        val phone = phoneDao.getPhoneById(phoneId)
        val groupId = phone?.syncGroupId
        if (phone != null && phone.isMirrorSyncEnabled && !groupId.isNullOrBlank()) {
            phoneDao.updateBrowserUrlOnlyForSyncGroup(groupId, url)
        } else {
            phoneDao.updateBrowserUrlOnly(phoneId, url)
        }
    }

    suspend fun updatePerformanceMode(phoneId: Long, mode: PerformanceProfile) {
        val phone = phoneDao.getPhoneById(phoneId)
        val groupId = phone?.syncGroupId
        if (phone != null && phone.isMirrorSyncEnabled && !groupId.isNullOrBlank()) {
            phoneDao.updatePerformanceModeForSyncGroup(groupId, mode.id)
        } else {
            phoneDao.updatePerformanceMode(phoneId, mode.id)
        }
    }

    suspend fun updateWallpaper(phoneId: Long, key: String, customUri: String?) {
        val phone = phoneDao.getPhoneById(phoneId)
        val groupId = phone?.syncGroupId
        if (phone != null && phone.isMirrorSyncEnabled && !groupId.isNullOrBlank()) {
            phoneDao.updateWallpaperForSyncGroup(groupId, key, customUri)
        } else {
            phoneDao.updateWallpaper(phoneId, key, customUri)
        }
    }

    suspend fun deletePhone(phoneId: Long) {
        noteDao.deleteNotesForPhone(phoneId)
        installedAppDao?.deleteAllForPhone(phoneId)
        otpDao?.deleteAllForPhone(phoneId)
        phoneDao.deleteById(phoneId)
    }

    suspend fun addNote(phoneId: Long, title: String, content: String) {
        if (title.isBlank() && content.isBlank()) return
        val targets = resolveSyncedTargetIds(phoneId)
        targets.forEach { targetId ->
            noteDao.insertNote(
                CloudNoteEntity(
                    phoneId = targetId,
                    title = title.trim().ifBlank { "Quick Note" },
                    content = content.trim()
                )
            )
        }
    }

    suspend fun deleteNote(noteId: Long) {
        noteDao.deleteNoteById(noteId)
    }

    suspend fun addCustomCloudApp(name: String, url: String, category: String, badgeColorHex: Long) {
        val normalizedUrl = if (url.startsWith("http://") || url.startsWith("https://")) {
            url.trim()
        } else {
            "https://${url.trim()}"
        }
        appDao.insert(
            CustomCloudAppEntity(
                name = name.trim(),
                url = normalizedUrl,
                category = category.trim().ifBlank { "Web App" },
                badgeColorHex = badgeColorHex
            )
        )
    }

    suspend fun deleteCustomCloudApp(id: Long) {
        appDao.deleteById(id)
    }
}
