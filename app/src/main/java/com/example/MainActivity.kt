package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.CuratedOpener
import com.example.data.CuratedOpeners
import com.example.data.SavedOpener
import com.example.ui.AiGenerationUiState
import com.example.ui.MainViewModel
import com.example.ui.AppScreen
import com.example.ui.MainTab
import com.example.ui.SplashScreen
import com.example.ui.WelcomeScreen
import com.example.ui.LoginScreen
import com.example.ui.ProfileSetupScreen
import com.example.ui.SwipeScreen
import com.example.ui.MatchPopup
import com.example.ui.ChatListScreen
import com.example.ui.ChatActiveScreen
import com.example.ui.UserProfileScreen
import com.example.ui.PremiumUpgradeScreen
import com.example.ui.SettingsScreen
import com.example.data.ProfilesData
import com.example.data.ChatMessage
import com.example.data.DatingProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    TamilCupidApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun TamilCupidApp(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory(LocalContext.current.applicationContext as android.app.Application))
) {
    val context = LocalContext.current
    val clipboardManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }
    val scope = rememberCoroutineScope()

    // Observe Saved Favorites from Room
    val savedOpeners by viewModel.savedOpeners.collectAsStateWithLifecycle()

    // Form Flows
    val recipientName by viewModel.recipientName.collectAsStateWithLifecycle()
    val interests by viewModel.interests.collectAsStateWithLifecycle()
    val selectedVibe by viewModel.selectedVibe.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val lastGeneratedMessage by viewModel.lastGeneratedMessage.collectAsStateWithLifecycle()

    // ---------------- PREMIUM APP ROUTING STATES ----------------
    var currentScreen by remember { mutableStateOf(AppScreen.Splash) }
    var activeTabInMain by remember { mutableStateOf(MainTab.Swipe) }
    var currentTabInLibrary by remember { mutableStateOf(0) } // Tabs inside Icebreaker segment (0: Curated, 1: AI, 2: Favorites)

    // User Profile settings managed in setup onboarding
    var userNameSetting by remember { mutableStateOf("Rajesh") }
    var userHometownSetting by remember { mutableStateOf("Chennai") }

    // Tinder-style Card Swipe stack state
    var activeProfileIndex by remember { mutableStateOf(0) }
    var matchedProfileForPopup by remember { mutableStateOf<DatingProfile?>(null) }
    var activeChatProfile by remember { mutableStateOf<DatingProfile?>(null) }

    // Navigation and premium full-page sheets state overrides
    var showPremiumGoldPage by remember { mutableStateOf(false) }
    var showSettingsPage by remember { mutableStateOf(false) }
    var isGeminiOpenerDrawerOpen by remember { mutableStateOf(false) }

    // Chat dynamic messages list mapped to user actions and mock replies
    val chatMessagesStateMap = remember {
        mutableStateMapOf<String, List<ChatMessage>>().apply {
            ProfilesData.list.forEach { profile ->
                put(profile.id, profile.initialChatHistory)
            }
        }
    }

    // Active matches that can appear in Chats segment (preloaded with those with initial history)
    val chatMatchesList = remember {
        mutableStateListOf<DatingProfile>().apply {
            ProfilesData.list.forEach { profile ->
                if (profile.initialChatHistory.isNotEmpty()) {
                    add(profile)
                }
            }
        }
    }

    // Floating short confirmation Alert notifications (Copied successfully, Gold activated)
    var shownToastMessage by remember { mutableStateOf<String?>(null) }

    // Preset Library variables
    val categories = listOf("Icebreakers 💬", "Cinema 🎬", "Foodie ☕", "Traditional 🪔", "IT & Tech 💻", "Local Slang 😎")
    var activeCuratedCategory by remember { mutableStateOf("Icebreakers 💬") }

    val filteredCuratedList = remember(activeCuratedCategory) {
        CuratedOpeners.list.filter { it.category == activeCuratedCategory }
    }

    // Helper Action closures
    val onCopyText: (String) -> Unit = { textToCopy ->
        val clip = ClipData.newPlainText("Tamil Cupid Message", textToCopy)
        clipboardManager.setPrimaryClip(clip)
        scope.launch {
            shownToastMessage = "Line copied successfully!"
            delay(1500)
            shownToastMessage = null
        }
    }

    val onShareText = { textToShare: String ->
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, textToShare)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share with your Match via")
        context.startActivity(shareIntent)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RosewoodDarkBg)
    ) {
        // Main Screen dispatcher
        Crossfade(
            targetState = currentScreen,
            modifier = Modifier.fillMaxSize()
        ) { screen ->
            when (screen) {
                AppScreen.Splash -> {
                    SplashScreen(
                        onSplashFinished = { currentScreen = AppScreen.Welcome }
                    )
                }
                AppScreen.Welcome -> {
                    WelcomeScreen(
                        onNavigateToLogin = { currentScreen = AppScreen.Login },
                        onNavigateToSetup = { currentScreen = AppScreen.ProfileSetup }
                    )
                }
                AppScreen.Login -> {
                    LoginScreen(
                        onLoginSuccess = { currentScreen = AppScreen.Main }
                    )
                }
                AppScreen.ProfileSetup -> {
                    ProfileSetupScreen(
                        onSetupComplete = { name, location ->
                            userNameSetting = name
                            userHometownSetting = location
                            currentScreen = AppScreen.Main
                        }
                    )
                }
                AppScreen.Main -> {
                    // Standard core layout with high-end luxury bottom tabs!
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = RosewoodDarkBg,
                        bottomBar = {
                            NavigationBar(
                                containerColor = OffRosewoodSurface,
                                contentColor = CupidRose,
                                modifier = Modifier.height(80.dp)
                            ) {
                                // Tab 1: Swipe Card Pool
                                NavigationBarItem(
                                    selected = activeTabInMain == MainTab.Swipe,
                                    onClick = { activeTabInMain = MainTab.Swipe },
                                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Swipe") },
                                    label = { Text("Swipe", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CupidRose,
                                        selectedTextColor = CupidRose,
                                        unselectedIconColor = MutedText,
                                        unselectedTextColor = MutedText,
                                        indicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier.testTag("nav_tab_swipe")
                                )

                                // Tab 2: Icebreaker presets & generator hub (Our full pre-existing features!)
                                NavigationBarItem(
                                    selected = activeTabInMain == MainTab.Icebreakers,
                                    onClick = { activeTabInMain = MainTab.Icebreakers },
                                    icon = { Icon(Icons.Default.Star, contentDescription = "Icebreakers") },
                                    label = { Text("Icebreakers", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CupidRose,
                                        selectedTextColor = CupidRose,
                                        unselectedIconColor = MutedText,
                                        unselectedTextColor = MutedText,
                                        indicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier.testTag("nav_tab_presets")
                                )

                                // Tab 3: Match messages chat list
                                NavigationBarItem(
                                    selected = activeTabInMain == MainTab.ChatList,
                                    onClick = { activeTabInMain = MainTab.ChatList },
                                    icon = { Icon(Icons.Default.Send, contentDescription = "Messages") },
                                    label = { Text("Messages", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CupidRose,
                                        selectedTextColor = CupidRose,
                                        unselectedIconColor = MutedText,
                                        unselectedTextColor = MutedText,
                                        indicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier.testTag("nav_tab_chats")
                                )

                                // Tab 4: User settings and gold promo profiles
                                NavigationBarItem(
                                    selected = activeTabInMain == MainTab.MyProfile,
                                    onClick = { activeTabInMain = MainTab.MyProfile },
                                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CupidRose,
                                        selectedTextColor = CupidRose,
                                        unselectedIconColor = MutedText,
                                        unselectedTextColor = MutedText,
                                        indicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier.testTag("nav_tab_profile")
                                )
                            }
                        }
                    ) { scaffoldPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(scaffoldPadding)
                                .background(RosewoodDarkBg)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 600.dp)
                                    .align(Alignment.TopCenter)
                            ) {
                                when (activeTabInMain) {
                                    MainTab.Swipe -> {
                                        SwipeScreen(
                                            activeProfileIndex = activeProfileIndex,
                                            onNextProfile = {
                                                if (activeProfileIndex < ProfilesData.list.size) {
                                                    activeProfileIndex++
                                                } else {
                                                    activeProfileIndex = 0 // Reset deck
                                                }
                                            },
                                            onTriggerMatch = { profile ->
                                                matchedProfileForPopup = profile
                                            }
                                        )
                                    }
                                    MainTab.Icebreakers -> {
                                        // Renders the original app's custom header
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = "Tamil Cupid",
                                                        style = MaterialTheme.typography.displayMedium.copy(
                                                            fontWeight = FontWeight.Black,
                                                            fontSize = 28.sp,
                                                            brush = Brush.horizontalGradient(
                                                                colors = listOf(CupidRose, HotCoral, CupidGold)
                                                            )
                                                        )
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("💘", fontSize = 26.sp)
                                                }

                                                Surface(
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text(
                                                        text = "AI Hub",
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            color = CupidRose,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Formulate charming custom lines or browse our Tamil preset library for instant dates.",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        }

                                        // Renders original Material 3 Tabs
                                        TabRow(
                                            selectedTabIndex = currentTabInLibrary,
                                            containerColor = Color.Transparent,
                                            contentColor = CupidRose,
                                            indicator = { tabPositions ->
                                                TabRowDefaults.SecondaryIndicator(
                                                    Modifier.tabIndicatorOffset(tabPositions[currentTabInLibrary]),
                                                    color = CupidRose
                                                )
                                            },
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            Tab(
                                                selected = currentTabInLibrary == 0,
                                                onClick = { currentTabInLibrary = 0 },
                                                text = { Text("Curated Library", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                                icon = { Icon(Icons.Default.List, contentDescription = "Curated Library icon", modifier = Modifier.size(18.dp)) }
                                            )
                                            Tab(
                                                selected = currentTabInLibrary == 1,
                                                onClick = { currentTabInLibrary = 1 },
                                                text = { Text("AI Generator", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                                icon = { Icon(Icons.Default.Info, contentDescription = "AI Generator icon", modifier = Modifier.size(18.dp)) }
                                            )
                                            Tab(
                                                selected = currentTabInLibrary == 2,
                                                onClick = { currentTabInLibrary = 2 },
                                                text = { Text("Loved Book (${savedOpeners.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                                icon = { Icon(Icons.Default.Favorite, contentDescription = "Loved Book icon", modifier = Modifier.size(18.dp)) }
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Render the correct original branch smoothly
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                        ) {
                                            when (currentTabInLibrary) {
                                                0 -> CuratedLibraryScreen(
                                                    filteredList = filteredCuratedList,
                                                    categories = categories,
                                                    activeCategory = activeCuratedCategory,
                                                    onCategorySelect = { activeCuratedCategory = it },
                                                    onCopy = onCopyText,
                                                    onShare = onShareText,
                                                    onFavoriteToggle = { text, cat -> viewModel.toggleFavorite(text, cat) },
                                                    isFavoritedCheck = { text -> viewModel.isFavorited(text) }
                                                )
                                                1 -> AiGeneratorScreen(
                                                    name = recipientName,
                                                    onNameChange = { viewModel.recipientName.value = it },
                                                    interests = interests,
                                                    onInterestsChange = { viewModel.interests.value = it },
                                                    selectedVibe = selectedVibe,
                                                    onVibeSelect = { viewModel.selectedVibe.value = it },
                                                    selectedLanguage = selectedLanguage,
                                                    onLanguageSelect = { viewModel.selectedLanguage.value = it },
                                                    aiState = aiState,
                                                    onGenerate = { viewModel.generateOpeners() },
                                                    onReset = { viewModel.resetAiState() },
                                                    onCopy = onCopyText,
                                                    onShare = onShareText,
                                                    onAddToFavorites = { text -> viewModel.toggleFavorite(text, "AI Generated ✨") },
                                                    isFavoritedCheck = { text -> viewModel.isFavorited(text) }
                                                )
                                                2 -> SavedFavoritesScreen(
                                                    savedList = savedOpeners,
                                                    onDelete = { id -> viewModel.deleteSavedOpener(id) },
                                                    onCopy = onCopyText,
                                                    onShare = onShareText
                                                )
                                            }
                                        }
                                    }
                                    MainTab.ChatList -> {
                                        val activeChat = activeChatProfile
                                        if (activeChat != null) {
                                            // Actively inside a chat session! Render Screen 8
                                            val currentHistory = chatMessagesStateMap[activeChat.id] ?: emptyList()
                                            ChatActiveScreen(
                                                profile = activeChat,
                                                onBack = { activeChatProfile = null },
                                                onGeminiDrawerOpen = { isGeminiOpenerDrawerOpen = true },
                                                messagesList = currentHistory,
                                                onSendMessage = { newText ->
                                                    val history = chatMessagesStateMap[activeChat.id] ?: emptyList()
                                                    chatMessagesStateMap[activeChat.id] = history + ChatMessage(
                                                        id = System.currentTimeMillis().toString(),
                                                        text = newText,
                                                        isFromMe = true,
                                                        timestamp = "Just Now"
                                                    )

                                                    // Mock reply trigger
                                                    scope.launch {
                                                        delay(1200)
                                                        val historyUpdated = chatMessagesStateMap[activeChat.id] ?: emptyList()
                                                        chatMessagesStateMap[activeChat.id] = historyUpdated + ChatMessage(
                                                            id = (System.currentTimeMillis() + 1).toString(),
                                                            text = when (activeChat.id) {
                                                                "p1" -> "Aama! Filter coffee with AR Rahman tunes is the ultimate soul alignment. Let's make this date happen! ☕"
                                                                "p2" -> "OMG, I love Atho so much! Besant Nagar or Thiruvanmiyur local shop? You pick! 🍛"
                                                                "p3" -> "Haha, you are incredibly sweet! Hold my hand tight through Ranganathan Street is an oath. 🛍️"
                                                                "p4" -> "A Jigarthanda date along Madurai bypass is so movie-like! Semma vibe. 🌟"
                                                                else -> "Vanakkam! Semma punch line. Let's definitely talk more about namma vibes. 😉"
                                                            },
                                                            isFromMe = false,
                                                            timestamp = "Just Now"
                                                        )
                                                    }
                                                }
                                            )
                                        } else {
                                            // Standard list of matching chats! Render Screen 7
                                            ChatListScreen(
                                                chats = chatMatchesList,
                                                onSelectProfileChat = { tappedProfile ->
                                                    activeChatProfile = tappedProfile
                                                }
                                            )
                                        }
                                    }
                                    MainTab.MyProfile -> {
                                        UserProfileScreen(
                                            name = userNameSetting,
                                            location = userHometownSetting,
                                            onNavigateToPremiumUpgrade = { showPremiumGoldPage = true },
                                            onNavigateToSettings = { showSettingsPage = true }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==================== OVERLAYS / FLOATING PAGES ====================

        // Overlay: Match Popup Screen (Screen 6)
        AnimatedVisibility(
            visible = matchedProfileForPopup != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            val matchingUser = matchedProfileForPopup
            if (matchingUser != null) {
                MatchPopup(
                    profile = matchingUser,
                    onClose = {
                        // Dismiss popup, progress deck
                        if (activeProfileIndex < ProfilesData.list.size) {
                            activeProfileIndex++
                        }
                        matchedProfileForPopup = null
                    },
                    onStartChat = {
                        // Put inside active chat matches
                        if (!chatMatchesList.any { it.id == matchingUser.id }) {
                            chatMatchesList.add(matchingUser)
                        }
                        // Open Chat session of this person, shift tabs
                        activeChatProfile = matchingUser
                        activeTabInMain = MainTab.ChatList
                        matchedProfileForPopup = null
                        if (activeProfileIndex < ProfilesData.list.size) {
                            activeProfileIndex++
                        }
                    }
                )
            }
        }

        // Overlay: Premium Upgrade Gold Screen (Screen 10)
        AnimatedVisibility(
            visible = showPremiumGoldPage,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            PremiumUpgradeScreen(
                onClose = { showPremiumGoldPage = false },
                onActivateGold = {
                    scope.launch {
                        shownToastMessage = "👑 Welcome to GOLD Membership!"
                        delay(1500)
                        shownToastMessage = null
                    }
                    showPremiumGoldPage = false
                }
            )
        }

        // Overlay: Settings Screen (Screen 11)
        AnimatedVisibility(
            visible = showSettingsPage,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            SettingsScreen(
                onClose = { showSettingsPage = false },
                onLogout = {
                    // Reset to Welcome
                    currentScreen = AppScreen.Welcome
                    showSettingsPage = false
                }
            )
        }

        // Drawer Modal: Gemini Assistant inside active chats (Screen 8 AI integration!)
        AnimatedVisibility(
            visible = isGeminiOpenerDrawerOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val activeChatPartner = activeChatProfile
            if (activeChatPartner != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                        .testTag("gemini_chat_helper_drawer"),
                    colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    border = BorderStroke(1.dp, CupidGold.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Draft Gemini Opener for ${activeChatPartner.name} ✨",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CupidGold
                                )
                            )

                            IconButton(onClick = { isGeminiOpenerDrawerOpen = false }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Close Drawer", tint = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Consulting Gemini AI calibrated to her profile keywords: \"${activeChatPartner.matchOpenerKeyword}\"",
                            color = MutedText,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Select Vibe Buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("Filmy Romance 🎬", "Short & Sweet 🍯", "Tanglish 🗣️").forEach { vibe ->
                                val isSelected = selectedVibe == vibe
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (isSelected) CupidRose else RosewoodDarkBg,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(2.dp, if (isSelected) CupidRose else SoftGreyBorder, RoundedCornerShape(12.dp))
                                        .clickable {
                                            viewModel.selectedVibe.value = vibe
                                        }
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(vibe, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Active Draft State with loading progression
                        Crossfade(targetState = aiState) { state ->
                            when (state) {
                                is AiGenerationUiState.Idle -> {
                                    Button(
                                        onClick = {
                                            viewModel.recipientName.value = activeChatPartner.name
                                            viewModel.interests.value = activeChatPartner.matchOpenerKeyword
                                            viewModel.generateOpeners()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CupidRose),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text("Begin AI Generation with Gemini 🦾")
                                    }
                                }
                                is AiGenerationUiState.Generating -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                                        CircularProgressIndicator(color = CupidRose, modifier = Modifier.size(28.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Spelling love spells utilizing Gemini AI...", color = MutedText, fontSize = 12.sp)
                                    }
                                }
                                is AiGenerationUiState.Success -> {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = RosewoodDarkBg),
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                        border = BorderStroke(1.dp, CupidRose)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = state.response,
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                lineHeight = 18.sp
                                            )

                                            Spacer(modifier = Modifier.height(14.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                // Autofill button
                                                Button(
                                                    onClick = {
                                                        // Auto-wire straight into message chat box and close drawer!
                                                        scope.launch {
                                                            shownToastMessage = "Injected into chatbox!"
                                                            delay(1000)
                                                            shownToastMessage = null
                                                        }
                                                        isGeminiOpenerDrawerOpen = false
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = CupidRose),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Inject Opener 📝", fontSize = 11.sp)
                                                }

                                                // Clean State re-init
                                                OutlinedButton(
                                                    onClick = { viewModel.resetAiState() },
                                                    border = BorderStroke(1.dp, SoftGreyBorder),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Try Another Vibe 🔄", fontSize = 11.sp, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }
                                is AiGenerationUiState.Error -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("AI Generation Error", color = Color.Red, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(state.errorMessage, color = MutedText, fontSize = 10.sp, textAlign = TextAlign.Center)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = { viewModel.generateOpeners() },
                                            colors = ButtonDefaults.buttonColors(containerColor = CupidRose)
                                        ) {
                                            Text("Retry Draft")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Beautiful on-screen positive visual confirmation Toast/Alert
        AnimatedVisibility(
            visible = shownToastMessage != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp) // Lift slightly to clear bottom navigation bars
        ) {
            Surface(
                color = CupidRose,
                tonalElevation = 8.dp,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 8.dp,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success tick",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = shownToastMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

// ==================== SCREEN 1: CURATED LIBRARY ====================
@Composable
fun CuratedLibraryScreen(
    filteredList: List<CuratedOpener>,
    categories: List<String>,
    activeCategory: String,
    onCategorySelect: (String) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onFavoriteToggle: (String, String) -> Unit,
    isFavoritedCheck: (String) -> Boolean
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Quick Categories Row
        ScrollableTabRow(
            selectedTabIndex = categories.indexOf(activeCategory),
            containerColor = Color.Transparent,
            edgePadding = 16.dp,
            indicator = {},
            divider = {},
            modifier = Modifier.fillMaxWidth()
        ) {
            categories.forEach { category ->
                val isSelected = category == activeCategory
                Tab(
                    selected = isSelected,
                    onClick = { onCategorySelect(category) },
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .testTag("category_tab_${category.split(" ")[0].lowercase()}"),
                    text = {
                        Text(
                            text = category,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Curated List of cards
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("curated_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredList) { item ->
                CuratedLineCard(
                    opener = item,
                    onCopy = onCopy,
                    onShare = onShare,
                    isFavorited = isFavoritedCheck(item.text),
                    onFavoriteToggle = { onFavoriteToggle(item.text, item.category) }
                )
            }
        }
    }
}

@Composable
fun CuratedLineCard(
    opener: CuratedOpener,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    isFavorited: Boolean,
    onFavoriteToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("curated_card_${opener.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Pill with Context
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = opener.descriptionTamil,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = CupidRose,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Small heart toggle
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite Toggle",
                        tint = if (isFavorited) CupidRose else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // The main lovely Tamil quote
            Text(
                text = "\"${opener.text}\"",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Translation divider
            Divider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                thickness = 0.5.dp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // English Meaning
            Column {
                Text(
                    text = "ENGLISH TRANSLATION:",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = opener.englishMeaning,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Share action
                OutlinedButton(
                    onClick = { onShare(opener.text) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .padding(end = 8.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share line", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", fontSize = 12.sp)
                }

                // Copy action (primary trigger)
                Button(
                    onClick = { onCopy(opener.text) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CupidRose,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp).testTag("copy_curated_${opener.id}")
                ) {
                    Icon(painter = painterResource(id = R.drawable.ic_copy), contentDescription = "Copy line", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Code", fontSize = 12.sp)
                }
            }
        }
    }
}


// ==================== SCREEN 2: AI GENERATOR ====================
@Composable
fun AiGeneratorScreen(
    name: String,
    onNameChange: (String) -> Unit,
    interests: String,
    onInterestsChange: (String) -> Unit,
    selectedVibe: String,
    onVibeSelect: (String) -> Unit,
    selectedLanguage: String,
    onLanguageSelect: (String) -> Unit,
    aiState: AiGenerationUiState,
    onGenerate: () -> Unit,
    onReset: () -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onAddToFavorites: (String) -> Unit,
    isFavoritedCheck: (String) -> Boolean
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val vibes = listOf(
        "Filmy Romance 🎬",
        "Witty Joke 😜",
        "Traditional 🪔",
        "Mass Local 😎",
        "Techie Coding 💻"
    )

    val languages = listOf(
        "Tanglish 🗣️",
        "Pure Tamil (தமிழ்) 🪶",
        "English with Tamil Jokes 🔠"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_generator_view"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Customize Your Spark ✨",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    // Recipient Name Field
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Recipient Name (Optional)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = onNameChange,
                            placeholder = { Text("e.g., Abitha, Karthik or leave empty", fontSize = 14.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_input_name"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CupidRose,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }

                    // Bio / Interests Field
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Her/His Interests (Highly recommended!)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        OutlinedTextField(
                            value = interests,
                            onValueChange = onInterestsChange,
                            placeholder = {
                                Text(
                                    "e.g., loves AR Rahman melodies, filter coffee lover, beach sunset Walks, software engineer",
                                    fontSize = 13.sp
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_input_interests"),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { keyboardController?.hide() }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CupidRose,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }

                    // Vibe Select Row
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Choose Message Vibe",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        FlowRow(
                            mainAxisSpacing = 8.dp,
                            crossAxisSpacing = 8.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            vibes.forEach { vibe ->
                                val isSelected = selectedVibe == vibe
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onVibeSelect(vibe) },
                                    label = { Text(vibe, fontSize = 12.sp) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CupidRose,
                                        selectedLabelColor = Color.White,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    border = null,
                                    modifier = Modifier.testTag("vibe_chip_${vibe.split(" ")[0].lowercase()}")
                                )
                            }
                        }
                    }

                    // Chat/Language Style Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Output Language Style",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        FlowRow(
                            mainAxisSpacing = 8.dp,
                            crossAxisSpacing = 8.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            languages.forEach { lang ->
                                val isSelected = selectedLanguage == lang
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onLanguageSelect(lang) },
                                    label = { Text(lang, fontSize = 12.sp) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CupidRose,
                                        selectedLabelColor = Color.White,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    border = null,
                                    modifier = Modifier.testTag("lang_chip_${lang.split(" ")[0].lowercase()}")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // The Golden Trigger action!
                    Button(
                        onClick = {
                            keyboardController?.hide()
                            onGenerate()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CupidRose,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        enabled = aiState !is AiGenerationUiState.Generating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ai_generate_button")
                    ) {
                        if (aiState is AiGenerationUiState.Generating) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Generating Icebreaker...", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        } else {
                            Icon(Icons.Default.Star, contentDescription = "Spark icon", modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Formulate with Gemini AI ✨", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        // Output Display Node
        item {
            Crossfade(
                targetState = aiState,
                modifier = Modifier.fillMaxWidth()
            ) { state ->
                when (state) {
                    is AiGenerationUiState.Generating -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, SoftGreyBorder),
                            modifier = Modifier.fillMaxWidth().testTag("ai_output_loading")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                LinearProgressIndicator(
                                    color = CupidRose,
                                    trackColor = SoftGreyBorder,
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Consulting Cupid's local Tamil diary...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MutedText,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    }
                    is AiGenerationUiState.Success -> {
                        val favedStatus = isFavoritedCheck(state.response)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, CupidRose.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().testTag("ai_output_success")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("💘", fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "GEMINI CUPID SUCCESS",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = CupidGold,
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 1.sp
                                            )
                                        )
                                    }

                                    Row {
                                        // Save favorite
                                        IconButton(
                                            onClick = { onAddToFavorites(state.response) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (favedStatus) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Save favorite",
                                                tint = if (favedStatus) CupidRose else MutedText
                                            )
                                        }
                                        // Reset/Close
                                        IconButton(
                                            onClick = onReset,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "Clear",
                                                tint = MutedText
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Generated message text
                                Text(
                                    text = state.response,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 18.sp,
                                        lineHeight = 25.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White
                                    ),
                                    modifier = Modifier.testTag("generated_quote_text")
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    // Share
                                    OutlinedButton(
                                        onClick = { onShare(state.response) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = Color.White
                                        ),
                                        border = BorderStroke(1.dp, SoftGreyBorder),
                                        modifier = Modifier.padding(end = 8.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share", fontSize = 12.sp)
                                    }

                                    // Copy
                                    Button(
                                        onClick = { onCopy(state.response) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CupidRose,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("ai_copy_button")
                                    ) {
                                        Icon(painter = painterResource(id = R.drawable.ic_copy), contentDescription = "Copy text", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy Line", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    is AiGenerationUiState.Error -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth().testTag("ai_output_error")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "Generation Error ⚠️",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = state.errorMessage,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = onReset,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                        )
                                    ) {
                                        Text("Dismiss", fontSize = 12.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                    AiGenerationUiState.Idle -> {
                        // Helpful friendly hint when idle
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(OffRosewoodSurface)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Ready to create custom magic?",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MutedText
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Fill in interest keywords, set your vibe, and ignite Gemini AI!",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MutedText.copy(alpha = 0.61f),
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==================== SCREEN 3: SAVED FAVORITES BOOK ====================
@Composable
fun SavedFavoritesScreen(
    savedList: List<SavedOpener>,
    onDelete: (Int) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit
) {
    if (savedList.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("favorites_empty_state"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🖤",
                    fontSize = 48.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Loved Book is Empty",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Go to 'Curated Library' or 'AI Generator' and double tap the heart on lines you love to save them here!",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MutedText,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("saved_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(savedList, key = { it.id }) { item ->
                SavedOpenerCard(
                    opener = item,
                    onDelete = { onDelete(item.id) },
                    onCopy = onCopy,
                    onShare = onShare
                )
            }
        }
    }
}

@Composable
fun SavedOpenerCard(
    opener: SavedOpener,
    onDelete: () -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_card_${opener.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = opener.category,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = CupidRose,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Delete Button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp).testTag("delete_saved_${opener.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete from Loved Book",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Text
            Text(
                text = opener.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Share
                OutlinedButton(
                    onClick = { onShare(opener.text) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .padding(end = 8.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", fontSize = 12.sp)
                }

                // Copy
                Button(
                    onClick = { onCopy(opener.text) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CupidRose,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp).testTag("copy_saved_${opener.id}")
                ) {
                    Icon(painter = painterResource(id = R.drawable.ic_copy), contentDescription = "Copy", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy", fontSize = 12.sp)
                }
            }
        }
    }
}


// Simple FlowRow equivalent since standard Compose FlowRow is experimental or in late foundation packages
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    mainAxisSpacing: androidx.compose.ui.unit.Dp = 0.dp,
    crossAxisSpacing: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }

        val mainSpacingPx = mainAxisSpacing.roundToPx()
        val crossSpacingPx = crossAxisSpacing.roundToPx()

        val rows = mutableListOf<List<androidx.compose.ui.layout.Placeable>>()
        var currentRow = mutableListOf<androidx.compose.ui.layout.Placeable>()
        var currentRowWidth = 0

        placeables.forEach { placeable ->
            if (currentRowWidth + placeable.width + mainSpacingPx > constraints.maxWidth && currentRow.isNotEmpty()) {
                rows.add(currentRow)
                currentRow = mutableListOf()
                currentRowWidth = 0
            }
            currentRow.add(placeable)
            currentRowWidth += placeable.width + mainSpacingPx
        }
        if (currentRow.isNotEmpty()) {
            rows.add(currentRow)
        }

        val totalHeight = rows.sumOf { row -> row.maxOf { it.height } } + (rows.size - 1).coerceAtLeast(0) * crossSpacingPx
        val totalWidth = constraints.maxWidth

        layout(totalWidth, totalHeight) {
            var y = 0
            rows.forEach { row ->
                val rowHeight = row.maxOf { it.height }
                var x = 0
                row.forEach { placeable ->
                    placeable.placeRelative(x, y + (rowHeight - placeable.height) / 2)
                    x += placeable.width + mainSpacingPx
                }
                y += rowHeight + crossSpacingPx
            }
        }
    }
}
