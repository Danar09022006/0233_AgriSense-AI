package com.example.agrisenseai.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.agrisenseai.ui.navigation.BottomNavItem
import com.example.agrisenseai.ui.navigation.mainBottomNavItems

@Composable
fun AgriBottomBar(
    currentRoute: String?,
    onNavigateTab: (BottomNavItem) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        mainBottomNavItems.forEach { item ->
            val selected = currentRoute?.startsWith(item.matchPrefix) == true
            val label = stringResource(id = item.labelRes)

            NavigationBarItem(
                selected = selected,
                onClick = { onNavigateTab(item) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}