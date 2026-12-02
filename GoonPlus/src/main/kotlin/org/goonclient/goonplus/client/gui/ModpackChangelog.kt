@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.goonclient.goonconfig.api.ui.v1.ChangelogSource
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.features.ModpackDiff
import org.goonclient.goonplus.libs.ktor.client.request.get
import org.goonclient.goonplus.libs.ktor.client.statement.bodyAsText
import org.goonclient.goonplus.libs.ktor.http.isSuccess
import java.util.concurrent.CompletableFuture

internal object ModpackChangelog : ChangelogSource() {
    private const val URL = "https://raw.githubusercontent.com/Polyfrost/DataStorageV2/main/data/oneclient/MODPACK_CHANGELOG.md"
    private val HEADING = Regex("""^##\s+\[v?(\d+)\.(\d+)\.(\d+)]""", RegexOption.MULTILINE)

    private val ORDER = compareBy<Triple<Int, Int, Int>>({ it.first }, { it.second }, { it.third })

    @Volatile
    private var releases: List<Triple<Int, Int, Int>> = emptyList()

    override fun load(): CompletableFuture<String> {
        val future = CompletableFuture<String>()
        GoonPlusClient.SCOPE.launch(Dispatchers.IO) {
            runCatching {
                val response = GoonPlusClient.HTTP.get(URL)
                check(response.status.isSuccess()) { "Modpack changelog returned ${response.status}" }
                response.bodyAsText()
            }.onSuccess { text ->
                releases = HEADING.findAll(text).map { it.version() }.toList()
                future.complete(text)
            }.onFailure(future::completeExceptionally)
        }
        return future
    }

    override fun installedVersion(): String? {
        val installed = ModpackDiff.installedVersion?.let { HEADING.find("## [$it]") }?.version() ?: return null
        return releases
            .filter { ORDER.compare(it, installed) <= 0 }
            .maxWithOrNull(ORDER)
            ?.let { "${it.first}.${it.second}.${it.third}" }
    }

    private fun MatchResult.version(): Triple<Int, Int, Int> =
        Triple(groupValues[1].toInt(), groupValues[2].toInt(), groupValues[3].toInt())
}
