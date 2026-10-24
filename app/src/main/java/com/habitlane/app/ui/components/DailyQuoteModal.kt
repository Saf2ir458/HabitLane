package com.habitlane.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.habitlane.app.data.repository.DailyQuotesRepository
import com.habitlane.app.data.repository.MotivationalQuote
import com.habitlane.app.ui.theme.CoralRose
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.WarmSunsetOrange
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Full-Screen Daily Quote Experience modeled directly after `image_cdfa0458.png`
 * and powered by the 365 Motivational Quotes book PDF.
 * Automatically appears once per day when the user opens the app, and can also be
 * opened anytime from the Home Screen Daily Quote card to browse all quotes.
 */
@Composable
fun DailyQuoteModal(
    initialQuoteIndex: Int = DailyQuotesRepository.getIndexForDate(LocalDate.now()),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var currentIndex by remember(initialQuoteIndex) { mutableIntStateOf(initialQuoteIndex) }
    val currentQuote = remember(currentIndex) {
        DailyQuotesRepository.getQuoteByIndex(currentIndex)
    }
    var isBookmarked by remember(currentQuote.number) {
        mutableStateOf(DailyQuotesRepository.isBookmarked(context, currentQuote.number))
    }

    val formattedUpperDate = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())).uppercase(Locale.getDefault())
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    // Luminous soft editorial gradient matching image_cdfa0458.png with warm orange/peach accents
                    val bgGradient = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFDF8F4),
                            Color(0xFFFFFFFF),
                            Color(0xFFFFF5EE)
                        )
                    )
                    val softSideAura = Brush.radialGradient(
                        colors = listOf(
                            WarmSunsetOrange.copy(alpha = 0.12f),
                            Color(0xFFFFD8BE).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.25f),
                        radius = size.maxDimension * 0.7f
                    )
                    onDrawBehind {
                        drawRect(brush = bgGradient)
                        drawRect(brush = softSideAura)
                    }
                }
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("daily_quote_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // ── Top Editorial Header (Matches top bar + hairline in image_cdfa0458.png) ──
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = WarmSunsetOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "HabitLane • 365 Quotes",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = TextMutedSlate
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = formattedUpperDate,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 0.8.sp
                                ),
                                color = TextMutedSlate
                            )

                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFF3F4F6),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable { onDismiss() }
                                    .testTag("daily_quote_close_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close Quote",
                                        tint = DeepInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.8.dp,
                        color = Color(0xFFE5E7EB)
                    )
                }

                // ── Center Quote Body + Subtle Divider + Author (Exact match to image_cdfa0458.png) ──
                AnimatedContent(
                    targetState = currentQuote,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                    },
                    label = "quoteTransition",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { quote ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // 3-Digit Editorial Quote Number Badge (Sampled from "036" in `image_5839573b.png`)
                        val paddedNumber = remember(quote.number) {
                            quote.number.toString().padStart(3, '0')
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFF3F4F6),
                            border = BorderStroke(1.dp, Color(0xFFECEEF3))
                        ) {
                            Text(
                                text = "$paddedNumber • DAY OF 365",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.0.sp
                                ),
                                color = DeepInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // Bold Editorial Display Quote Typography (`image_5839573b.png`)
                        Text(
                            text = "“${quote.text}”",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = if (quote.text.length > 130) 24.sp else 29.sp,
                                lineHeight = if (quote.text.length > 130) 34.sp else 39.sp,
                                letterSpacing = (-0.8).sp
                            ),
                            color = DeepInk,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(40.dp))

                        HorizontalDivider(
                            modifier = Modifier.width(120.dp),
                            thickness = 1.dp,
                            color = Color(0xFFECEEF3)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = quote.author,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            color = DeepInk,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = quote.authorRole,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = TextMutedSlate,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // ── Bottom Navigation & Action Controls ──────────────────────────
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Browse Previous / Bookmark / Copy / Browse Next
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 1.dp,
                            border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .clickable { currentIndex -= 1 }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Previous Quote",
                                    tint = DeepInk,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (isBookmarked) CoralRose.copy(alpha = 0.12f) else Color.White,
                            shadowElevation = 1.dp,
                            border = BorderStroke(
                                1.dp,
                                if (isBookmarked) CoralRose.copy(alpha = 0.4f) else Color(0xFFECEEF3)
                            ),
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .clickable {
                                    isBookmarked = DailyQuotesRepository.toggleBookmark(context, currentQuote.number)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Save Quote",
                                    tint = if (isBookmarked) CoralRose else DeepInk,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 1.dp,
                            border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    clipboard?.setPrimaryClip(
                                        ClipData.newPlainText(
                                            "Motivational Quote",
                                            "\"${currentQuote.text}\" — ${currentQuote.author}"
                                        )
                                    )
                                    Toast.makeText(context, "Quote copied", Toast.LENGTH_SHORT).show()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Quote",
                                    tint = DeepInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 1.dp,
                            border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .clickable { currentIndex += 1 }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Next Quote",
                                    tint = DeepInk,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmSunsetOrange,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Make Today Productive",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean Editorial Daily Quote Card displayed on the Home Screen, styled with the bold tight
 * display typography and 3-digit index badge (`036`) from `image_5839573b.png`.
 */
@Composable
fun DailyQuoteHomeCard(
    quote: MotivationalQuote,
    onOpenFullQuote: () -> Unit,
    onNextQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paddedQuoteNumber = remember(quote.number) {
        quote.number.toString().padStart(3, '0')
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable { onOpenFullQuote() },
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, Color(0xFFECEEF3))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(WarmSunsetOrange.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatQuote,
                            contentDescription = null,
                            tint = WarmSunsetOrange,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "DAILY QUOTE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = WarmSunsetOrange
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 3-digit editorial quote index badge ("036" from `image_5839573b.png`)
                    Text(
                        text = paddedQuoteNumber,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = TextMutedSlate
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF121418),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onNextQuote() }
                    ) {
                        Text(
                            text = "Next ↻",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Text(
                text = "“${quote.text}”",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    lineHeight = 23.sp,
                    letterSpacing = (-0.4).sp
                ),
                color = DeepInk,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "— ${quote.author}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = TextMutedSlate
                )

                Text(
                    text = "Full screen →",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = WarmSunsetOrange
                    )
                )
            }
        }
    }
}
