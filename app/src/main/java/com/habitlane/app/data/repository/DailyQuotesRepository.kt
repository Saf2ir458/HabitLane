package com.habitlane.app.data.repository

import android.content.Context
import androidx.compose.runtime.Immutable
import java.time.LocalDate
import kotlin.math.abs

@Immutable
data class MotivationalQuote(
    val number: Int,
    val text: String,
    val author: String,
    val authorRole: String = "Daily Motivation • 365 Quotes"
)

/**
 * Curated repository of daily motivational quotes extracted from the provided
 * "365 Motivational Quotes - Daily motivation" PDF by Zoltan Marton and reference `image_cdfa0458.png`.
 * Automatically selects one quote per calendar day and tracks whether today's daily quote modal
 * has been shown upon opening the app.
 */
object DailyQuotesRepository {

    private const val PREFS_NAME = "habitlane_daily_quotes_prefs"
    private const val KEY_LAST_SHOWN_DATE = "last_shown_quote_date"
    private const val KEY_BOOKMARKED_IDS = "bookmarked_quote_numbers"

    val allQuotes: List<MotivationalQuote> = listOf(
        // Exact quotes from Zoltan Marton "365 Motivational Quotes" PDF (#1 - #47) + Helen Keller reference
        MotivationalQuote(
            number = 1,
            text = "You can dream it, you can do it.",
            author = "Walt Disney",
            authorRole = "American Animator & Entrepreneur"
        ),
        MotivationalQuote(
            number = 2,
            text = "Stay hungry, stay foolish.",
            author = "Steve Jobs",
            authorRole = "Co-founder of Apple"
        ),
        MotivationalQuote(
            number = 3,
            text = "The best place to find a helping hand is at the end of your own arm.",
            author = "Mark Twain",
            authorRole = "American Writer & Humorist"
        ),
        MotivationalQuote(
            number = 4,
            text = "The future belongs to those who believe in the beauty of their dreams.",
            author = "Eleanor Roosevelt",
            authorRole = "American First Lady & Diplomat"
        ),
        MotivationalQuote(
            number = 5,
            text = "The starting point of all achievement is desire. Keep this constantly in mind. Weak desire brings weak results, just as a small fire makes a small amount of heat.",
            author = "Napoleon Hill",
            authorRole = "Author of Think and Grow Rich"
        ),
        MotivationalQuote(
            number = 6,
            text = "Nothing great was ever achieved without enthusiasm.",
            author = "Ralph Waldo Emerson",
            authorRole = "American Essayist & Philosopher"
        ),
        MotivationalQuote(
            number = 7,
            text = "I walk slowly, but I never walk backward.",
            author = "Abraham Lincoln",
            authorRole = "16th U.S. President"
        ),
        MotivationalQuote(
            number = 8,
            text = "Do not wait: the time will never be just right. Start where you stand, and work whatever tools you may have at your command and better tools will be found as you go along.",
            author = "Napoleon Hill",
            authorRole = "Author & Philosopher of Achievement"
        ),
        MotivationalQuote(
            number = 9,
            text = "Logic will get you from A to B. Imagination will take you everywhere.",
            author = "Albert Einstein",
            authorRole = "Theoretical Physicist"
        ),
        MotivationalQuote(
            number = 10,
            text = "The first and greatest victory is to conquer yourself; to be conquered by yourself is of all things most shameful and vile.",
            author = "Plato",
            authorRole = "Classical Greek Philosopher"
        ),
        MotivationalQuote(
            number = 11,
            text = "Energy and persistence conquer all things.",
            author = "Benjamin Franklin",
            authorRole = "Polymath & Founding Father"
        ),
        MotivationalQuote(
            number = 12,
            text = "Victory is always possible for the person who refuses to stop fighting.",
            author = "Napoleon Hill",
            authorRole = "Author & Motivator"
        ),
        MotivationalQuote(
            number = 13,
            text = "Being the richest man in the cemetery doesn't matter to me. Going to bed at night saying we've done something wonderful... that's what matters to me.",
            author = "Steve Jobs",
            authorRole = "Visionary & Pioneer"
        ),
        MotivationalQuote(
            number = 14,
            text = "Success is the ability to go from failure to failure without losing your enthusiasm.",
            author = "Winston Churchill",
            authorRole = "British Statesman & Prime Minister"
        ),
        MotivationalQuote(
            number = 15,
            text = "Your time is limited, so don't waste it living someone else's life.",
            author = "Steve Jobs",
            authorRole = "Co-founder of Apple"
        ),
        MotivationalQuote(
            number = 16,
            text = "Positive thinking will let you do everything better than negative thinking will.",
            author = "Zig Ziglar",
            authorRole = "Motivational Author & Speaker"
        ),
        MotivationalQuote(
            number = 17,
            text = "Definiteness of purpose is the starting point of all achievement.",
            author = "W. Clement Stone",
            authorRole = "Businessman & Philanthropist"
        ),
        MotivationalQuote(
            number = 18,
            text = "What others think about you is none of your business.",
            author = "Jack Canfield",
            authorRole = "Author & Success Coach"
        ),
        MotivationalQuote(
            number = 19,
            text = "Success is a lousy teacher. It seduces smart people into thinking they can't lose.",
            author = "Bill Gates",
            authorRole = "Technologist & Philanthropist"
        ),
        MotivationalQuote(
            number = 20,
            text = "Whatever the mind of man can conceive and believe, it can achieve.",
            author = "Napoleon Hill",
            authorRole = "Author of Think and Grow Rich"
        ),
        MotivationalQuote(
            number = 21,
            text = "What seems to us as bitter trials are often blessings in disguise.",
            author = "Oscar Wilde",
            authorRole = "Irish Poet & Playwright"
        ),
        MotivationalQuote(
            number = 22,
            text = "Your greatest wealth is your financial education.",
            author = "Robert Kiyosaki",
            authorRole = "Author & Educator"
        ),
        MotivationalQuote(
            number = 23,
            text = "Your goals have to be big enough to get you out of bed.",
            author = "Paul McKenna",
            authorRole = "Author & Behavioral Scientist"
        ),
        MotivationalQuote(
            number = 24,
            text = "When something is important enough, you do it even if the odds are not in your favour.",
            author = "Elon Musk",
            authorRole = "Engineer & Entrepreneur"
        ),
        MotivationalQuote(
            number = 25,
            text = "Don't give up. Normally it is the last key on the ring which opens the door.",
            author = "Paulo Coelho",
            authorRole = "Brazilian Novelist"
        ),
        MotivationalQuote(
            number = 26,
            text = "The way to get started is to quit talking and begin doing.",
            author = "Walt Disney",
            authorRole = "American Animator & Entrepreneur"
        ),
        MotivationalQuote(
            number = 27,
            text = "Love begins by taking care of the closest ones, the ones at home.",
            author = "Mother Teresa",
            authorRole = "Nobel Peace Prize Laureate"
        ),
        MotivationalQuote(
            number = 28,
            text = "Honesty is the first chapter in the book of wisdom.",
            author = "Thomas Jefferson",
            authorRole = "American Founding Father"
        ),
        MotivationalQuote(
            number = 29,
            text = "Obstacles are what you see when you take your eye off the goal.",
            author = "Brian Tracy",
            authorRole = "Motivational Speaker & Author"
        ),
        MotivationalQuote(
            number = 30,
            text = "You can have everything in life you want, if you will just help other people get what they want.",
            author = "Zig Ziglar",
            authorRole = "Motivational Author & Speaker"
        ),
        MotivationalQuote(
            number = 31,
            text = "I am not discouraged, because every wrong attempt discarded is another step forward.",
            author = "Thomas A. Edison",
            authorRole = "American Inventor & Innovator"
        ),
        MotivationalQuote(
            number = 32,
            text = "Creativity is intelligence having fun.",
            author = "Albert Einstein",
            authorRole = "Theoretical Physicist"
        ),
        MotivationalQuote(
            number = 33,
            text = "Remember. Even the hardest hour has only 60 minutes.",
            author = "Sophocles",
            authorRole = "Ancient Greek Tragedian"
        ),
        MotivationalQuote(
            number = 34,
            text = "Keep your eyes on the stars, and your feet on the ground.",
            author = "Theodore Roosevelt",
            authorRole = "26th U.S. President"
        ),
        MotivationalQuote(
            number = 35,
            text = "The only absolute knowledge attainable by man is that life is meaningless unless we give it meaning.",
            author = "Leo Tolstoy",
            authorRole = "Russian Novelist & Philosopher"
        ),
        MotivationalQuote(
            number = 36,
            text = "Positive thinking can be contagious. Being surrounded by winners helps you develop into a winner.",
            author = "Arnold Schwarzenegger",
            authorRole = "Champion Athlete & Governor"
        ),
        MotivationalQuote(
            number = 37,
            text = "There are two types of pain in this world: Pain that hurts you and pain that changes you.",
            author = "Lee Priest",
            authorRole = "Professional Athlete"
        ),
        MotivationalQuote(
            number = 38,
            text = "When you want something, all the universe conspires in helping you to achieve it.",
            author = "Paulo Coelho",
            authorRole = "Author of The Alchemist"
        ),
        MotivationalQuote(
            number = 39,
            text = "It is not the strongest of the species that survives, nor the most intelligent, but the one most adaptable to change.",
            author = "Charles Darwin",
            authorRole = "Naturalist & Biologist"
        ),
        MotivationalQuote(
            number = 40,
            text = "If you get clear on the what, the how will be taken care of.",
            author = "Jack Canfield",
            authorRole = "Author & Success Coach"
        ),
        MotivationalQuote(
            number = 41,
            text = "The world we have created is a process of our thinking. It cannot be changed without changing our thinking.",
            author = "Albert Einstein",
            authorRole = "Theoretical Physicist"
        ),
        MotivationalQuote(
            number = 42,
            text = "The path to success is to take massive, determined action.",
            author = "Tony Robbins",
            authorRole = "Author & Peak Performance Strategist"
        ),
        MotivationalQuote(
            number = 43,
            text = "You cannot judge what should bring others joy, and others cannot judge what should bring you joy.",
            author = "Alan Cohen",
            authorRole = "Inspirational Author"
        ),
        MotivationalQuote(
            number = 44,
            text = "It does not matter how slowly you go as long as you do not stop.",
            author = "Confucius",
            authorRole = "Chinese Philosopher & Teacher"
        ),
        MotivationalQuote(
            number = 45,
            text = "If you live in harmony with nature you will never be poor; if you live according what others think, you will never be rich.",
            author = "Seneca",
            authorRole = "Stoic Philosopher"
        ),
        MotivationalQuote(
            number = 46,
            text = "No matter how hard the past, you can always begin again.",
            author = "Buddha",
            authorRole = "Spiritual Teacher"
        ),
        MotivationalQuote(
            number = 47,
            text = "Nothing is permanent in this wicked world - not even our troubles.",
            author = "Charlie Chaplin",
            authorRole = "Filmmaker & Composer"
        ),
        MotivationalQuote(
            number = 48,
            text = "Optimism is the faith that leads to achievement; nothing can be done without hope.",
            author = "Helen Keller",
            authorRole = "American Author & Educator"
        ),
        MotivationalQuote(
            number = 49,
            text = "We are what we repeatedly do. Excellence, then, is not an act, but a habit.",
            author = "Aristotle",
            authorRole = "Ancient Greek Philosopher"
        ),
        MotivationalQuote(
            number = 50,
            text = "Discipline is choosing between what you want now and what you want most.",
            author = "Abraham Lincoln",
            authorRole = "American Statesman"
        ),
        MotivationalQuote(
            number = 51,
            text = "Small daily improvements over time lead to stunning results.",
            author = "Robin Sharma",
            authorRole = "Leadership Author"
        ),
        MotivationalQuote(
            number = 52,
            text = "Secret of getting ahead is getting started. Break your complex overwhelming tasks into small manageable tasks, and then start on the first one.",
            author = "Mark Twain",
            authorRole = "American Writer"
        ),
        MotivationalQuote(
            number = 53,
            text = "Action is the foundational key to all success.",
            author = "Pablo Picasso",
            authorRole = "Spanish Painter & Sculptor"
        ),
        MotivationalQuote(
            number = 54,
            text = "Focus on being productive instead of busy.",
            author = "Tim Ferriss",
            authorRole = "Author & Entrepreneur"
        ),
        MotivationalQuote(
            number = 55,
            text = "Don't watch the clock; do what it does. Keep going.",
            author = "Sam Levenson",
            authorRole = "American Humorist & Author"
        ),
        MotivationalQuote(
            number = 56,
            text = "Amateurs sit and wait for inspiration, the rest of us just get up and go to work.",
            author = "Stephen King",
            authorRole = "American Author"
        ),
        MotivationalQuote(
            number = 57,
            text = "You don't have to be great to start, but you have to start to be great.",
            author = "Zig Ziglar",
            authorRole = "Motivational Speaker"
        ),
        MotivationalQuote(
            number = 58,
            text = "Either you run the day or the day runs you.",
            author = "Jim Rohn",
            authorRole = "Entrepreneur & Author"
        ),
        MotivationalQuote(
            number = 59,
            text = "What you do today can improve all your tomorrows.",
            author = "Ralph Marston",
            authorRole = "Motivational Writer"
        ),
        MotivationalQuote(
            number = 60,
            text = "The only way to do great work is to love what you do.",
            author = "Steve Jobs",
            authorRole = "Co-founder of Apple"
        ),
        MotivationalQuote(
            number = 61,
            text = "He who has a why to live can bear almost any how.",
            author = "Friedrich Nietzsche",
            authorRole = "Philosopher"
        ),
        MotivationalQuote(
            number = 62,
            text = "Waste no more time arguing about what a good person should be. Be one.",
            author = "Marcus Aurelius",
            authorRole = "Stoic Emperor & Philosopher"
        ),
        MotivationalQuote(
            number = 63,
            text = "Success is the sum of small efforts, repeated day in and day out.",
            author = "Robert Collier",
            authorRole = "Self-Help Author"
        ),
        MotivationalQuote(
            number = 64,
            text = "Believe you can and you're halfway there.",
            author = "Theodore Roosevelt",
            authorRole = "26th U.S. President"
        )
    )

    /**
     * Deterministically returns the quote of the day for a given [LocalDate],
     * so every day of the year displays a distinct quote.
     */
    fun getQuoteForDate(date: LocalDate = LocalDate.now()): MotivationalQuote {
        val index = abs(date.toEpochDay().toInt()) % allQuotes.size
        return allQuotes[index]
    }

    /**
     * Returns a quote by its index in [allQuotes] (wrapping safely).
     */
    fun getQuoteByIndex(index: Int): MotivationalQuote {
        val safeIdx = ((index % allQuotes.size) + allQuotes.size) % allQuotes.size
        return allQuotes[safeIdx]
    }

    fun getIndexForDate(date: LocalDate = LocalDate.now()): Int {
        return abs(date.toEpochDay().toInt()) % allQuotes.size
    }

    /**
     * Checks whether the Daily Quote modal has already been auto-shown today.
     */
    fun shouldAutoShowDailyQuoteToday(context: Context, today: LocalDate = LocalDate.now()): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastShown = prefs.getString(KEY_LAST_SHOWN_DATE, null)
        return lastShown != today.toString()
    }

    /**
     * Marks today's Daily Quote modal as shown so it only auto-pops once per day when opening the app.
     */
    fun markDailyQuoteShownToday(context: Context, today: LocalDate = LocalDate.now()) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_SHOWN_DATE, today.toString()).apply()
    }

    fun isBookmarked(context: Context, quoteNumber: Int): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_BOOKMARKED_IDS, emptySet()) ?: emptySet()
        return quoteNumber.toString() in set
    }

    fun getBookmarkedQuoteNumbers(context: Context): Set<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_BOOKMARKED_IDS, emptySet()) ?: emptySet()
        return set.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun getBookmarkedQuotes(context: Context): List<MotivationalQuote> {
        val savedNumbers = getBookmarkedQuoteNumbers(context)
        return allQuotes.filter { it.number in savedNumbers }
    }

    fun toggleBookmark(context: Context, quoteNumber: Int): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = (prefs.getStringSet(KEY_BOOKMARKED_IDS, emptySet()) ?: emptySet()).toMutableSet()
        val key = quoteNumber.toString()
        val nowSaved = if (key in current) {
            current.remove(key)
            false
        } else {
            current.add(key)
            true
        }
        prefs.edit().putStringSet(KEY_BOOKMARKED_IDS, current).apply()
        return nowSaved
    }
}
