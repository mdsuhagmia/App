package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val role: String = "reader",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Bookmark(
    @DocumentId val id: String = "",
    val articleId: String = "",
    val title: String = "",
    val categoryId: String = "",
    val upazilaId: String = "",
    val imageUrl: String? = null,
    val publishedLabel: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReporterProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val upazilaId: String = "jamalpur_sadar",
    val bio: String = "",
    val photoUrl: String? = null,
    val status: String = "pending",
    val articleCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NewsArticle(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val reporterName: String = "",
    val source: String = "জামালপুর নিউজ ২৪",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val categoryId: String = "jamalpur",
    val upazilaId: String = "jamalpur_sadar",
    val imageUrl: String? = null,
    val videoUrl: String? = null,
    val status: String = "pending",
    val breaking: Boolean = false,
    val featured: Boolean = false,
    val sample: Boolean = false,
    val viewsCount: Long = 0L,
    val reviewNote: String? = null,
    val publishedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NewsCategory(
    @DocumentId val id: String = "",
    val nameBn: String = "",
    val slug: String = "",
    val orderIndex: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UpazilaSection(
    @DocumentId val id: String = "",
    val nameBn: String = "",
    val slug: String = "",
    val description: String = "",
    val orderIndex: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object PortalConstants {
    const val BOOTSTRAPPED_ADMIN_EMAIL = "mdshohagmia53200@gmail.com"
    const val DEFAULT_SOURCE = "জামালপুর নিউজ ২৪"
}

object DefaultPortalData {
    val defaultUpazilas: List<UpazilaSection> = listOf(
        UpazilaSection(
            id = "jamalpur_sadar",
            nameBn = "জামালপুর সদর",
            slug = "jamalpur_sadar",
            description = "জামালপুর জেলার প্রশাসনিক কেন্দ্র, শিক্ষা ও বাণিজ্যিক প্রাণকেন্দ্রের সকল খবর।",
            orderIndex = 1L,
            active = true
        ),
        UpazilaSection(
            id = "melandaha",
            nameBn = "মেলান্দহ",
            slug = "melandaha",
            description = "মেলান্দহ উপজেলার কৃষি, শিক্ষা ও স্থানীয় উন্নয়নের সর্বশেষ সংবাদ।",
            orderIndex = 2L,
            active = true
        ),
        UpazilaSection(
            id = "islampur",
            nameBn = "ইসলামপুর",
            slug = "islampur",
            description = "যমুনা ও ব্রহ্মপুত্র তীরবর্তী ইসলামপুর উপজেলার জনজীবন ও চরাঞ্চলের সংবাদ।",
            orderIndex = 3L,
            active = true
        ),
        UpazilaSection(
            id = "dewanganj",
            nameBn = "দেওয়ানগঞ্জ",
            slug = "dewanganj",
            description = "দেওয়ানগঞ্জ উপজেলার নদীভাঙন, যোগাযোগ ও স্থানীয় প্রশাসনের খবর।",
            orderIndex = 4L,
            active = true
        ),
        UpazilaSection(
            id = "sarishabari",
            nameBn = "সরিষাবাড়ী",
            slug = "sarishabari",
            description = "সরিষাবাড়ী উপজেলার শিল্প, ব্যবসা, কৃষি ও নাগরিক জীবনের প্রতিবেদন।",
            orderIndex = 5L,
            active = true
        ),
        UpazilaSection(
            id = "madarganj",
            nameBn = "মাদারগঞ্জ",
            slug = "madarganj",
            description = "মাদারগঞ্জ উপজেলার শিক্ষা, স্বাস্থ্য, মৎস্য ও গ্রামীণ উন্নয়নের খবর।",
            orderIndex = 6L,
            active = true
        ),
        UpazilaSection(
            id = "bakshiganj",
            nameBn = "বকশীগঞ্জ",
            slug = "bakshiganj",
            description = "সীমান্তবর্তী বকশীগঞ্জ উপজেলার পাহাড়, পর্যটন, কৃষি ও জনসংবাদ।",
            orderIndex = 7L,
            active = true
        )
    )

    val defaultCategories: List<NewsCategory> = listOf(
        NewsCategory(id = "latest", nameBn = "সর্বশেষ সংবাদ", slug = "latest", orderIndex = 1L, active = true),
        NewsCategory(id = "jamalpur", nameBn = "জামালপুর", slug = "jamalpur", orderIndex = 2L, active = true),
        NewsCategory(id = "national", nameBn = "জাতীয়", slug = "national", orderIndex = 3L, active = true),
        NewsCategory(id = "politics", nameBn = "রাজনীতি", slug = "politics", orderIndex = 4L, active = true),
        NewsCategory(id = "education", nameBn = "শিক্ষা", slug = "education", orderIndex = 5L, active = true),
        NewsCategory(id = "health", nameBn = "স্বাস্থ্য", slug = "health", orderIndex = 6L, active = true),
        NewsCategory(id = "sports", nameBn = "খেলাধুলা", slug = "sports", orderIndex = 7L, active = true),
        NewsCategory(id = "agriculture", nameBn = "কৃষি", slug = "agriculture", orderIndex = 8L, active = true),
        NewsCategory(id = "crime", nameBn = "অপরাধ", slug = "crime", orderIndex = 9L, active = true),
        NewsCategory(id = "accident", nameBn = "দুর্ঘটনা", slug = "accident", orderIndex = 10L, active = true),
        NewsCategory(id = "weather", nameBn = "আবহাওয়া", slug = "weather", orderIndex = 11L, active = true),
        NewsCategory(id = "jobs", nameBn = "চাকরি", slug = "jobs", orderIndex = 12L, active = true),
        NewsCategory(id = "entertainment", nameBn = "বিনোদন", slug = "entertainment", orderIndex = 13L, active = true)
    )

    fun buildAdminSampleArticles(adminUid: String): List<NewsArticle> = listOf(
        NewsArticle(
            id = "sample_jamalpur_sadar_1",
            authorId = adminUid,
            reporterName = "নমুনা ডেস্ক",
            source = "নমুনা কনটেন্ট",
            title = "[নমুনা] জামালপুর সদরে ব্রহ্মপুত্র পাড়ে সবুজ উদ্যান ও সড়ক উন্নয়ন পরিকল্পনা",
            summary = "নমুনা প্রতিবেদন: শহরের নাগরিক সুবিধা বাড়াতে নদী তীরবর্তী এলাকায় নতুন প্রকল্পের খসড়া আলোচনা হয়েছে।",
            content = "সতর্কতা: এটি শুধুমাত্র অ্যাপের ডিজাইন ও লেআউট প্রদর্শনের জন্য অ্যাডমিন কর্তৃক যুক্ত একটি নমুনা প্রতিবেদন। বাস্তব সংবাদ প্রকাশের পর অ্যাডমিন ড্যাশবোর্ড থেকে নমুনা সংবাদটি মুছে ফেলা যাবে।\n\nজামালপুর শহরের পুরাতন ব্রহ্মপুত্র নদের তীরে পরিবেশবান্ধব হাঁটার পথ, আলোকসজ্জা ও বিনোদন উদ্যান গড়ে তোলার বিষয়ে স্থানীয় নাগরিক সমাজ ও সংশ্লিষ্ট দপ্তরের মধ্যে মতবিনিময় সভা অনুষ্ঠিত হওয়ার নমুনা বিবরণ এখানে যুক্ত করা হয়েছে।",
            categoryId = "jamalpur",
            upazilaId = "jamalpur_sadar",
            status = "published",
            breaking = true,
            featured = true,
            sample = true,
            viewsCount = 120L
        ),
        NewsArticle(
            id = "sample_islampur_agri_2",
            authorId = adminUid,
            reporterName = "নমুনা প্রতিনিধি",
            source = "নমুনা কনটেন্ট",
            title = "[নমুনা] ইসলামপুর ও দেওয়ানগঞ্জে আধুনিক ভুট্টা ও পাট চাষে কৃষকদের আগ্রহ বৃদ্ধি",
            summary = "নমুনা প্রতিবেদন: চরাঞ্চলের উর্বর জমিতে উচ্চফলনশীল জাতের আবাদ নিয়ে কৃষি সম্প্রসারণ পরামর্শ।",
            content = "সতর্কতা: এটি একটি স্পষ্টভাবে চিহ্নিত নমুনা সংবাদ। প্রকৃত সংবাদ হিসেবে বিবেচনা করবেন না।\n\nইসলামপুর ও দেওয়ানগঞ্জের চরাঞ্চলে আধুনিক সেচ প্রযুক্তি ও জৈব সার ব্যবহারের মাধ্যমে ফসলের উৎপাদনশীলতা বাড়ানোর নানা দিক এই নমুনা প্রতিবেদনে তুলে ধরা হয়েছে।",
            categoryId = "agriculture",
            upazilaId = "islampur",
            status = "published",
            breaking = false,
            featured = true,
            sample = true,
            viewsCount = 85L
        ),
        NewsArticle(
            id = "sample_sarishabari_video_3",
            authorId = adminUid,
            reporterName = "নমুনা ভিডিও ডেস্ক",
            source = "নমুনা কনটেন্ট",
            title = "[নমুনা] সরিষাবাড়ীতে জেলা পর্যায়ের আন্তঃস্কুল ক্রীড়া প্রতিযোগিতা অনুষ্ঠিত",
            summary = "নমুনা ভিডিও প্রতিবেদন: বিভিন্ন শিক্ষা প্রতিষ্ঠানের শিক্ষার্থীদের অংশগ্রহণে উৎসবমুখর ক্রীড়া আয়োজন।",
            content = "সতর্কতা: এটি শুধুমাত্র ভিডিও সংবাদ কার্ড পরীক্ষার জন্য অ্যাডমিন কর্তৃক যুক্ত নমুনা কনটেন্ট।\n\nসরিষাবাড়ী উপজেলায় মাধ্যমিক বিদ্যালয়ের শিক্ষার্থীদের নিয়ে আয়োজিত বার্ষিক ক্রীড়া ও সাংস্কৃতিক প্রতিযোগিতার নমুনা প্রতিবেদন এখানে সংযুক্ত রয়েছে।",
            categoryId = "sports",
            upazilaId = "sarishabari",
            videoUrl = "https://www.youtube.com",
            status = "published",
            breaking = false,
            featured = false,
            sample = true,
            viewsCount = 64L
        )
    )
}

object BengaliFormatter {
    private val digits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val monthsBn = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    fun toBengaliDigits(value: Long): String = toBengaliDigits(value.toString())

    fun toBengaliDigits(value: Int): String = toBengaliDigits(value.toString())

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(digits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDateTime(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: return "এখনই"
        val day = SimpleDateFormat("d", Locale.ENGLISH).format(date)
        val monthIdx = (SimpleDateFormat("M", Locale.ENGLISH).format(date).toIntOrNull() ?: 1) - 1
        val year = SimpleDateFormat("yyyy", Locale.ENGLISH).format(date)
        val time = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(date)
            .replace("AM", "সকাল")
            .replace("PM", "বিকাল/সন্ধ্যা")
        val monthName = monthsBn.getOrElse(monthIdx) { "" }
        return "${toBengaliDigits(day)} $monthName ${toBengaliDigits(year)}, ${toBengaliDigits(time)}"
    }

    fun formatShortDate(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: Date()
        val day = SimpleDateFormat("d", Locale.ENGLISH).format(date)
        val monthIdx = (SimpleDateFormat("M", Locale.ENGLISH).format(date).toIntOrNull() ?: 1) - 1
        val year = SimpleDateFormat("yyyy", Locale.ENGLISH).format(date)
        return "${toBengaliDigits(day)} ${monthsBn.getOrElse(monthIdx) { "" }} ${toBengaliDigits(year)}"
    }

    fun statusLabelBn(status: String): String = when (status) {
        "published" -> "প্রকাশিত"
        "pending" -> "অনুমোদনের অপেক্ষায়"
        "unpublished" -> "অপ্রকাশিত"
        "rejected" -> "প্রত্যাখ্যাত"
        "approved" -> "অনুমোদিত"
        "suspended" -> "স্থগিত"
        else -> status
    }
}
