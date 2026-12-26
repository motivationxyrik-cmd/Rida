package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DirectoryLink
import com.example.data.OpportunityCategory

enum class DirectoryFilter(val label: String) {
    ALL("All"),
    SCHOLARSHIP("MS Scholarships"),
    TEACHING("Teaching"),
    CALL_CENTER("Call Center"),
    HR("HR"),
    TARGET_COUNTRIES("Top 5 Countries")
}

fun LazyListScope.directorySectionItems(
    allLinks: List<DirectoryLink>,
    filteredLinks: List<DirectoryLink>,
    activeFilter: DirectoryFilter,
    query: String,
    onFilterChange: (DirectoryFilter) -> Unit,
    onQueryChange: (String) -> Unit,
    onSaveLink: (DirectoryLink) -> Unit,
    onDraftLink: (DirectoryLink) -> Unit,
    onShowMessage: (String) -> Unit
) {
    item(key = "directory_search_header") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${allLinks.size} official HTTPS portals for MS abroad scholarships, Teaching/TEFL, Call Center, and HR — including LinkedIn searches for China, UAE, South Korea, Pakistan & UK.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search scholarships, country, LinkedIn, HR...") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = "Search directory")
                },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("directory_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DirectoryFilter.entries.forEach { filter ->
                    val count = when (filter) {
                        DirectoryFilter.ALL -> allLinks.size
                        DirectoryFilter.SCHOLARSHIP -> allLinks.count { it.category == OpportunityCategory.SCHOLARSHIP }
                        DirectoryFilter.TEACHING -> allLinks.count { it.category == OpportunityCategory.TEACHING }
                        DirectoryFilter.CALL_CENTER -> allLinks.count { it.category == OpportunityCategory.CALL_CENTER }
                        DirectoryFilter.HR -> allLinks.count { it.category == OpportunityCategory.HR }
                        DirectoryFilter.TARGET_COUNTRIES -> allLinks.count { it.isPriorityCountry }
                    }
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text("${filter.label} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("directory_filter_${filter.name.lowercase()}")
                    )
                }
            }

            Text(
                text = "Showing ${filteredLinks.size} of ${allLinks.size} official links",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (filteredLinks.isEmpty()) {
        item(key = "directory_empty") {
            EmptyStatePanel(
                icon = Icons.Rounded.Search,
                title = "No matching links",
                subtitle = "Try clearing your search term or switching to All categories.",
                actionLabel = "Reset Filter",
                onAction = {
                    onQueryChange("")
                    onFilterChange(DirectoryFilter.ALL)
                }
            )
        }
    } else {
        items(filteredLinks, key = { "dir_card_${it.id}" }) { link ->
            DirectoryLinkCard(
                link = link,
                onSave = { onSaveLink(link) },
                onDraft = { onDraftLink(link) },
                onShowMessage = onShowMessage
            )
        }
    }
}

@Composable
fun DirectoryLinkCard(
    link: DirectoryLink,
    onSave: () -> Unit,
    onDraft: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("directory_link_card_${link.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryPill(category = link.category)
                    if (link.isPriorityCountry) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFE1F3E8)
                        ) {
                            Text(
                                text = "Top 5",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF1F633F),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = link.region,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = link.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = link.organization,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (link.notes.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = link.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                        }.onFailure {
                            onShowMessage("Could not open browser for ${link.title}.")
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("directory_open_${link.id}")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Open", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onSave,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("directory_save_${link.id}")
                ) {
                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onDraft,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("directory_draft_${link.id}")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (link.category == OpportunityCategory.SCHOLARSHIP) "SOP" else "Draft",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
