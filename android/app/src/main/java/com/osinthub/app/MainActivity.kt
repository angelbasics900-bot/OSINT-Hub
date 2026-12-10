package com.osinthub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080D19)
private val Panel = Color(0xFF141D30)
private val Purple = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF48D9E8)

data class Module(
    val icon: String,
    val name: String,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HubApp() }
    }
}

@Composable
fun HubApp() {
    var selected by remember { mutableStateOf("Dashboard") }

    val modules = listOf(
        Module("🌐", "Domain", "DNS • HTTP • SSL/TLS"),
        Module("📡", "IP Intelligence", "IP • ISP • ASN"),
        Module("👤", "Username", "Public profile checks"),
        Module("✉️", "Email", "Syntax • MX records"),
        Module("✈️", "Telegram", "Authorized public research"),
        Module("📁", "Reports", "TXT • JSON exports")
    )

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(20.dp)
            ) {
                Text(
                    "OSINT RESEARCH HUB",
                    color = Cyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    selected,
                    color = Color.White,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Intelligence • Investigation • Insights",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(24.dp))

                if (selected == "Dashboard") {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                "RESEARCH CONSOLE",
                                color = Purple,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Your intelligence workspace.",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Select a module to begin.",
                                color = Color.LightGray,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    Text(
                        "RESEARCH MODULES",
                        color = Cyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(modules) { module ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                                    .clickable {
                                        selected = module.name
                                    },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Panel
                                )
                            ) {
                                Column(
                                    Modifier.padding(15.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(module.icon, fontSize = 27.sp)
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        module.name,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        module.description,
                                        color = Color.LightGray,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                } else {
                    var target by remember { mutableStateOf("") }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text(
                                "RESEARCH TARGET",
                                color = Cyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.height(15.dp))

                            OutlinedTextField(
                                value = target,
                                onValueChange = { target = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text("Enter research target")
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(Modifier.height(15.dp))

                            Button(
                                onClick = { },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Purple
                                )
                            ) {
                                Text("START RESEARCH")
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    TextButton(onClick = { selected = "Dashboard" }) {
                        Text("← Back to Dashboard", color = Cyan)
                    }

                    Spacer(Modifier.weight(1f))
                }

                Text(
                    "OSINT HUB  •  VERSION 1.0",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}
