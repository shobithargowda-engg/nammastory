package com.example.nammakathey1.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nammakathey1.data.GeminiService
import com.example.nammakathey1.data.model.Hero
import com.example.nammakathey1.ui.viewmodel.HeroListViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroListScreen(
    districtId: String,
    onHeroClick: (String) -> Unit,
    onBack: () -> Unit,
    vm: HeroListViewModel = viewModel()
) {
    LaunchedEffect(districtId) { vm.load(districtId) }
    val heroes by vm.heroes.collectAsState()
    val districtName by vm.districtName.collectAsState()

    var summaryHero by remember { mutableStateOf<Hero?>(null) }
    var summaryText by remember { mutableStateOf("") }
    var summaryLoading by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(districtName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        if (heroes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏛️", fontSize = 56.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "No heroes added yet\nfor this district",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "🦸 Local Heroes",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                items(heroes) { hero ->
                    HeroCard(
                        hero = hero,
                        onClick = { onHeroClick(hero.id) },
                        onAiSummary = {
                            summaryHero = hero
                            summaryText = ""
                            summaryLoading = true
                            scope.launch {
                                sheetState.show()
                                summaryText = GeminiService.generateHeroSummary(
                                    heroName = hero.name,
                                    heroTagline = hero.tagline,
                                    districtName = districtName
                                )
                                summaryLoading = false
                            }
                        }
                    )
                }
            }
        }
    }

    if (summaryHero != null) {
        ModalBottomSheet(
            onDismissRequest = { summaryHero = null },
            sheetState = sheetState,
            containerColor = Color(0xFFFFF9F0)
        ) {
            AiSummarySheet(
                hero = summaryHero!!,
                summaryText = summaryText,
                loading = summaryLoading,
                onClose = {
                    scope.launch { sheetState.hide() }
                    summaryHero = null
                }
            )
        }
    }
}

@Composable
private fun HeroCard(hero: Hero, onClick: () -> Unit, onAiSummary: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.clickable(onClick = onClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⚔️", fontSize = 28.sp)
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(hero.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(hero.nameKn, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        hero.tagline,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onAiSummary,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6200EA))
            ) {
                Text("✨ AI Summary", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AiSummarySheet(hero: Hero, summaryText: String, loading: Boolean, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("✨", fontSize = 36.sp)
        Spacer(Modifier.height(4.dp))
        Text("AI Summary", fontSize = 14.sp, color = Color(0xFF6200EA), fontWeight = FontWeight.Bold)
        Text(hero.name, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(hero.nameKn, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .defaultMinSize(minHeight = 100.dp),
                contentAlignment = Alignment.Center
            ) {
                if (loading) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF6200EA))
                        Spacer(Modifier.height(8.dp))
                        Text("Generating summary...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    Text(
                        text = summaryText,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = Color(0xFF3E2723),
                        textAlign = TextAlign.Start
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onClose) {
            Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
