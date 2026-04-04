package com.sandev.fincomp.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.sandev.fincomp.ui.home.components.BalanceCard
import com.sandev.fincomp.ui.home.components.RecentTransactionsList
import com.sandev.fincomp.ui.home.components.StreakWidget
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddTransactionClick: () -> Unit,
    onViewAllTransactionsClick: () -> Unit,
    onInsightsClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    
    // Phase-aware layout: track positions for walkthrough
    var insightsIconPosition by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var insightsIconSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }
    
    var viewAllPosition by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var viewAllSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }
    
    var fabPosition by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var fabSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { 
                        Text(
                            text = "FinComp",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        ) 
                    },
                    actions = {
                        IconButton(
                            onClick = onInsightsClick,
                            modifier = Modifier.onGloballyPositioned { 
                                insightsIconPosition = it.positionInRoot()
                                insightsIconSize = it.size.toSize()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Insights,
                                contentDescription = "Insights",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddTransactionClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.onGloballyPositioned { 
                        fabPosition = it.positionInRoot()
                        fabSize = it.size.toSize()
                    }
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Transaction")
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(scrollState)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Animation phase: entrance animation for balance card
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(1000)) + expandVertically()
                ) {
                    BalanceCard(
                        balance = state.balance,
                        income = state.income,
                        expenses = state.expenses,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                StreakWidget(
                    streak = state.streak,
                    dailyLimit = state.dailyLimit,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                RecentTransactionsList(
                    transactions = state.recentTransactions,
                    onViewAllClick = onViewAllTransactionsClick,
                    modifier = Modifier.fillMaxWidth(),
                    onViewAllPositioned = { pos, size ->
                        viewAllPosition = pos
                        viewAllSize = size
                    }
                )
                
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Walkthrough Overlay Layer
        if (state.shouldShowWalkthrough) {
            WalkthroughOverlay(
                step = state.currentWalkthroughStep,
                insightsPos = insightsIconPosition,
                insightsSize = insightsIconSize,
                viewAllPos = viewAllPosition,
                viewAllSize = viewAllSize,
                fabPos = fabPosition,
                fabSize = fabSize,
                onNext = { viewModel.onEvent(HomeUiEvent.NextWalkthroughStep) },
                onDismiss = { viewModel.onEvent(HomeUiEvent.DismissWalkthrough) }
            )
        }
    }
}

@Composable
fun WalkthroughOverlay(
    step: Int,
    insightsPos: androidx.compose.ui.geometry.Offset,
    insightsSize: androidx.compose.ui.geometry.Size,
    viewAllPos: androidx.compose.ui.geometry.Offset,
    viewAllSize: androidx.compose.ui.geometry.Size,
    fabPos: androidx.compose.ui.geometry.Offset,
    fabSize: androidx.compose.ui.geometry.Size,
    onNext: () -> Unit,
    onDismiss: () -> Unit
) {
    val highlightPos by animateOffsetAsState(
        targetValue = when(step) {
            0 -> insightsPos
            1 -> viewAllPos.copy(x = viewAllPos.x + viewAllSize.width * 0.7f, y = viewAllPos.y + 10.dp.value)
            else -> fabPos
        },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "highlightPos"
    )
    
    val highlightSize by animateSizeAsState(
        targetValue = when(step) {
            0 -> insightsSize
            1 -> androidx.compose.ui.geometry.Size(100.dp.value, 40.dp.value)
            else -> fabSize
        },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "highlightSize"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(10f)
            .clickable(enabled = false) { }
            .background(Color.Transparent)
            .drawBehind {
                // Drawing Phase: Create a spotlight effect with a hole
                val spotlightPath = Path().apply {
                    addRect(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
                }
                
                val holePath = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            rect = androidx.compose.ui.geometry.Rect(
                                offset = highlightPos.copy(
                                    x = highlightPos.x - (highlightSize.width * (pulseScale - 1f) / 2f),
                                    y = highlightPos.y - (highlightSize.height * (pulseScale - 1f) / 2f)
                                ),
                                size = highlightSize * pulseScale
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                        )
                    )
                }
                
                val combinedPath = Path.combine(
                    PathOperation.Difference,
                    spotlightPath,
                    holePath
                )
                
                drawPath(combinedPath, Color.Black.copy(alpha = 0.8f))
            }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(32.dp)
                // Avoid drawing phase overhead by using graphicsLayer for alpha if we wanted to animate it
                .graphicsLayer {
                    alpha = 1f
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when(step) {
                    0 -> "Check your financial insights here!"
                    1 -> "View all your past transactions."
                    else -> "Add a new transaction quickly."
                },
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Skip", color = Color.White.copy(alpha = 0.7f))
                }
                Button(
                    onClick = onNext,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = if (step < 2) "Next" else "Get Started",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
