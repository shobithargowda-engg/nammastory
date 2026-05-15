package com.example.nammakathey1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nammakathey1.data.model.District
import com.example.nammakathey1.ui.theme.*
import com.example.nammakathey1.ui.viewmodel.HomeViewModel
import com.google.firebase.auth.FirebaseAuth

private val districtColors = listOf(
    listOf(Color(0xFFFF6B6B), Color(0xFFFF8E8E)),
    listOf(Color(0xFF4ECDC4), Color(0xFF44A08D)),
    listOf(Color(0xFFFFBE0B), Color(0xFFFF9500)),
    listOf(Color(0xFF8338EC), Color(0xFFA855F7)),
    listOf(Color(0xFF06D6A0), Color(0xFF1B9E7A)),
    listOf(Color(0xFFFF6B35), Color(0xFFFF8C55)),
    listOf(Color(0xFF3A86FF), Color(0xFF5BA0FF)),
    listOf(Color(0xFFE91E8C), Color(0xFFFF4BB2))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onDistrictClick: (String) -> Unit,
    onBadgesClick: () -> Unit,
    onChatClick: () -> Unit,
    onSignOut: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val districts by vm.districts.collectAsState()
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""
    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign Out") },
            text = { Text("Are you sure you want to sign out?") },
            confirmButton = {
                TextButton(onClick = { showSignOutDialog = false; onSignOut() }) {
                    Text("Sign Out", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ನಮ್ಮ ಕಥೆ", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        Text("Namma Kathey", fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onBadgesClick) {
                        Icon(Icons.Default.Star, contentDescription = "My Badges", tint = Color(0xFFFFD700))
                    }
                    IconButton(onClick = { showSignOutDialog = true }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Sign Out", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onChatClick,
                containerColor = Color(0xFF6200EA),
                contentColor = Color.White
            ) {
                Text("✨", fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text("Hero Generator", fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (userEmail.isNotBlank()) {
                Text(
                    text = "👤 $userEmail",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            Text(
                text = "🗺️ Choose a District",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.onBackground
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(districts) { district ->
                    DistrictCard(
                        district = district,
                        colors = districtColors[districts.indexOf(district) % districtColors.size],
                        onClick = { onDistrictClick(district.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DistrictCard(district: District, colors: List<Color>, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(colors))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(district.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = district.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = district.nameKn,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}
