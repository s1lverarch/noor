/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * About this app: profile, version, GitHub links, update check, and license.
 */
package com.s1lverarch.noor.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.R
import com.s1lverarch.noor.updates.UpdateChecker
import com.s1lverarch.noor.updates.UpdateInstaller
import com.s1lverarch.noor.updates.UpdateResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val version = remember { UpdateInstaller.versionName(context) }
    var status by remember { mutableStateOf("") }

    fun open(url: String) = context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PillRow(R.drawable.ic_lucide_info, "Back", onClick = onBack)
        Spacer(Modifier.height(20.dp))

        // Profile card
        Image(
            painter = painterResource(id = R.drawable.avatar_silverarch),
            contentDescription = "Silvercore",
            modifier = Modifier.size(96.dp).clip(CircleShape),
        )
        Spacer(Modifier.height(12.dp))
        Text("Silvercore (s1lverarch)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Tunisia", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("S.L.P | SilverArch Linux Project", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(20.dp))

        Column(Modifier.fillMaxWidth(), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            PillGroup("App") {
                PillRow(R.drawable.ic_lucide_package, "Version", version)
                PillRow(R.drawable.ic_lucide_refresh, "Check for updates", status.ifEmpty { "Look for a newer release" },
                    onClick = {
                        status = "Checking…"
                        scope.launch {
                            status = when (val r = withContext(Dispatchers.IO) { UpdateChecker.check(version) }) {
                                is UpdateResult.UpToDate -> "You're up to date ($version)"
                                is UpdateResult.Failed -> "Couldn't check: ${r.reason}"
                                is UpdateResult.Available -> "Version ${r.info.version} is available"
                            }
                        }
                    })
            }

            PillGroup("Links") {
                PillRow(R.drawable.ic_lucide_github, "Source code", "github.com/s1lverarch/noor", onClick = { open("https://github.com/s1lverarch/noor") })
                PillRow(R.drawable.ic_lucide_github, "Profile", "github.com/s1lverarch", onClick = { open("https://github.com/s1lverarch") })
                PillRow(R.drawable.ic_lucide_globe, "Project website", "s1lverarch.github.io/linuxdistro", onClick = { open("https://s1lverarch.github.io/linuxdistro/") })
                PillRow(R.drawable.ic_lucide_mail, "Contact", "s1lv3rcore@proton.me", onClick = { open("mailto:s1lv3rcore@proton.me") })
                PillRow(R.drawable.ic_lucide_external, "Report a bug", "Open an issue on GitHub", onClick = { open("https://github.com/s1lverarch/noor/issues") })
            }

            PillGroup("License") {
                PillRow(R.drawable.ic_lucide_book, "GNU GPL v3.0", "Free and open-source software", onClick = { open("https://www.gnu.org/licenses/gpl-3.0.html") })
                PillRow(R.drawable.ic_lucide_heart, "Credits", "Liquid glass adapted from Square (GPLv3)", onClick = { open("https://github.com/Lelonio/Square") })
            }
        }
    }
}
