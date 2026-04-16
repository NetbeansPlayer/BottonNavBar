package com.example.bottonnavbar.ui.theme

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.bottonnavbar.R
import com.example.bottonnavbar.ui.theme.screens.*

@Composable
fun MainScreen() {

    val navItemList = listOf(
        NavItem(stringResource(R.string.home), Icons.Default.Home),
        NavItem(stringResource(R.string.favorites), Icons.Default.Favorite),
        NavItem(stringResource(R.string.email), Icons.Default.Email),
        NavItem(stringResource(R.string.profile), Icons.Default.Person),
        NavItem(stringResource(R.string.location), Icons.Default.LocationOn)
    )

    var selectedIndex by rememberSaveable() { mutableStateOf(0) }
    var fabExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Rotate FAB icon when expanded
    val fabRotation by animateFloatAsState(
        targetValue = if (fabExpanded) 45f else 0f,
        animationSpec = tween(300),
        label = "fab_rotation"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        // Hide bottom bar on Location screen (index 4)
        bottomBar = {
            AnimatedVisibility(
                visible = selectedIndex != 4,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NavigationBar {
                    navItemList.forEachIndexed { index, navItem ->
                        NavigationBarItem(
                            selected = selectedIndex == index,
                            onClick = {
                                when (index) {
                                    // EMAIL → Intent to mail app
                                    2 -> {
                                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                                            data = Uri.parse("mailto:")
                                        }
                                        context.startActivity(intent)
                                    }
                                    // PROFILE → open browser
                                    3 -> {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://developer.android.com")
                                        )
                                        context.startActivity(intent)
                                    }
                                    else -> selectedIndex = index
                                }
                            },
                            icon = { Icon(navItem.icon, contentDescription = navItem.label) },
                            label = { Text(navItem.label) }
                        )
                    }
                }
            }
        },

        // Multi-element FAB
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedVisibility(
                    visible = fabExpanded,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Action 3 → Open Google Maps
                        SmallFloatingActionButton(
                            onClick = {
                                fabExpanded = false
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("geo:19.4326,-99.1332?q=Mexico+City")
                                )
                                context.startActivity(intent)
                            }
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = stringResource(R.string.fab_map))
                        }

                        // Action 2 → Share text
                        SmallFloatingActionButton(
                            onClick = {
                                fabExpanded = false
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Check out this awesome app! 🚀")
                                }
                                context.startActivity(Intent.createChooser(intent, "Share via"))
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = stringResource(R.string.fab_share))
                        }

                        // Action 1 → Language Settings
                        SmallFloatingActionButton(
                            onClick = {
                                fabExpanded = false
                                val intent = Intent(Settings.ACTION_LOCALE_SETTINGS)
                                context.startActivity(intent)
                            }
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.fab_language))
                        }
                    }
                }

                // Main FAB with rotate animation
                FloatingActionButton(
                    onClick = { fabExpanded = !fabExpanded }
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = stringResource(R.string.fab_add),
                        modifier = Modifier.rotate(fabRotation)
                    )
                }
            }
        }

    ) { innerPadding ->
        ContentScreen(
            modifier = Modifier.padding(innerPadding),
            selectedIndex = selectedIndex
        )
    }
}

@Composable
fun ContentScreen(
    modifier: Modifier = Modifier,
    selectedIndex: Int
) {
    when (selectedIndex) {
        0 -> HomeScreen(modifier)
        1 -> FavoritesScreen(modifier)
        2 -> EmailScreen(modifier)
        3 -> ProfileScreen(modifier)
        4 -> LocationScreen(modifier)
    }
}
