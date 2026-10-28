package com.habitlane.app.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.habitlane.app.data.repository.DailyQuotesRepository
import com.habitlane.app.data.repository.MotivationalQuote
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.PinchCoralAccent
import com.habitlane.app.ui.theme.TextMutedSlate
import kotlinx.coroutines.launch

/**
 * Editorial Quote Modal — starts from the first quote (#1), has no day/date numbers,
 * supports smooth horizontal swipe paging across quotes, and includes an "All Quotes" vs "Liked ♥"
 * filter so hearted quotes can be accessed alone.
 */
@Composable
fun DailyQuoteModal(
    initialQuoteIndex: Int = 0,
    initialShowLikedOnly: Boolean = false,
    onDismiss: () -> Unit,
    onQuoteIndexChanged: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showLikedOnly by remember { mutableStateOf(initialShowLikedOnly) }
    var bookmarkedNumbers by remember {
        mutableStateOf(DailyQuotesRepository.getBookmarkedQuoteNumbers(context))
    }

    val displayedQuotes = remember(showLikedOnly, bookmarkedNumbers) {
        if (showLikedOnly) {
            DailyQuotesRepository.allQuotes.filter { it.number in bookmarkedNumbers }
        } else {
            DailyQuotesRepository.allQuotes
        }
    }

    val safeInitialPage = remember(initialQuoteIndex, showLikedOnly) {
        if (showLikedOnly) {
            0
        } else {
            initialQuoteIndex.coerceIn(0, (DailyQuotesRepository.allQuotes.size - 1).coerceAtLeast(0))
        }
    }

    val pagerState = rememberPagerState(
        initialPage = safeInitialPage,
        pageCount = { displayedQuotes.size.coerceAtLeast(1) }
    )

    LaunchedEffect(pagerState.currentPage, showLikedOnly) {
        if (!showLikedOnly && displayedQuotes.isNotEmpty()) {
            val page = pagerState.currentPage.coerceIn(0, displayedQuotes.lastIndex)
            onQuoteIndexChanged(page)
        }
    }

    val currentQuote: MotivationalQuote? = displayedQuotes.getOrNull(
        pagerState.currentPage.coerceIn(0, (displayedQuotes.size - 1).coerceAtLeast(0))
    )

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
                .background(Color.Black.copy(alpha = 0.52f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            // Soft Warm Alabaster Editorial Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 430.dp)
                    .shadow(
                        elevation = 28.dp,
                        shape = RoundedCornerShape(34.dp),
                        spotColor = Color.Black.copy(alpha = 0.35f)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Consume clicks inside the card
                    )
                    .testTag("daily_quote_modal_card"),
                shape = RoundedCornerShape(34.dp),
                color = Color(0xFFF6F5F0),
                border = BorderStroke(1.dp, Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFFAF9F5),
                                    Color(0xFFF3F1EA),
                                    Color(0xFFECE9DF)
                                )
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // ── 1. Top Segmented Mode Filter: [ All Quotes ]  [ ♥ Liked (N) ] + Close ──
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFEAE7DF),
                                border = BorderStroke(1.dp, Color(0xFFDFDCD2))
                            ) {
                                Row(
                                    modifier = Modifier.padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // All Quotes Tab
                                    val allSelected = !showLikedOnly
                                    Surface(
                                        shape = CircleShape,
                                        color = if (allSelected) Color.White else Color.Transparent,
                                        shadowElevation = if (allSelected) 1.dp else 0.dp,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                showLikedOnly = false
                                            }
                                            .testTag("quotes_filter_all")
                                    ) {
                                        Text(
                                            text = "All Quotes",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = if (allSelected) DeepInk else TextMutedSlate,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                                        )
                                    }

                                    // Liked ♥ Tab ("the ones with heart can be accessed alone")
                                    val likedSelected = showLikedOnly
                                    Surface(
                                        shape = CircleShape,
                                        color = if (likedSelected) Color.White else Color.Transparent,
                                        shadowElevation = if (likedSelected) 1.dp else 0.dp,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                showLikedOnly = true
                                            }
                                            .testTag("quotes_filter_liked")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = null,
                                                tint = if (likedSelected || bookmarkedNumbers.isNotEmpty()) {
                                                    Color(0xFFE11D48)
                                                } else {
                                                    TextMutedSlate
                                                },
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = if (bookmarkedNumbers.isEmpty()) {
                                                    "Liked"
                                                } else {
                                                    "Liked (${bookmarkedNumbers.size})"
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (likedSelected) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 12.sp
                                                ),
                                                color = if (likedSelected) DeepInk else TextMutedSlate
                                            )
                                        }
                                    }
                                }
                            }

                            // Close Icon Pill
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.05f),
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { onDismiss() }
                                    .testTag("daily_quote_close_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close Quote",
                                        tint = Color(0xFF454549),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        HorizontalDivider(
                            color = Color.Black.copy(alpha = 0.07f),
                            thickness = 1.dp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // ── 2. Swipeable HorizontalPager for Quotes (or Empty Liked State) ──
                        if (displayedQuotes.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 44.dp, horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE11D48).copy(alpha = 0.10f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FavoriteBorder,
                                        contentDescription = null,
                                        tint = Color(0xFFE11D48),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = "No Liked Quotes Yet",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    ),
                                    color = DeepInk
                                )
                                Text(
                                    text = "Tap the heart ♥ on any quote while swiping to save your favorites here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMutedSlate,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = DeepInk,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { showLikedOnly = false }
                                ) {
                                    Text(
                                        text = "Browse All Quotes",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        } else {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("daily_quote_pager")
                            ) { page ->
                                val pageQuote = displayedQuotes[page.coerceIn(0, displayedQuotes.lastIndex)]
                                val dynamicFontSize = when {
                                    pageQuote.text.length > 150 -> 22.sp
                                    pageQuote.text.length > 95 -> 25.sp
                                    pageQuote.text.length > 60 -> 28.sp
                                    else -> 31.sp
                                }
                                val dynamicLineHeight = when {
                                    pageQuote.text.length > 150 -> 30.sp
                                    pageQuote.text.length > 95 -> 34.sp
                                    pageQuote.text.length > 60 -> 37.sp
                                    else -> 40.sp
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    // Oversized Sculptural Quotation Mark (`“`)
                                    Text(
                                        text = "“",
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 58.sp,
                                            lineHeight = 46.sp
                                        ),
                                        color = DeepInk
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Quote Statement
                                    Text(
                                        text = pageQuote.text,
                                        style = MaterialTheme.typography.displaySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = dynamicFontSize,
                                            lineHeight = dynamicLineHeight,
                                            letterSpacing = (-0.6).sp
                                        ),
                                        color = DeepInk,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(end = 6.dp)
                                    )

                                    Spacer(modifier = Modifier.height(22.dp))

                                    // Author Block with Vertical Accent Bar
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .height(36.dp)
                                                .clip(CircleShape)
                                                .background(PinchCoralAccent)
                                        )

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = pageQuote.author,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 15.5.sp,
                                                    letterSpacing = (-0.2).sp
                                                ),
                                                color = DeepInk
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = pageQuote.authorRole,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = FontFamily.Serif,
                                                    fontStyle = FontStyle.Italic,
                                                    fontSize = 12.5.sp
                                                ),
                                                color = Color(0xFF6E6D68)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Subtle Swipe Hint & Position Counter (No Calendar Days)
                            Text(
                                text = "Swipe left or right • ${pagerState.currentPage + 1} of ${displayedQuotes.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ),
                                color = Color(0xFF84827B)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // ── 3. Interactive Bottom Bar: [< Prev]  [♥ Like]  [Share]  [Next >] ──
                            val activeQuote = currentQuote ?: displayedQuotes.first()
                            val isBookmarked = activeQuote.number in bookmarkedNumbers
                            val heartScale by animateFloatAsState(
                                targetValue = if (isBookmarked) 1.15f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "heartScale"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Previous Quote Button
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    shadowElevation = 2.dp,
                                    border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.06f)),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            if (displayedQuotes.isNotEmpty()) {
                                                val target = if (pagerState.currentPage > 0) {
                                                    pagerState.currentPage - 1
                                                } else {
                                                    displayedQuotes.lastIndex
                                                }
                                                scope.launch {
                                                    pagerState.animateScrollToPage(target)
                                                }
                                            }
                                        }
                                        .testTag("daily_quote_prev_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = "Previous Quote",
                                            tint = DeepInk,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                // Center Actions: Bookmark Heart + Share Quote
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Heart / Bookmark Toggle Pill
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isBookmarked) Color(0xFFFFE8EE) else Color.White,
                                        shadowElevation = 2.dp,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isBookmarked) Color(0xFFF43F5E).copy(alpha = 0.35f)
                                            else Color.Black.copy(alpha = 0.06f)
                                        ),
                                        modifier = Modifier
                                            .height(44.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                DailyQuotesRepository.toggleBookmark(context, activeQuote.number)
                                                bookmarkedNumbers = DailyQuotesRepository.getBookmarkedQuoteNumbers(context)
                                            }
                                            .testTag("daily_quote_bookmark_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Like Quote",
                                                tint = if (isBookmarked) Color(0xFFE11D48) else DeepInk,
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .graphicsLayer {
                                                        scaleX = heartScale
                                                        scaleY = heartScale
                                                    }
                                            )
                                            Text(
                                                text = if (isBookmarked) "Liked" else "Like",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.5.sp
                                                ),
                                                color = if (isBookmarked) Color(0xFFE11D48) else DeepInk
                                            )
                                        }
                                    }

                                    // Share Quote Button
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        shadowElevation = 2.dp,
                                        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.06f)),
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                val shareText = "“${activeQuote.text}”\n— ${activeQuote.author}"
                                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                }
                                                context.startActivity(
                                                    Intent.createChooser(sendIntent, "Share Quote")
                                                )
                                            }
                                            .testTag("daily_quote_share_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.IosShare,
                                                contentDescription = "Share Quote",
                                                tint = DeepInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                // Next Quote Button
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    shadowElevation = 2.dp,
                                    border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.06f)),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            if (displayedQuotes.isNotEmpty()) {
                                                val target = (pagerState.currentPage + 1) % displayedQuotes.size
                                                scope.launch {
                                                    pagerState.animateScrollToPage(target)
                                                }
                                            }
                                        }
                                        .testTag("daily_quote_next_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Next Quote",
                                            tint = DeepInk,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // ── 4. Primary Action Button — Explicit Crisp White Text on DeepInk Button ──
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepInk,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("daily_quote_continue_button")
                        ) {
                            Text(
                                text = "Make Today Productive",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    letterSpacing = (-0.1).sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Soft Light-Mode Editorial Quote Card for the Home Screen.
 * Supports horizontal swipe gestures to browse quotes, a direct "Liked ♥" filter button,
 * and zero day/date numbers.
 */
@Composable
fun DailyQuoteHomeCard(
    quote: MotivationalQuote,
    onOpenFullQuote: () -> Unit,
    onOpenLikedQuotes: () -> Unit = onOpenFullQuote,
    onPreviousQuote: () -> Unit = {},
    onNextQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isLiked by remember(quote.number) {
        mutableStateOf(DailyQuotesRepository.isBookmarked(context, quote.number))
    }
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(quote.number) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                    },
                    onDragEnd = {
                        if (dragAccumulated < -65f) {
                            onNextQuote()
                        } else if (dragAccumulated > 65f) {
                            onPreviousQuote()
                        }
                        dragAccumulated = 0f
                    }
                )
            }
            .clip(RoundedCornerShape(26.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = PinchCoralAccent),
                onClick = onOpenFullQuote
            )
            .testTag("home_daily_quote_card"),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFFF7F8FB),
        border = BorderStroke(1.dp, Color(0xFFE5E8F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Daily Motivation Label + Heart & Liked Collection Access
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
                            .background(PinchCoralAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatQuote,
                            contentDescription = null,
                            tint = PinchCoralAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "MOTIVATION • SWIPE FOR MORE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = TextMutedSlate
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Heart Toggle on Home Card
                    Surface(
                        shape = CircleShape,
                        color = if (isLiked) Color(0xFFFFE8EE) else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (isLiked) Color(0xFFF43F5E).copy(alpha = 0.35f) else Color(0xFFE2E6EF)
                        ),
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable {
                                isLiked = DailyQuotesRepository.toggleBookmark(context, quote.number)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Like Quote",
                                tint = if (isLiked) Color(0xFFE11D48) else DeepInk,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Open Hearted / Liked Quotes Alone
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE2E6EF)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onOpenLikedQuotes() }
                    ) {
                        Text(
                            text = "♥ Liked",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = DeepInk,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = quote,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                },
                label = "homeQuoteCardTransition"
            ) { targetQuote ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "“${targetQuote.text}”",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            lineHeight = 23.sp,
                            letterSpacing = (-0.2).sp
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(14.dp)
                                    .clip(CircleShape)
                                    .background(PinchCoralAccent)
                            )
                            Text(
                                text = targetQuote.author,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                ),
                                color = DeepInk
                            )
                        }

                        Text(
                            text = "Next →",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = TextMutedSlate,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onNextQuote() }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}
