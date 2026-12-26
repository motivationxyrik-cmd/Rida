package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AiVerdict
import com.example.data.ApplicationStatus
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldSoft
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.StatusApplied
import com.example.ui.theme.StatusDrafting
import com.example.ui.theme.StatusInterview
import com.example.ui.theme.StatusOffer
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.StatusSaved
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaSoft

@Composable
fun MatchScoreRing(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp
) {
    val clamped = score.coerceIn(0, 100)
    val arcColor = when {
        clamped >= 80 -> StatusOffer
        clamped >= 60 -> DeepTeal
        clamped >= 45 -> AmberGold
        else -> Terracotta
    }
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 4.5.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * (clamped / 100f),
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "$clamped%",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun statusColor(status: ApplicationStatus): Color = when (status) {
    ApplicationStatus.SAVED -> StatusSaved
    ApplicationStatus.DRAFTING -> StatusDrafting
    ApplicationStatus.APPLIED -> StatusApplied
    ApplicationStatus.INTERVIEW -> StatusInterview
    ApplicationStatus.OFFER -> StatusOffer
    ApplicationStatus.REJECTED -> StatusRejected
    ApplicationStatus.WITHDRAWN -> StatusSaved
}

@Composable
fun StatusPill(
    status: ApplicationStatus,
    modifier: Modifier = Modifier
) {
    val tint = statusColor(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = tint.copy(alpha = 0.14f)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AiVerdictBadge(
    verdict: AiVerdict,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (verdict) {
        AiVerdict.STRONG_FIT -> Color(0xFFE1F3E8) to Color(0xFF1F633F)
        AiVerdict.GOOD_FIT -> Color(0xFFE3EEEA) to DeepTeal
        AiVerdict.STRETCH -> AmberGoldSoft to Color(0xFF755008)
        AiVerdict.SKIP -> TerracottaSoft to Color(0xFF8C391D)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "AI: ${verdict.label}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(onClick = onAction, shape = MaterialTheme.shapes.medium) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun CategoryPill(
    category: com.example.data.OpportunityCategory,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (category) {
        com.example.data.OpportunityCategory.TEACHING -> Color(0xFFE3EEEA) to DeepTeal
        com.example.data.OpportunityCategory.CALL_CENTER -> Color(0xFFE7EFFA) to Color(0xFF1F4E8C)
        com.example.data.OpportunityCategory.HR -> Color(0xFFF3E9F7) to Color(0xFF6A2C7D)
        com.example.data.OpportunityCategory.SCHOLARSHIP -> AmberGoldSoft to Color(0xFF755008)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = category.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}
