package com.sandev.fincomp.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.animateSizeAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.sandev.fincomp.ui.home.components.BalanceCard
import com.sandev.fincomp.ui.home.components.RecentTransactionsList
import com.sandev.fincomp.ui.home.components.StreakWidget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddTransactionClick: () -> Unit,
    onViewAllTransactionsClick: () -> Unit,
    onInsightsClick: () -> Unit,
    viewModel: HomeViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    
    var insightsIconPosition by remember { mutableStateOf(Offset.Zero) }
    var insightsIconSize by remember { mutableStateOf(Size.Zero) }
    
    var viewAllPosition by remember { mutableStateOf(Offset.Zero) }
    var viewAllSize by remember { mutableStateOf(Size.Zero) }
    
    var fabPosition by remember { mutableStateOf(Offset.Zero) }
    var fabSize by remember { mutableStateOf(Size.Zero) }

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

                Button(
                    onClick = onAddTransactionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .onGloballyPositioned {
                            fabPosition = it.positionInRoot()
                            fabSize = it.size.toSize()
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Transaction", fontWeight = FontWeight.Bold)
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
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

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
    insightsPos: Offset,
    insightsSize: Size,
    viewAllPos: Offset,
    viewAllSize:Size,
    fabPos: Offset,
    fabSize:Size,
    onNext: () -> Unit,
    onDismiss: () -> Unit
) {
    val highlightPos by animateOffsetAsState(
        targetValue = when(step) {
            0 -> insightsPos
            1 -> viewAllPos
            else -> fabPos
        },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "highlightPos"
    )
    
    val highlightSize by animateSizeAsState(
        targetValue = when(step) {
            0 -> insightsSize
            1 -> viewAllSize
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
                val spotlightPath = Path().apply {
                    addRect(Rect(0f, 0f, size.width, size.height))
                }

                val holePath = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            rect = Rect(
                                offset = highlightPos.copy(
                                    x = highlightPos.x - (highlightSize.width * (pulseScale - 1f) / 2f),
                                    y = highlightPos.y - (highlightSize.height * (pulseScale - 1f) / 2f)
                                ),
                                size = highlightSize * pulseScale
                            ),
                            cornerRadius = CornerRadius(12.dp.toPx())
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
                .align( Alignment.Center)
                .padding(if (step != 1)48.dp else 64.dp)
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
