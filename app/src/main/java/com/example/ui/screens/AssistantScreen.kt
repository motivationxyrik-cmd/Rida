package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChatMessage
import com.example.data.MatchedJob
import com.example.data.OpportunityCategory
import com.example.data.UserProfile
import com.example.data.WorkMode
import com.example.ui.AssistantUiState
import com.example.ui.PacketTarget
import com.example.ui.components.MatchScoreRing

@Composable
fun AssistantScreen(
    profile: UserProfile,
    matchedJobs: List<MatchedJob>,
    state: AssistantUiState,
    onToggleAiManager: (Boolean) -> Unit,
    onToggleDailyAutoPrep: (Boolean) -> Unit = {},
    onRunDailyAutoPrep: () -> Unit = {},
    onGeneratePacket: (PacketTarget) -> Unit,
    onSavePacket: (markAsApplied: Boolean) -> Unit,
    onClearPacket: () -> Unit,
    onSendChat: (String) -> Unit,
    onGoToVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    var modeIndex by remember(state.activeTarget) {
        mutableIntStateOf(0)
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_assistant_banner_1798187507020)
    } else null

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AsyncImage(
                    model = R.drawable.img_assistant_banner_1798187507020,
                    contentDescription = "AI application assistant workspace illustration",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.2f)
                        .clip(MaterialTheme.shapes.extraLarge)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Smart Application Assistant",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = if (profile.aiJobManagerEnabled) "On-device auto-review active • Works offline" else "Auto-review paused",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.aiJobManagerEnabled,
                        onCheckedChange = onToggleAiManager,
                        modifier = Modifier.testTag("assistant_ai_manager_switch")
                    )
                }
            }

            // Daily Auto-Prep Assistant card (honest automation boundary)
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = if (profile.dailyAutoPrepEnabled) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (profile.dailyAutoPrepEnabled) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .padding(7.dp)
                                            .size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Daily Auto-Prep Assistant",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = if (profile.dailyAutoPrepEnabled) {
                                            "Runs daily • Queues ready-to-submit drafts in Tracker"
                                        } else {
                                            "Paused • Tap below to prepare drafts manually"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = profile.dailyAutoPrepEnabled,
                                onCheckedChange = onToggleDailyAutoPrep,
                                modifier = Modifier.testTag("daily_auto_prep_switch")
                            )
                        }
                        Text(
                            text = "LinkedIn, TEFL boards & scholarship portals require your login and permission to submit—so the app prepares tailored drafts daily in Tracker as Drafting (Ready to Submit). Open each official link, submit, then tap Mark Applied to keep a true record.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onRunDailyAutoPrep,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("run_daily_auto_prep_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Run Daily Auto-Prep Now")
                        }
                    }
                }
            }

            // CV context card
            item {
                val hasCv = profile.cvSummaryText.isNotBlank() || profile.cvFileName.isNotBlank()
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (hasCv) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (hasCv) Icons.Rounded.Description else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = if (hasCv) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasCv) "CV linked: ${profile.cvFileName.ifBlank { "Summary added" }}"
                                else "Add your CV for sharper tailoring",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (hasCv) "${profile.cvSummaryText.length} chars ready for AI cover letters."
                                else "Upload a CV or paste your summary in Vault.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!hasCv) {
                            OutlinedButton(onClick = onGoToVault) { Text("Vault") }
                        }
                    }
                }
            }

            // Mode segmented control
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = modeIndex == 0,
                        onClick = { modeIndex = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Auto-Apply Packet") }
                    SegmentedButton(
                        selected = modeIndex == 1,
                        onClick = { modeIndex = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Career Coach") }
                }
            }

            if (modeIndex == 0) {
                item {
                    AutoApplyPacketSection(
                        matchedJobs = matchedJobs,
                        state = state,
                        onGeneratePacket = onGeneratePacket,
                        onSavePacket = onSavePacket,
                        onClearPacket = onClearPacket
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Tailor my CV for China, UAE & UK",
                            "Prep Teaching, Call Center & HR pitches",
                            "Draft an MS abroad scholarship SOP"
                        ).forEach { prompt ->
                            FilterChip(
                                selected = false,
                                onClick = { onSendChat(prompt) },
                                label = { Text(prompt) }
                            )
                        }
                    }
                }

                if (state.chatMessages.isEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text("On-Device Career Coach", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "100% free & offline — grounded in your CV, TEFL level, and certs. Get help with Teaching, Call Center, HR roles, and MS abroad scholarship SOPs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.chatMessages, key = { it.id }) { msg ->
                        ChatBubble(message = msg)
                    }
                }

                if (state.chatError != null) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.chatError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (modeIndex == 1) {
            ChatComposerBar(
                isStreaming = state.isStreamingChat,
                onSend = onSendChat
            )
        }
    }
}

@Composable
private fun AutoApplyPacketSection(
    matchedJobs: List<MatchedJob>,
    state: AssistantUiState,
    onGeneratePacket: (PacketTarget) -> Unit,
    onSavePacket: (Boolean) -> Unit,
    onClearPacket: () -> Unit
) {
    var customTitle by remember { mutableStateOf("") }
    var customSchool by remember { mutableStateOf("") }
    var customLocation by remember { mutableStateOf("Remote") }
    var customDesc by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (matchedJobs.isNotEmpty() && state.activePacket == null) {
            Text("Quick-draft from your matches", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                matchedJobs.take(6).forEach { job ->
                    FilterChip(
                        selected = state.activeTarget?.externalJobKey == job.externalKey,
                        onClick = {
                            onGeneratePacket(
                                PacketTarget(
                                    externalJobKey = job.externalKey,
                                    matchedJobId = job.id,
                                    jobTitle = job.title,
                                    schoolName = job.company,
                                    location = job.location,
                                    workMode = WorkMode.fromRaw(job.workMode),
                                    salaryText = job.salaryText,
                                    applyUrl = job.applyUrl,
                                    source = job.source,
                                    requiredCert = job.requiredCert,
                                    matchScore = job.matchScore.toInt(),
                                    description = job.description,
                                    category = OpportunityCategory.fromRaw(job.category)
                                )
                            )
                        },
                        label = { Text(job.title.take(26)) }
                    )
                }
            }
        }

        if (state.isGeneratingPacket) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Tailoring application packet...", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Cross-checking your CV & TEFL certs against the role.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (state.packetError != null) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.packetError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        val packet = state.activePacket
        val target = state.activeTarget
        if (packet != null && target != null) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MatchScoreRing(score = packet.readinessScore, size = 56.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(target.jobTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${target.schoolName} • Readiness",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(packet.fitSummary, style = MaterialTheme.typography.bodyMedium)

                    if (packet.matchedStrengths.isNotEmpty()) {
                        Text("Strengths matched", style = MaterialTheme.typography.titleSmall, color = Color(0xFF1F633F))
                        packet.matchedStrengths.forEach { s ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF1F633F),
                                    modifier = Modifier.padding(top = 2.dp).size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(s, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (packet.missingGaps.isNotEmpty()) {
                        Text("Double-check before sending", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                        packet.missingGaps.forEach { g ->
                            Text("• $g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Quick Intro Pitch", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(4.dp))
                            Text(packet.tailoredPitch, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Tailored Cover Letter", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(4.dp))
                            Text(packet.coverLetter, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onSavePacket(false) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Save Draft") }
                        Button(
                            onClick = { onSavePacket(true) },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("mark_applied_button")
                        ) { Text("Mark Applied") }
                    }
                    OutlinedButton(onClick = onClearPacket, modifier = Modifier.fillMaxWidth()) {
                        Text("Draft Another Job")
                    }
                }
            }
        } else {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Or tailor for any job posting", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Job Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customSchool,
                        onValueChange = { customSchool = it },
                        label = { Text("School / Company *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customLocation,
                        onValueChange = { customLocation = it },
                        label = { Text("Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customDesc,
                        onValueChange = { customDesc = it },
                        label = { Text("Paste key job requirements") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onGeneratePacket(
                                PacketTarget(
                                    jobTitle = customTitle.trim(),
                                    schoolName = customSchool.trim(),
                                    location = customLocation.trim().ifBlank { "Remote" },
                                    workMode = if ("remote" in customLocation.lowercase()) WorkMode.REMOTE else WorkMode.ABROAD,
                                    description = customDesc.trim()
                                )
                            )
                        },
                        enabled = customTitle.isNotBlank() && customSchool.isNotBlank() && !state.isGeneratingPacket,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_packet_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Tailored Application")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            color = if (message.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            tonalElevation = if (message.isUser) 0.dp else 1.dp,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                text = message.text.ifBlank { "Thinking..." },
                style = MaterialTheme.typography.bodyMedium,
                color = if (message.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun ChatComposerBar(
    isStreaming: Boolean,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Ask your on-device career coach...") },
                maxLines = 3,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val toSend = draft
                    draft = ""
                    onSend(toSend)
                },
                enabled = draft.isNotBlank() && !isStreaming,
                modifier = Modifier.testTag("send_chat_button")
            ) {
                if (isStreaming) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send message",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
