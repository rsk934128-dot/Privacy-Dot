package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.IndicatorSettings
import com.example.monitor.InstalledAppItem
import com.example.ui.strings.AppStrings

@Composable
fun WatchlistScreen(
  strings: AppStrings,
  settings: IndicatorSettings,
  installedApps: List<InstalledAppItem>,
  isLoadingApps: Boolean,
  onLoadApps: () -> Unit,
  onTogglePackage: (String) -> Unit,
  onClearAll: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }

  LaunchedEffect(Unit) { onLoadApps() }

  val filteredApps =
    remember(installedApps, searchQuery, settings.watchlistPackages) {
      val q = searchQuery.trim().lowercase()
      installedApps
        .filter { app ->
          q.isEmpty() ||
            app.label.lowercase().contains(q) ||
            app.packageName.lowercase().contains(q)
        }
        .sortedWith(
          compareByDescending<InstalledAppItem> {
              settings.watchlistPackages.contains(it.packageName)
            }
            .thenBy { it.label.lowercase() }
        )
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("watchlist_back_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = strings.appFilterBackDesc,
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.watchlistScreenTitle,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.watchlistScreenSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
            ),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Security,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = strings.watchlistCardSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          modifier = Modifier.fillMaxWidth().testTag("watchlist_search_input"),
          placeholder = { Text(strings.appFilterSearchHint) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = strings.appFilterSearchHint,
            )
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { searchQuery = "" },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = strings.closeLabel,
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.watchlistSelectedFormat(settings.watchlistPackages.size),
            style = MaterialTheme.typography.labelLarge,
            color =
              if (settings.watchlistPackages.isNotEmpty()) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (settings.watchlistPackages.isNotEmpty()) {
            TextButton(
              onClick = onClearAll,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("watchlist_clear_btn"),
            ) {
              Text(strings.appFilterClearBtn)
            }
          }
        }
      }

      if (isLoadingApps) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CircularProgressIndicator()
            Text(
              text = strings.appFilterLoading,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else if (filteredApps.isEmpty()) {
        item {
          Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = strings.appFilterEmptySearch,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        items(filteredApps, key = { it.packageName }) { app ->
          val checked = settings.watchlistPackages.contains(app.packageName)
          WatchlistAppRow(
            app = app,
            checked = checked,
            onToggle = { onTogglePackage(app.packageName) },
          )
        }
      }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun WatchlistAppRow(
  app: InstalledAppItem,
  checked: Boolean,
  onToggle: () -> Unit,
) {
  val accentColor = MaterialTheme.colorScheme.error
  Card(
    shape = RoundedCornerShape(16.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (checked) accentColor.copy(alpha = 0.12f)
          else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        width = 1.dp,
        color = if (checked) accentColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline,
      ),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clickable(onClick = onToggle)
          .padding(horizontal = 14.dp, vertical = 10.dp)
          .testTag("watchlist_row_${app.packageName}"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (app.iconBitmap != null) {
        Image(
          bitmap = app.iconBitmap.asImageBitmap(),
          contentDescription = app.label,
          modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)),
        )
      } else {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Apps,
            contentDescription = app.label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = app.label,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = app.packageName,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Checkbox(
        checked = checked,
        onCheckedChange = { onToggle() },
        colors =
          CheckboxDefaults.colors(
            checkedColor = accentColor,
            checkmarkColor = Color.White,
          ),
      )
    }
  }
}
