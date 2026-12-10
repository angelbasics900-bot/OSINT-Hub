package com.osinthub.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.net.InetAddress
import java.util.Locale

private val Bg = Color(0xFF0B1020)
private val CardBg = Color(0xFF19243B)
private val White = Color(0xFFFFFFFF)
private val Muted = Color(0xFFCBD5E1)
private val Purple = Color(0xFF9B72FF)
private val Cyan = Color(0xFF35D6E8)
private val Pink = Color(0xFFFF65A3)
private val Green = Color(0xFF43D9A3)

data class HubModule(
    val name: String,
    val icon: String,
    val description: String,
    val color: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HubApp() }
    }
}

private fun request(url: String, method: String = "GET"): String {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.requestMethod = method
    connection.connectTimeout = 10000
    connection.readTimeout = 12000
    connection.setRequestProperty("User-Agent", "OSINTResearchHub/2.0")
    connection.instanceFollowRedirects = true
    return try {
        val code = connection.responseCode
        val stream = if (code in 200..399) connection.inputStream
                     else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
        "HTTP $code\n$body"
    } finally {
        connection.disconnect()
    }
}

private fun research(module: String, raw: String): String {
    val target = raw.trim()
    require(target.isNotEmpty()) { "Enter a research target first." }

    return when (module) {
        "Domain" -> {
            val host = target.removePrefix("https://")
                .removePrefix("http://").substringBefore("/")
            require(host.contains(".") && !host.contains(" ")) {
                "Enter a valid domain, e.g. example.com"
            }
            val ip = InetAddress.getAllByName(host).joinToString("\n") {
                it.hostAddress ?: "Unknown"
            }
            val web = try {
                request("https://$host", "HEAD")
            } catch (e: Exception) {
                "HTTPS request: ${e.message}"
            }
            "DOMAIN: $host\nDNS ADDRESSES:\n$ip\n\nHTTP / TLS:\n$web"
        }

        "IP Intelligence" -> {
            val ip = target
            val info = request("https://ipwho.is/$ip")
            val json = JSONObject(info.substringAfter("\n", info))
            if (json.optBoolean("success", true)) {
                "IP: ${json.optString("ip")}\n" +
                "TYPE: ${json.optString("type")}\n" +
                "COUNTRY: ${json.optString("country")}\n" +
                "REGION: ${json.optString("region")}\n" +
                "CITY: ${json.optString("city")}\n" +
                "ISP: ${json.optJSONObject("connection")?.optString("isp")}\n" +
                "ASN: ${json.optJSONObject("connection")?.optString("asn")}\n" +
                "NOTE: Location is approximate."
            } else "IP lookup failed: ${json.optString("message")}"
        }

        "Username" -> {
            val user = target.removePrefix("@").trim()
            require(user.matches(Regex("[A-Za-z0-9._]{1,30}"))) {
                "Enter a valid public username."
            }
            val sites = listOf(
                "GitHub" to "https://github.com/$user",
                "Instagram" to "https://www.instagram.com/$user/",
                "Reddit" to "https://www.reddit.com/user/$user/",
                "X" to "https://x.com/$user"
            )
            sites.joinToString("\n\n") { (name, link) ->
                "$name\n$link\n${try { request(link, "HEAD").substringBefore("\n") }
                catch (e: Exception) { "Could not verify: ${e.message}" }}"
            }
        }

        "Email" -> {
            val email = target.lowercase(Locale.ROOT)
            require(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                .matches(email)) { "Email syntax is invalid." }
            val domain = email.substringAfter("@")
            val encoded = URLEncoder.encode(domain, "UTF-8")
            val response = request(
                "https://cloudflare-dns.com/dns-query?name=$encoded&type=MX"
            )
            val json = JSONObject(response.substringAfter("\n", response))
            val answers = json.optJSONArray("Answer")
            val records = if (answers == null || answers.length() == 0) {
                "No MX records returned."
            } else {
                (0 until answers.length()).joinToString("\n") {
                    answers.getJSONObject(it).optString("data")
                }
            }
            "EMAIL: $email\nSYNTAX: Valid\nDOMAIN: $domain\nMX RECORDS:\n$records\n\n" +
            "Note: This does not verify mailbox existence or deliverability."
        }

        "Telegram" -> {
            val user = target.removePrefix("@").trim()
            require(user.matches(Regex("[A-Za-z0-9_]{5,32}"))) {
                "Enter a valid public Telegram username."
            }
            val link = "https://t.me/$user"
            val result = request(link)
            "PUBLIC TELEGRAM USERNAME: @$user\nPROFILE URL: $link\n\n" +
            result.take(5000) +
            "\n\nOnly publicly accessible information is checked."
        }

        else -> "Unknown module."
    }
}

@Composable
fun HubApp() {
    val modules = listOf(
        HubModule("Domain", "🌐", "DNS • HTTP • TLS", Purple),
        HubModule("IP Intelligence", "📡", "IP • ISP • Location", Cyan),
        HubModule("Username", "👤", "Public profile checks", Pink),
        HubModule("Email", "✉️", "Syntax • MX records", Green),
        HubModule("Telegram", "✈️", "Public profile checks", Color(0xFF55A9FF)),
        HubModule("Reports", "📁", "TXT • JSON exports", Color(0xFFFFB454))
    )

    var selected by remember { mutableStateOf("Dashboard") }
    var target by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var report by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val context = androidx.compose.ui.platform.LocalContext.current

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg,
            surface = CardBg,
            primary = Purple,
            onBackground = White,
            onSurface = White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Bg
        ) {
            Column(
                Modifier.fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("◈", color = Cyan, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("OSINT RESEARCH HUB", color = White,
                            fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text("INTELLIGENCE WORKSPACE  •  V2.0",
                            color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                }

                Text(
                    selected,
                    color = White,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text("Investigate. Understand. Organize.",
                    color = Muted, fontSize = 13.sp)

                Spacer(Modifier.height(18.dp))

                if (selected == "Dashboard") {
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState())
                    ) {
                        Box(
                            Modifier.fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(
                                        Color(0xFF633BCE),
                                        Color(0xFF167F9B),
                                        Color(0xFFB33C86)
                                    )),
                                    RoundedCornerShape(24.dp)
                                ).padding(22.dp)
                        ) {
                            Column {
                                Text("YOUR RESEARCH STUDIO",
                                    color = White, fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(9.dp))
                                Text("Discover the public digital footprint.",
                                    color = White, fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(8.dp))
                                Text("Six research tools. One workspace.",
                                    color = White, fontSize = 13.sp)
                            }
                        }

                        Spacer(Modifier.height(22.dp))
                        Text("EXPLORE MODULES", color = Cyan,
                            fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(Modifier.height(12.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.height(440.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(modules) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                        .height(132.dp)
                                        .clickable {
                                            selected = item.name
                                            target = ""
                                            output = ""
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = CardBg
                                    )
                                ) {
                                    Column(Modifier.fillMaxSize().padding(15.dp),
                                        verticalArrangement = Arrangement.Center) {
                                        Text(item.icon, fontSize = 27.sp)
                                        Spacer(Modifier.height(7.dp))
                                        Text(item.name, color = White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp)
                                        Text(item.description, color = Muted,
                                            fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                } else if (selected == "Reports") {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        Text("Export your latest research results.",
                            color = Muted)
                        Spacer(Modifier.height(15.dp))
                        Button(
                            onClick = {
                                val data = report.ifBlank { output }
                                if (data.isBlank()) {
                                    output = "No research results yet. Run a module first."
                                } else {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "OSINT Hub report")
                                        putExtra(Intent.EXTRA_TEXT, data)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(send, "Export TXT report")
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Purple)
                        ) { Text("SHARE TXT REPORT", color = White) }

                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val data = report.ifBlank { output }
                                if (data.isBlank()) {
                                    output = "No research results yet. Run a module first."
                                } else {
                                    val json = JSONObject().apply {
                                        put("application", "OSINT Research Hub")
                                        put("version", "2.0")
                                        put("report", data)
                                    }.toString(2)
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_TEXT, json)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(send, "Export JSON report")
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Green)
                        ) { Text("SHARE JSON REPORT", color = Bg) }
                    }
                } else {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBg)
                        ) {
                            Column(Modifier.padding(17.dp)) {
                                Text("RESEARCH TARGET", color = Cyan,
                                    fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = target,
                                    onValueChange = { target = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text(
                                            when (selected) {
                                                "Domain" -> "example.com"
                                                "IP Intelligence" -> "8.8.8.8"
                                                "Username" -> "public username"
                                                "Email" -> "name@example.com"
                                                "Telegram" -> "@publicusername"
                                                else -> "Enter target"
                                            },
                                            color = Muted
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = White,
                                        unfocusedTextColor = White,
                                        focusedBorderColor = Cyan,
                                        unfocusedBorderColor = Color(0xFF64748B),
                                        cursorColor = Cyan
                                    )
                                )
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        busy = true
                                        output = ""
                                        error = false
                                        scope.launch {
                                            try {
                                                val result = withContext(Dispatchers.IO) {
                                                    research(selected, target)
                                                }
                                                output = result
                                                report = result
                                            } catch (e: Exception) {
                                                error = true
                                                output = "RESEARCH ERROR\n\n" +
                                                    (e.message ?: "Request failed") +
                                                    "\n\nCheck your connection and target."
                                            } finally {
                                                busy = false
                                            }
                                        }
                                    },
                                    enabled = !busy,
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Purple
                                    ),
                                    shape = RoundedCornerShape(15.dp)
                                ) {
                                    if (busy) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text("RESEARCHING…")
                                    } else {
                                        Text("START RESEARCH  →",
                                            color = White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (output.isNotBlank()) {
                            Spacer(Modifier.height(18.dp))
                            Text("RESULTS", color = if (error) Pink else Cyan,
                                fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = CardBg
                                ),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Text(
                                    output,
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    color = White,
                                    fontSize = 12.sp,
                                    lineHeight = 19.sp
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            TextButton(onClick = {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, output)
                                }
                                context.startActivity(
                                    Intent.createChooser(send, "Share results")
                                )
                            }) {
                                Text("SHARE RESULTS", color = Cyan)
                            }
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text("⌂ HOME", color = if (selected == "Dashboard") Cyan else Muted,
                        modifier = Modifier.clickable { selected = "Dashboard" })
                    Text("◈ MODULES", color = Purple,
                        modifier = Modifier.clickable { selected = "Dashboard" })
                    Text("▤ REPORTS", color = if (selected == "Reports") Cyan else Muted,
                        modifier = Modifier.clickable { selected = "Reports" })
                }
            }
        }
    }
}
