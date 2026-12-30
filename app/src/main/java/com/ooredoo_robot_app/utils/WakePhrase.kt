package com.ooredoo_robot_app.utils

/**
 * What wakes the Idle screen, as speech recognizers write it, for both the Android and the Robot SDK
 * recognizer: "Hi Obot", a plain "hello" or "hi", or one of the robot vendor's Chinese wake words.
 */
object WakePhrase {
    private val CHINESE = Regex("[\\u3000-\\u303F\\u4E00-\\u9FFF\\uFF00-\\uFFEF]")

    // The vendor's words: ha1 lou2 ha1 lou2, ni3 hao3 xiao3 yu2, xiao3 yu2 xiao3 yu2.
    // "Hello" is written in more than one way in Chinese.
    private val VENDOR_PHRASE = Regex("(哈[喽啰罗]){2}|你好小鱼|(小鱼){2}")

    // The recognizer can put spaces and punctuation between Chinese characters
    private val SEPARATORS = Regex("[\\s\\p{P}]")

    // Whole words only, so "this" or "Delhi" do not count. "Hey" counts only with "Obot",
    // which recognizers often misspell.
    private val PHRASE = Regex(
        "\\b(hello|hi)\\b|\\bhey\\W*(o[\\s-]?bot|oh[\\s-]?bot|oh[\\s-]?bought|ubot|abot|abort|hobot|robot)\\b",
        RegexOption.IGNORE_CASE
    )

    fun matches(text: String): Boolean =
        VENDOR_PHRASE.containsMatchIn(text.replace(SEPARATORS, "")) ||
            PHRASE.containsMatchIn(text.replace(CHINESE, " "))
}
