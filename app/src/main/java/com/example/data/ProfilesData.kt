package com.example.data

import androidx.compose.ui.graphics.Color

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromMe: Boolean,
    val timestamp: String = "Now",
    val isRead: Boolean = true,
    val isImage: Boolean = false,
    val isVoice: Boolean = false,
    val voiceDuration: String = ""
)

data class DatingProfile(
    val id: String,
    val name: String,
    val age: Int,
    val city: String,
    val bio: String,
    val interests: List<String>,
    val imageUrlPlaceholderColor: Color,
    val matchOpenerKeyword: String,
    val emoji: String,
    val initialChatHistory: List<ChatMessage> = emptyList()
)

object ProfilesData {
    val list = listOf(
        DatingProfile(
            id = "p1",
            name = "Abitha",
            age = 24,
            city = "Chennai",
            bio = "AR Rahman midnight melodies is my permanent healing therapy. 🎵 Looking for someone who is ready to debate whether Marina or Besant Nagar has the better sundal and sunset. GVM movie addict. 🌅☕",
            interests = listOf("Filter Coffee ☕", "ECR Driving 🚗", "GVM Movies 🎬", "AR Rahman 🎶"),
            imageUrlPlaceholderColor = Color(0xFFFF4B72),
            matchOpenerKeyword = "AR Rahman Midnight Vibe",
            emoji = "👩🏽‍💼",
            initialChatHistory = listOf(
                ChatMessage("c1_1", "Vanakkam! Enna broad music taste? Midnight melodies selector-ah neenga? 😉", false, "10:15 AM"),
                ChatMessage("c1_2", "Aama, Rahman melodies keta instant peace! Especially rainy drive flow.", true, "10:18 AM"),
                ChatMessage("c1_3", "Apdina namma vibe sync heavy-ah iruke! First meet-ku filter coffee pathi enna nenaikuringa? ☕", false, "10:20 AM")
            )
        ),
        DatingProfile(
            id = "p2",
            name = "Karthik",
            age = 26,
            city = "Coimbatore",
            bio = "Coimbatore regional street food critic. 🍛 Ready to ditch any aesthetic premium European cafe for local road-side Atho or Kaalan anytime! Also major GVM background music vibe follower. Let's long drive! 🏎️",
            interests = listOf("Street Food 🍛", "Gautham Menon 🎬", "Anirudh Beats ⚡", "Ooty Tea ☕"),
            imageUrlPlaceholderColor = Color(0xFF900C3F),
            matchOpenerKeyword = "Kaalan & Ooty Tea Combo",
            emoji = "👨🏽‍💼",
            initialChatHistory = listOf(
                ChatMessage("c2_1", "Ooty Tea or Hot Filter Coffee in heavy rain? Choose wisely!", false, "Yesterday"),
                ChatMessage("c2_2", "Ooty tea with local spicy kaalan of course!", true, "Yesterday"),
                ChatMessage("c2_3", "Ultimate combo! Adhuthan perfect dating vibe. High-budget cafe pasta lam build-up dhaan. 😂☕", false, "Yesterday")
            )
        ),
        DatingProfile(
            id = "p3",
            name = "Tara",
            age = 24,
            city = "Trichy",
            bio = "Part-time artist and classical dancer. 🪔 Will you hold my hand safely even while navigating T. Nagar's crazy Ranganathan Street festive crowd? 🛍️ Let's melt into Hariharan sir's deep classical melodies inside a nice ECR breeze ride.",
            interests = listOf("Margazhi Kolam 🪔", "Ranganathan Street 🛍️", "Hariharan Voice 🎶", "Peaceful Temples 🕌"),
            imageUrlPlaceholderColor = Color(0xFF6B4BFF),
            matchOpenerKeyword = "Margazhi & Classical Sync",
            emoji = "👩🏽",
            initialChatHistory = emptyList() // User can start chat
        ),
        DatingProfile(
            id = "p4",
            name = "Surya",
            age = 27,
            city = "Madurai",
            bio = "Madurai's famous Jigarthanda is my sweet fuel. 🍧 Weekend explorer, driving along East Coast Road (ECR) breeze. Ready for deep conversations about old Thanjavur / Madurai temple architectures.",
            interests = listOf("Jigarthanda 🍧", "ECR Breeze 🌊", "Thanjavur Temples 🕌", "Vijay Fans Club 🎬"),
            imageUrlPlaceholderColor = Color(0xFFFF8B4B),
            matchOpenerKeyword = "Jigarthanda Sweet Talks",
            emoji = "👨🏽",
            initialChatHistory = emptyList() // User can start chat
        ),
        DatingProfile(
            id = "p5",
            name = "Sneha",
            age = 25,
            city = "Bangalore",
            bio = "Techie girl but heart-fully bound to traditional Tamil cultures. 🏡 Margazhi kolam drawer, and sweet-fully explodes crackers during Diwali. Fluent in multi-slangs. Looking for a high-level multitasker!",
            interests = listOf("Margazhi Art 🎨", "Diwali Crackers 💥", "Filter Coffee ☕", "AR Rahman 🎶"),
            imageUrlPlaceholderColor = Color(0xFF00B4D8),
            matchOpenerKeyword = "Conservative & Rowdy Combo",
            emoji = "👩🏽‍💻",
            initialChatHistory = listOf(
                ChatMessage("c5_1", "Hai Sneha! IT techie zone-ah neenga? Bengaluru local standard filters correct-ah? 💻", true, "3 days ago"),
                ChatMessage("c5_2", "Haha aama, standard IT stress. But filter coffee makes me high! Namma Chennai filter is unmatched though. 😉☕", false, "3 days ago")
            )
        )
    )
}
