package com.leessmin.wallet.data.backup

import com.leessmin.wallet.data.local.DailyBalanceEntity
import com.leessmin.wallet.data.repository.SettingsRepository
import com.leessmin.wallet.data.repository.WalletRepository
import com.leessmin.wallet.data.repository.WalletSettings
import java.time.Instant
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

class WalletBackupRepository(
    private val walletRepository: WalletRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend fun exportJson(): String {
        val settings = settingsRepository.settings.value
        val balances = walletRepository.allBalances()
        return JSONObject()
            .put("format", FORMAT_NAME)
            .put("version", FORMAT_VERSION)
            .put("exportedAt", Instant.now().toString())
            .put("settings", settings.toJson())
            .put("dailyBalances", JSONArray().apply {
                balances.forEach { balance ->
                    put(JSONObject()
                        .put("date", balance.date)
                        .put("remaining", balance.remaining)
                        .put("spent", balance.spent ?: JSONObject.NULL))
                }
            })
            .toString(2)
    }

    suspend fun importJson(json: String): Int {
        val parsed = parseBackup(json)
        walletRepository.replaceBalances(parsed.balances)
        settingsRepository.replaceSettings(parsed.settings)
        return parsed.balances.size
    }

    private fun parseBackup(json: String): WalletBackup {
        val root = JSONObject(json)
        require(root.getString("format") == FORMAT_NAME) { "这不是钱包应用的数据备份文件。" }
        require(root.getInt("version") == FORMAT_VERSION) { "备份文件版本不受支持。" }

        val settingsJson = root.getJSONObject("settings")
        val settings = WalletSettings(
            payday = settingsJson.requiredInt("payday").also { require(it in 1..31) },
            cycleBudget = settingsJson.requiredDouble("cycleBudget").also { require(it >= 0.0) },
            dailyBalanceReminderEnabled = settingsJson.requiredBoolean("dailyBalanceReminderEnabled"),
            dailyBalanceReminderHour = settingsJson.requiredInt("dailyBalanceReminderHour").also { require(it in 0..23) },
            dailyBalanceReminderMinute = settingsJson.requiredInt("dailyBalanceReminderMinute").also { require(it in 0..59) },
            updateBalanceReminderEnabled = settingsJson.requiredBoolean("updateBalanceReminderEnabled"),
            updateBalanceReminderHour = settingsJson.requiredInt("updateBalanceReminderHour").also { require(it in 0..23) },
            updateBalanceReminderMinute = settingsJson.requiredInt("updateBalanceReminderMinute").also { require(it in 0..59) }
        )

        val balancesJson = root.getJSONArray("dailyBalances")
        val balances = ArrayList<DailyBalanceEntity>(balancesJson.length())
        val dates = HashSet<String>()
        for (index in 0 until balancesJson.length()) {
            val item = balancesJson.getJSONObject(index)
            val date = item.getString("date")
            LocalDate.parse(date)
            require(dates.add(date)) { "备份文件中存在重复日期：$date" }
            val remaining = item.requiredDouble("remaining")
            require(remaining >= 0.0) { "余额不能小于 0。" }
            val spent = if (item.isNull("spent")) null else item.requiredDouble("spent")
            balances += DailyBalanceEntity(date = date, remaining = remaining, spent = spent)
        }
        return WalletBackup(settings, balances)
    }

    private fun WalletSettings.toJson() = JSONObject()
        .put("payday", payday)
        .put("cycleBudget", cycleBudget)
        .put("dailyBalanceReminderEnabled", dailyBalanceReminderEnabled)
        .put("dailyBalanceReminderHour", dailyBalanceReminderHour)
        .put("dailyBalanceReminderMinute", dailyBalanceReminderMinute)
        .put("updateBalanceReminderEnabled", updateBalanceReminderEnabled)
        .put("updateBalanceReminderHour", updateBalanceReminderHour)
        .put("updateBalanceReminderMinute", updateBalanceReminderMinute)

    private fun JSONObject.requiredInt(name: String): Int {
        val value = get(name) as? Number ?: error("字段 $name 必须是整数。")
        val doubleValue = value.toDouble()
        require(doubleValue.isFinite() && doubleValue % 1.0 == 0.0 && doubleValue in Int.MIN_VALUE.toDouble()..Int.MAX_VALUE.toDouble()) {
            "字段 $name 必须是整数。"
        }
        return doubleValue.toInt()
    }

    private fun JSONObject.requiredDouble(name: String): Double {
        val value = (get(name) as? Number)?.toDouble() ?: error("字段 $name 必须是数字。")
        require(value.isFinite()) { "字段 $name 必须是有效数字。" }
        return value
    }

    private fun JSONObject.requiredBoolean(name: String): Boolean =
        get(name) as? Boolean ?: error("字段 $name 必须是布尔值。")

    private data class WalletBackup(
        val settings: WalletSettings,
        val balances: List<DailyBalanceEntity>
    )

    private companion object {
        const val FORMAT_NAME = "wallet-backup"
        const val FORMAT_VERSION = 1
    }
}
