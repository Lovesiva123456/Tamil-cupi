package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.R
import com.example.data.ChatMessage
import com.example.data.DatingProfile
import com.example.data.ProfilesData
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Screen Enums
enum class AppScreen {
    Splash,
    Welcome,
    Login,
    ProfileSetup,
    Main
}

enum class MainTab {
    Swipe,
    ChatList,
    Icebreakers,
    MyProfile
}

// ==================== SCREEN 1: SPLASH SCREEN ====================
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val scale = remember { Animatable(0.5f) }
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1.2f,
                animationSpec = tween(
                    durationMillis = 1000,
                    easing = FastOutSlowInEasing
                )
            )
            scale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            rotation.animateTo(
                targetValue = 360f,
                animationSpec = tween(
                    durationMillis = 1200,
                    easing = FastOutSlowInEasing
                )
            )
        }
        delay(1800)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        RosewoodDarkBg,
                        DeepLoveBurgundy,
                        RosewoodDarkBg
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(scale.value)
                    .rotate(rotation.value)
                    .size(130.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CupidRose, HotCoral, CupidGold)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("💘", fontSize = 64.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Tamil Cupid",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 36.sp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.White, CupidRose, CupidGold)
                    )
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Namma Style Romance",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = CupidGold,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = CupidRose,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp).testTag("splash_loader")
            )
        }
    }
}

// ==================== SCREEN 2: WELCOME SCREEN ====================
@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToSetup: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RosewoodDarkBg)
    ) {
        // Upper atmospheric gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(DeepLoveBurgundy.copy(alpha = 0.8f), Color.Transparent),
                        radius = 1200f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Elegant Top Header with Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Text("Tamil Cupid", style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    brush = Brush.horizontalGradient(listOf(CupidRose, CupidGold))
                ))
                Spacer(modifier = Modifier.width(4.dp))
                Text("💘", fontSize = 24.sp)
            }

            // Visual Center piece
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).wrapContentHeight()
            ) {
                // Heartburst mockup card
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(OffRosewoodSurface, DeepLoveBurgundy.copy(alpha = 0.5f))
                            ),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .border(1.dp, SoftGreyBorder, RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Text("🧑🏽", fontSize = 48.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("✨", fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("👩🏽", fontSize = 48.sp)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Find Your Movie-Style Match",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = CupidGold,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Find Your Perfect Match",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Discover genuine connections with Tamil people who share your taste in food, movies, culture and slangs.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MutedText,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Lower Action segment
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Button(
                    onClick = onNavigateToSetup,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CupidRose,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("welcome_signup_button")
                ) {
                    Text("Join the Love Club", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onNavigateToLogin,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, SoftGreyBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("welcome_login_button")
                ) {
                    Text("Sign In with Existing Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

// ==================== SCREEN 3: SIGNUP/LOGIN ====================
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RosewoodDarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header segment
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp)
            ) {
                IconButton(
                    onClick = onLoginSuccess, // Escape fallback
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Welcome Back",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Step back into the garden of Tamil romance 🌹",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                )
            }

            // Input Fields Form
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .wrapContentHeight(Alignment.CenterVertically)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address", color = MutedText) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = OffRosewoodSurface,
                        unfocusedContainerColor = OffRosewoodSurface,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = CupidRose,
                        focusedIndicatorColor = CupidRose,
                        unfocusedIndicatorColor = SoftGreyBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("login_email")
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password", color = MutedText) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = OffRosewoodSurface,
                        unfocusedContainerColor = OffRosewoodSurface,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = CupidRose,
                        focusedIndicatorColor = CupidRose,
                        unfocusedIndicatorColor = SoftGreyBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { keyboardController?.hide() }
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("login_password")
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onLoginSuccess,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CupidRose,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("login_submit")
                ) {
                    Text("Secure Login", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            // Social Logins (Apple / Google / Phone)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "— OR QUICK SIGN IN WITH —",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MutedText,
                        letterSpacing = 1.sp
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Google Style
                    OutlinedButton(
                        onClick = onLoginSuccess,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("social_google"),
                        border = BorderStroke(1.dp, SoftGreyBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text("Google", fontWeight = FontWeight.Bold)
                    }

                    // Apple Style
                    Button(
                        onClick = onLoginSuccess,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("social_apple"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                    ) {
                        Text("Apple", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Trouble signing in? Reset credentials instantly.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText),
                    modifier = Modifier.clickable { onLoginSuccess() }
                )
            }
        }
    }
}

// ==================== SCREEN 4: PROFILE SETUP ====================
@Composable
fun ProfileSetupScreen(
    onSetupComplete: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("Rajesh") }
    var age by remember { mutableStateOf("25") }
    var location by remember { mutableStateOf("Chennai") }
    var userBio by remember { mutableStateOf("Anirudh energetic heavy beats fan! Love eating biryani in ECR road roadtrips. 🚗") }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Set of preloaded Tamil interest tags for customization
    val availableInterestTags = listOf(
        "Filter Coffee ☕", "ECR Long Drive 🚗", "AR Rahman Melodies 🎶",
        "Anirudh heavy beats ⚡", "Spicy Kaalan 🍛", "Jigarthanda 🍧", "GVM Movies 🎬", "Margazhi Art 🪔"
    )
    val selectedInterests = remember { mutableStateListOf("Filter Coffee ☕", "ECR Long Drive 🚗") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RosewoodDarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text("Setup Profile", style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            ))

            Text("Craft your customizable romantic persona", style = MaterialTheme.typography.bodyMedium.copy(
                color = MutedText
            ))

            Spacer(modifier = Modifier.height(24.dp))

            // Avatar circle generator
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(
                        Brush.linearGradient(listOf(CupidRose, HotCoral)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🧔🏽", fontSize = 54.sp)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color.White, CircleShape)
                        .align(Alignment.BottomEnd)
                        .border(1.dp, Color.Black, CircleShape)
                        .clickable { /* Photo Selector simulated */ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Photo", tint = Color.Black, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Text Inputs
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Display Name", color = MutedText) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = OffRosewoodSurface,
                    unfocusedContainerColor = OffRosewoodSurface,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = CupidRose,
                    focusedIndicatorColor = CupidRose,
                    unfocusedIndicatorColor = SoftGreyBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("setup_name")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age", color = MutedText) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = OffRosewoodSurface,
                    unfocusedContainerColor = OffRosewoodSurface,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = CupidRose,
                    focusedIndicatorColor = CupidRose,
                    unfocusedIndicatorColor = SoftGreyBorder
                ),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("setup_age")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location", color = MutedText) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = OffRosewoodSurface,
                    unfocusedContainerColor = OffRosewoodSurface,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = CupidRose,
                    focusedIndicatorColor = CupidRose,
                    unfocusedIndicatorColor = SoftGreyBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("setup_location")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = userBio,
                onValueChange = { userBio = it },
                label = { Text("Short Bio", color = MutedText) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = OffRosewoodSurface,
                    unfocusedContainerColor = OffRosewoodSurface,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = CupidRose,
                    focusedIndicatorColor = CupidRose,
                    unfocusedIndicatorColor = SoftGreyBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(90.dp).testTag("setup_bio")
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Interests Segment using the custom FlowRow
            Text(
                text = "Pick Your Tamil Vibe Tags",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            TamilCupidFlowRow(
                mainAxisSpacing = 8.dp,
                crossAxisSpacing = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                availableInterestTags.forEach { interest ->
                    val isChecked = selectedInterests.contains(interest)
                    Surface(
                        onClick = {
                            if (isChecked) selectedInterests.remove(interest)
                            else selectedInterests.add(interest)
                        },
                        color = if (isChecked) CupidRose else OffRosewoodSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (isChecked) CupidRose else SoftGreyBorder),
                        modifier = Modifier.testTag("tag_$interest")
                    ) {
                        Text(
                            text = interest,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    keyboardController?.hide()
                    onSetupComplete(name, location)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CupidRose,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("setup_finish")
            ) {
                Text("Proceed to Swiping 🚀", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==================== SCREEN 5: SWIPE HOME SCREEN ====================
@Composable
fun SwipeScreen(
    onTriggerMatch: (DatingProfile) -> Unit,
    activeProfileIndex: Int,
    onNextProfile: () -> Unit
) {
    val profiles = ProfilesData.list
    val currentProfile = if (activeProfileIndex < profiles.size) profiles[activeProfileIndex] else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (currentProfile != null) {
            // Elegant top information line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nearby Tamil Soulmates",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )

                Surface(
                    color = DeepLoveBurgundy.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "2.4 km away",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CupidGold,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main swipeable layout card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                currentProfile.imageUrlPlaceholderColor,
                                OffRosewoodSurface
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .border(1.dp, SoftGreyBorder, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .testTag("swipe_card_${currentProfile.id}")
            ) {
                // Heart graphic ambient background
                Text(
                    text = "💘",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .scale(2.5f)
                        .graphicsLayer { alpha = 0.15f },
                    fontSize = 80.sp
                )

                // Large character avatar display
                Text(
                    text = currentProfile.emoji,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .scale(2.0f),
                    fontSize = 72.sp
                )

                // Bottom Content overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f)),
                                startY = 0f
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${currentProfile.name}, ${currentProfile.age}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("✨", fontSize = 22.sp)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = "city", tint = CupidRose, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${currentProfile.city} • Verified Profile",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = CupidRose,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Text(
                        text = currentProfile.bio,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White,
                            lineHeight = 20.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    // Tags display
                    TamilCupidFlowRow(
                        mainAxisSpacing = 6.dp,
                        crossAxisSpacing = 6.dp,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        currentProfile.interests.forEach { tag ->
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = tag,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons (Dismiss, Super Like, Match)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Return / Rewind
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(OffRosewoodSurface, CircleShape)
                        .border(1.dp, SoftGreyBorder, CircleShape)
                        .clickable { onNextProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Rewind", tint = CupidGold, modifier = Modifier.size(20.dp))
                }

                // Like (Green/Red HotCoral/CupidRose combo)
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Brush.radialGradient(listOf(CupidRose, HotCoral)), CircleShape)
                        .clickable { onTriggerMatch(currentProfile) }
                        .testTag("button_like"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Favorite, contentDescription = "Like", tint = Color.White, modifier = Modifier.size(32.dp))
                }

                // Dislike
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(OffRosewoodSurface, CircleShape)
                        .border(1.dp, SoftGreyBorder, CircleShape)
                        .clickable { onNextProfile() }
                        .testTag("button_dislike"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Dislike", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(28.dp))
                }

                // Super Like (Yellow / Gold)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(OffRosewoodSurface, CircleShape)
                        .border(1.dp, SoftGreyBorder, CircleShape)
                        .clickable { onTriggerMatch(currentProfile) }
                        .testTag("button_super_like"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = "Super Like", tint = CupidGold, modifier = Modifier.size(20.dp))
                }
            }
        } else {
            // End of stack
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📍", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "You've Swiped Everyone Nearby!",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "We're expanding search radius in Tamil Nadu to find more soulmates.",
                        color = MutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onNextProfile, // Reset index to 0
                        colors = ButtonDefaults.buttonColors(containerColor = CupidRose)
                    ) {
                        Text("Refresh Deck 🔄")
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 6: MATCH POPUP ====================
@Composable
fun MatchPopup(
    profile: DatingProfile,
    onClose: () -> Unit,
    onStartChat: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text("💘", fontSize = 72.sp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "It's a Match!",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    brush = Brush.horizontalGradient(listOf(CupidRose, CupidGold))
                )
            )

            Text(
                text = "You and ${profile.name} liked each other!",
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Two circular avatars next to each other
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // User Avatar
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(CupidRose, CircleShape)
                        .border(3.dp, CupidGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🧔🏽", fontSize = 48.sp)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text("⚡", fontSize = 32.sp, color = CupidGold)

                Spacer(modifier = Modifier.width(16.dp))

                // Matched Avatar
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(profile.imageUrlPlaceholderColor, CircleShape)
                        .border(3.dp, CupidGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(profile.emoji, fontSize = 48.sp)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = onStartChat,
                colors = ButtonDefaults.buttonColors(containerColor = CupidRose, contentColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("match_popup_chat_btn")
            ) {
                Text("Send an AI Opener 💬", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onClose,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, SoftGreyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Keep Swiping", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

// ==================== SCREEN 7: CHAT LIST ====================
@Composable
fun ChatListScreen(
    onSelectProfileChat: (DatingProfile) -> Unit,
    chats: List<DatingProfile>
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredChats = remember(searchQuery) {
        if (searchQuery.isNotEmpty()) {
            chats.filter { it.name.contains(searchQuery, ignoreCase = true) }
        } else {
            chats
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Conversations",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(DeepLoveBurgundy.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🔥", fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search matches...", color = MutedText) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon", tint = MutedText) },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = OffRosewoodSurface,
                unfocusedContainerColor = OffRosewoodSurface,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("chat_search")
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Fresh matches horizontals row
        Text(
            text = "New Matches",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = CupidGold
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(chats) { chat ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onSelectProfileChat(chat) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(chat.imageUrlPlaceholderColor, CircleShape)
                            .border(1.5.dp, CupidRose, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(chat.emoji, fontSize = 28.sp)
                        // Online status notification indicator
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(Color(0xFF4CAF50), CircleShape)
                                .border(2.dp, RosewoodDarkBg, CircleShape)
                                .align(Alignment.TopEnd)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(chat.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Messages titles
        Text(
            text = "Active Messages",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredChats.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No active chats matches yet. Find them on home swipe screen!", color = MutedText, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredChats) { chat ->
                    val lastMessage = chat.initialChatHistory.lastOrNull()?.text ?: "Match completed! Start conversing with custom AI features ✨."
                    val lastTime = chat.initialChatHistory.lastOrNull()?.timestamp ?: "Now"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(OffRosewoodSurface, RoundedCornerShape(16.dp))
                            .clickable { onSelectProfileChat(chat) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar block
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(chat.imageUrlPlaceholderColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(chat.emoji, fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Message details
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(chat.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(lastTime, color = MutedText, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = lastMessage,
                                color = MutedText,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 8: CHAT ACTIVE SCREEN ====================
@Composable
fun ChatActiveScreen(
    profile: DatingProfile,
    onBack: () -> Unit,
    onGeminiDrawerOpen: () -> Unit,
    messagesList: List<ChatMessage>,
    onSendMessage: (String) -> Unit
) {
    var chatInput by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RosewoodDarkBg)
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(OffRosewoodSurface)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(profile.imageUrlPlaceholderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(profile.emoji, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(profile.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).background(Color(0xFF4CAF50), CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Active Now", color = Color(0xFF4CAF50), fontSize = 11.sp)
                }
            }

            // Quick helper suggestion Gemini action icon
            IconButton(
                onClick = onGeminiDrawerOpen,
                modifier = Modifier
                    .background(DeepLoveBurgundy, CircleShape)
                    .testTag("chat_ai_drawer_icon")
            ) {
                Icon(imageVector = Icons.Default.Star, contentDescription = "AI custom suggest", tint = CupidGold)
            }
        }

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messagesList) { msg ->
                val alignment = if (msg.isFromMe) Alignment.CenterEnd else Alignment.CenterStart
                val cardBg = if (msg.isFromMe) CupidRose else OffRosewoodSurface
                val cardText = Color.White

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentSize(alignment)
                ) {
                    Column(
                        horizontalAlignment = if (msg.isFromMe) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            color = cardBg,
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (msg.isFromMe) 16.dp else 4.dp,
                                bottomEnd = if (msg.isFromMe) 4.dp else 16.dp
                            ),
                            border = if (!msg.isFromMe) BorderStroke(0.5.dp, SoftGreyBorder) else null
                        ) {
                            Text(
                                text = msg.text,
                                color = cardText,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(msg.timestamp, color = MutedText, fontSize = 9.sp)
                    }
                }
            }
        }

        // Floating Typing state notification simulated
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(CupidRose, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("${profile.name} is reading your chat... 👀", color = MutedText, fontSize = 10.sp)
        }

        // Action Input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(OffRosewoodSurface)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Audio recording simulator button
            IconButton(
                onClick = { onSendMessage("🎤 [Voice Note Sending ... 0:14]") }
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Voice note icon", tint = MutedText)
            }

            // Image attachment simulator button
            IconButton(
                onClick = { onSendMessage("📸 [Successfully Shared Beach Sundal photo!]") }
            ) {
                Icon(imageVector = Icons.Default.AddCircle, contentDescription = "Image attachment icon", tint = MutedText)
            }

            // Text Input field
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                placeholder = { Text("Write chat message ... ", color = MutedText, fontSize = 13.sp) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = RosewoodDarkBg,
                    unfocusedContainerColor = RosewoodDarkBg,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (chatInput.isNotEmpty()) {
                            onSendMessage(chatInput)
                            chatInput = ""
                            keyboardController?.hide()
                        }
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_text")
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Sending command icon
            IconButton(
                onClick = {
                    if (chatInput.isNotEmpty()) {
                        onSendMessage(chatInput)
                        chatInput = ""
                        keyboardController?.hide()
                    }
                },
                modifier = Modifier.background(CupidRose, CircleShape)
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ==================== SCREEN 9: USER PROFILE ====================
@Composable
fun UserProfileScreen(
    name: String,
    location: String,
    onNavigateToPremiumUpgrade: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Profile",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier.background(OffRosewoodSurface, CircleShape)
            ) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings configuration icon", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Avatar
        Box(
            modifier = Modifier
                .size(110.dp)
                .background(Brush.linearGradient(listOf(CupidRose, HotCoral)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🧔🏽", fontSize = 54.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "$name, 25",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.LocationOn, contentDescription = "Location", tint = CupidRose, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = location, color = CupidRose, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Premium Gold Promo Banner (Instagram Style)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToPremiumUpgrade() }
                .testTag("gold_promo_card"),
            colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, CupidGold.copy(alpha = 0.8f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(CupidGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👑", fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Customize with GOLD ✨",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = CupidGold
                        )
                    )
                    Text(
                        text = "Unlock infinite swipes and get personalized Tamil Gemini AI tips.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MutedText
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Onboarding checklist info cards (Instagram gallery mock up)
        Text(
            text = "Personal Album Preferences",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            ),
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Row of photos gallery placeholders
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("🚗 Drive Vibe", "☕ Brewer Vibe", "🍿 Movie Vibe").forEach { vibe ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(120.dp)
                        .background(DeepLoveBurgundy, RoundedCornerShape(12.dp))
                        .border(1.dp, SoftGreyBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📷", fontSize = 26.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(vibe, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Stats card layout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("18", fontWeight = FontWeight.Black, fontSize = 24.sp, color = CupidRose)
                    Text("Total Matches", color = MutedText, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("92%", fontWeight = FontWeight.Black, fontSize = 24.sp, color = CupidGold)
                    Text("Love Score", color = MutedText, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// ==================== SCREEN 10: PREMIUM UPGRADE PAGE ====================
@Composable
fun PremiumUpgradeScreen(
    onClose: () -> Unit,
    onActivateGold: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RosewoodDarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Page", tint = Color.White)
                }

                Text(
                    text = "Tamil Cupid GOLD",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CupidGold
                    )
                )

                Spacer(modifier = Modifier.width(48.dp)) // horizontal alignment spacer
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Glowing brushed GOLD card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFE5A93B), Color(0xFFFFF2D3), Color(0xFFD4AF37))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .border(1.dp, Color(0xFFFFF2D3), RoundedCornerShape(24.dp))
                    .padding(24.dp)
                    .testTag("gold_member_card")
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TAMIL CUPID GOLD",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF382300)
                            )
                        )
                        Text("👑", fontSize = 32.sp)
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Text("SPECIAL MEMBER KEYPASS", color = Color(0xFF5E3900), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "••••  ••••  ••••  8888",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF382300),
                            fontSize = 20.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Feature list Table
            Text(
                text = "Premium Features Checklist",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(
                    "♾️ Infinite Love Matches",
                    "🤖 Premium Unlimited Gemini AI prompts",
                    "📩 Send live Opener Direct, prior to matching",
                    "⚡ Visual 'Liked You' detailed list layout unlocked",
                    "🚀 Speed up responses with custom filters"
                ).forEach { perk ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(OffRosewoodSurface, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "perk item", tint = CupidGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = perk, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Pricing Options
            Text(
                text = "Pricing Options",
                color = CupidGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Monthly Choice
                Card(
                    modifier = Modifier.weight(1f).border(1.dp, CupidGold, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = DeepLoveBurgundy)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Monthly", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "₹299", color = CupidGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Text(text = "Best Value", color = CupidGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Weekly Choice
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Weekly", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "₹99", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Text(text = "Standard Vibe", color = MutedText, fontSize = 9.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onActivateGold,
                colors = ButtonDefaults.buttonColors(containerColor = CupidRose),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("activate_gold_btn")
            ) {
                Text("Activate Gold Membership Now 🚀", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==================== SCREEN 11: SETTINGS SCREEN ====================
@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    onLogout: () -> Unit
) {
    var pushToggled by remember { mutableStateOf(true) }
    var matchAlertToggled by remember { mutableStateOf(true) }
    var privacyToggled by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RosewoodDarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Main menu link", tint = Color.White)
                }

                Text(
                    text = "Control Palace settings",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Account settings categories heading
            Text(
                text = "Account settings",
                color = CupidRose,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Verify Email address", color = Color.White)
                        Text("Verified ✓", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                    }

                    Divider(color = SoftGreyBorder)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Phone Number binding", color = Color.White)
                        Text("+91 98*** **321", color = MutedText)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Notification preferences
            Text(
                text = "Notification Settings",
                color = CupidRose,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Push Notifications", color = Color.White)
                        Switch(
                            checked = pushToggled,
                            onCheckedChange = { pushToggled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CupidRose)
                        )
                    }

                    Divider(color = SoftGreyBorder)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Match Alert emails", color = Color.White)
                        Switch(
                            checked = matchAlertToggled,
                            onCheckedChange = { matchAlertToggled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CupidRose)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Privacy settings and block indicators
            Text(
                text = "Privacy Controls",
                color = CupidRose,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = OffRosewoodSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Incognito Stealth Mode", color = Color.White)
                        Switch(
                            checked = privacyToggled,
                            onCheckedChange = { privacyToggled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CupidRose)
                        )
                    }

                    Divider(color = SoftGreyBorder)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Blocked/Reported users status", color = Color.White)
                        Text("0 Users", color = MutedText)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = OffRosewoodSurface, contentColor = Color.White),
                border = BorderStroke(1.dp, CupidRose),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("logout_btn")
            ) {
                Text("Logout Account", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Simple Custom FlowRow to prevent experimental library name collision
@Composable
fun TamilCupidFlowRow(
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
