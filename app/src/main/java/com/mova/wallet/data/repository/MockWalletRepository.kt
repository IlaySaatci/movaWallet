package com.mova.wallet.data.repository

import android.content.Context
import com.mova.wallet.data.dto.WalletDashboardDto
import com.mova.wallet.data.mapper.toDomain
import com.mova.wallet.domain.model.WalletDashboard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.IOException

class MockWalletRepository(
    private val context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true },
    @Volatile var mode: MockDataMode = MockDataMode.LOADED
) : WalletRepository {

    override suspend fun getDashboard(): Result<WalletDashboard> = withContext(Dispatchers.IO) {
        delay(600) // fake network so we can see loading
        when (mode) {
            MockDataMode.ERROR -> Result.failure(
                IOException("Unable to reach wallet service. Please try again.")
            )
            MockDataMode.LOADED -> loadAsset("mock_wallet.json")
            MockDataMode.EMPTY -> loadAsset("mock_wallet_empty.json")
        }
    }

    private fun loadAsset(fileName: String): Result<WalletDashboard> = runCatching {
        val raw = context.assets.open(fileName).bufferedReader().use { it.readText() }
        json.decodeFromString<WalletDashboardDto>(raw).toDomain()
    }
}
