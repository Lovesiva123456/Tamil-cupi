package com.example.data

data class CuratedOpener(
    val id: String,
    val text: String,
    val category: String, // "Cinema", "Food", "Traditional", "IT & Tech", "Local Slang"
    val descriptionTamil: String,
    val englishMeaning: String
)

object CuratedOpeners {
    val list = listOf(
        // Icebreakers
        CuratedOpener(
            id = "ib1",
            text = "Ilaiyaraaja sir-oda midnight melodies-ah, illa AR Rahman-oda rain flight vibes-ah? Neenga entha zone combo?",
            category = "Icebreakers 💬",
            descriptionTamil = "Ultimate music taste debate",
            englishMeaning = "Ilaiyaraaja sir's midnight melodies, or AR Rahman's rainy flight vibes? What zone do you belong to?"
        ),
        CuratedOpener(
            id = "ib2",
            text = "Namma life oru Chennai local auto ride mathiri adventurous-ah poga poradha, illa Gautham Menon movie mathiri standard slow-motion bgm-oda poga poradha? Neenga enna nenaikuringa?",
            category = "Icebreakers 💬",
            descriptionTamil = "Cinematic life-vibe check",
            englishMeaning = "Is our life going to proceed adventurous like a Chennai local auto ride, or with slow-motion background music like a Gautham Menon movie? What do you say?"
        ),
        CuratedOpener(
            id = "ib3",
            text = "Sollunga! Nalla heavy rain-la hot filter coffee or Ooty tea? Namma first meet-ku idhulla edhu select pannalaam?",
            category = "Icebreakers 💬",
            descriptionTamil = "First meet rainy option",
            englishMeaning = "Tell me! Hot filter coffee or Ooty tea during a heavy downpour? Which one should we pick for our first conversation?"
        ),
        CuratedOpener(
            id = "ib4",
            text = "Neenga Margazhi kolam-la sweet-ah colour podra conservative partner-ah, illa Diwali-ku rowdy-ah saravedi podra energetic partner-ah?",
            category = "Icebreakers 💬",
            descriptionTamil = "Festival personality checker",
            englishMeaning = "Are you a conservative partner who sweet-fully designs Margazhi kolams, or an energetic one who loudly lights firecrackers on Diwali?"
        ),
        CuratedOpener(
            id = "ib5",
            text = "Marina beach-la sunset paathu pesitte hot beach-sundal sapduvoma, illa Besant Nagar-la cool mechanical sea breeze-oda chat pannuvoma? Which is your perfect spot?",
            category = "Icebreakers 💬",
            descriptionTamil = "Double beach spot challenge",
            englishMeaning = "Eating hot beach-sundal under the Marina sunset while talking, or chatting along Besant Nagar with the cool sea breeze? Which is your perfect spot?"
        ),
        CuratedOpener(
            id = "ib6",
            text = "T. Nagar Ranganathan Street festival crowd-la kooda unga kaiya safe-ah pidichu nadakum alavuku high level multi-tasker-ah neenga? Deal ok-va?",
            category = "Icebreakers 💬",
            descriptionTamil = "Street shopping trust test",
            englishMeaning = "Are you a high level multi-tasker who can hold my hand safely even while navigating T. Nagar's Ranganathan Street festive crowd? Deal?"
        ),
        CuratedOpener(
            id = "ib7",
            text = "Anirudh-oda energetic heavy beats-ah keta dhaan vibe aaguma, illa Hariharan sir-oda deep classical voice keta urugi povidhumah? Namma long drive playlist check!",
            category = "Icebreakers 💬",
            descriptionTamil = "Long-drive playlist sync",
            englishMeaning = "Do you vibe to Anirudh's energetic heavy beats, or melt away listening to Hariharan sir's deep classical voice? Long drive playlist validation!"
        ),
        CuratedOpener(
            id = "ib8",
            text = "Sollunga, 'Vinnai Thaandi Varuvaaya' Jessie mathiri romba confuse pannuvingala, illa simple-ah 'OK Kanmani' Tara mathiri open-ah and cute-ah 'urvasi' dance poduvingala?",
            category = "Icebreakers 💬",
            descriptionTamil = "Heroine character comparison",
            englishMeaning = "Tell me, will you confuse me like Jessie from Vinnai Thaandi Varuvaaya, or are you open and cute like Tara from OK Kanmani dancing to Urvasi?"
        ),
        CuratedOpener(
            id = "ib9",
            text = "Aesthetic high-budget European cafe-la standard pasta-ah sacrifise panni, raw local street-side atho or kaalan-kaari meet deep debate panna ready-ah?",
            category = "Icebreakers 💬",
            descriptionTamil = "Street side food date trial",
            englishMeaning = "Are you ready to skip an aesthetic high-budget European pasta cafe to have a deep debate over raw local street-side Atho or Kaalan?"
        ),
        CuratedOpener(
            id = "ib10",
            text = "Weekend chill drive-ku Mahabalipuram road (ECR) beach breeze road view-ah, illa peaceful temple architecture konda Thanjavur / Madurai trip-ah?",
            category = "Icebreakers 💬",
            descriptionTamil = "Weekend destination travel match",
            englishMeaning = "For a weekend drive, is it the beach breeze along the East Coast Road (ECR) to Mahabalipuram, or a trip to witness peaceful temple architecture in Thanjavur / Madurai?"
        ),
        // Cinema
        CuratedOpener(
            id = "c1",
            text = "Gautham Vasudev Menon style-la sollanum-na: Inga oru guitar irundha nalla irukum. Neenga enna kooda coffee ku invite panna adhu vida nalla irukum. Ready-ah?",
            category = "Cinema 🎬",
            descriptionTamil = "GVM style high-class romantic pitch",
            englishMeaning = "If I should say it GVM style: A guitar right here would be nice. But you inviting me for a coffee would be even better. Ready?"
        ),
        CuratedOpener(
            id = "c2",
            text = "Neenga entha type Gautham Menon protagonist: Hearty-ah romantic monologue pesra type-ah, illa light-ah guitar vaasite travel panra type-ah?",
            category = "Cinema 🎬",
            descriptionTamil = "Playful cinema check",
            englishMeaning = "What kind of Gautham Menon protagonist are you: The type who gives emotional romantic monologues, or the type who travels playing a guitar?"
        ),
        CuratedOpener(
            id = "c3",
            text = "Enakku 'Kadhale Kadhale' (96) song ketta unga profile thaan niyabagathuku varudhu. 96 sothappal illa, idhu real-life beautiful alignment-ah irukum-nu thonudhu!",
            category = "Cinema 🎬",
            descriptionTamil = "Sweet '96' movie reference",
            englishMeaning = "Whenever I hear 'Kadhale Kadhale' song from 96, your profile is what pops up. Let's make this a beautiful real life alignment instead of a tragedy!"
        ),
        CuratedOpener(
            id = "c4",
            text = "Neenga Rajini fan-ah illa Kamal fan-ah? Choose carefully, nammo life-long sweet debates inge thaan start aagudhu! 😉",
            category = "Cinema 🎬",
            descriptionTamil = "Unifying debate starter",
            englishMeaning = "Are you a Rajini fan or Kamal fan? Choose carefully, this is where our lifetime of cute arguments begins!"
        ),
        CuratedOpener(
            id = "c5",
            text = "Vijay vs Ajith match mathiri namma side debate pannalama? Illa simple-ah first-class-ah combo ride poga poroma? Vanakkam!",
            category = "Cinema 🎬",
            descriptionTamil = "Classic fan war icebreaker",
            englishMeaning = "Should we stage a Vijay-Ajith fan fight, or smoothly go for a first-class adventure together?"
        ),

        // Food
        CuratedOpener(
            id = "f1",
            text = "Filter coffee vs Instant coffee debate-la neenga entha side? Inga oru real filter coffee meet laye decide panirlama? ☕",
            category = "Foodie ☕",
            descriptionTamil = "Classic filter coffee query",
            englishMeaning = "Which side of the filter coffee vs instant coffee debate are you on? Shall we solve this in person over a fresh cup?"
        ),
        CuratedOpener(
            id = "f2",
            text = "Basmati Biryani-ah illa traditional Seeraga Samba Biryani-ah? Perfect partner match checking-ku idhu dhaan en standard criteria!",
            category = "Foodie ☕",
            descriptionTamil = "Deep Biryani compatibility test",
            englishMeaning = "Basmati Biryani or traditional Seeraga Samba Biryani? This is my primary compatibility test for finding the perfect partner!"
        ),
        CuratedOpener(
            id = "f3",
            text = "Ambur biriyani vs Thalappakatti debate. Sanda pottutu kadhaila onnu sera ready-ah?",
            category = "Foodie ☕",
            descriptionTamil = "Biryani rivalry match",
            englishMeaning = "The ultimate Ambur vs Thalappakatti Biryani rivalry. Are you ready to bicker and then bond over the feast?"
        ),
        CuratedOpener(
            id = "f4",
            text = "Filter coffee share panna ready-ah? Coffee ungaladhu, sweet-ana conversation ennadhu. Deal ok-va?",
            category = "Foodie ☕",
            descriptionTamil = "Sweet coffee deal",
            englishMeaning = "Ready to share a filter coffee? The coffee can be yours, the sweet conversation will be mine. Deal?"
        ),
        CuratedOpener(
            id = "f5",
            text = "Tea kadai bun-butter-jam vida nalla combined couple-ah namma thonrom. Sweet-ah oru chat thodangalaama?",
            category = "Foodie ☕",
            descriptionTamil = "Cute and simple local food pun",
            englishMeaning = "We seem to match even better than tea shop bun-butter-jam. Shall we start a sweet conversation?"
        ),

        // Traditional
        CuratedOpener(
            id = "t1",
            text = "Margazhi kolam mathiri unga smile romba beautiful and structured-ah iruku. Oru cup hot filter coffee share panni pesalaama?",
            category = "Traditional 🪔",
            descriptionTamil = "Artistic traditional greeting",
            englishMeaning = "Your smile is as beautiful and structured as a fresh Margazhi street kolam (artistic drawing). Shall we share coffee and chat?"
        ),
        CuratedOpener(
            id = "t2",
            text = "Margazhi pani-kulla nadakura feel unga profile paakum pothu varudhu. Avlo elegant! Hello, ungaloda day epdi irundhuchu?",
            category = "Traditional 🪔",
            descriptionTamil = "Scenic winter morning compliment",
            englishMeaning = "Looking at your profile feels like a fresh stroll through the Margazhi morning mist. So elegant! Hello, how was your day?"
        ),
        CuratedOpener(
            id = "t3",
            text = "Temple prasadham vaangumbothu oru pure peace kedaikume, unga profile and smile paathapo appadi oru feel. Sweet conversation ooti thodangalaama?",
            category = "Traditional 🪔",
            descriptionTamil = "Peaceful cultural touch",
            englishMeaning = "The pure peace you feel when taking temple prasadham—that's how your face and profile feel. Shall we start a sweet chat?"
        ),
        CuratedOpener(
            id = "t4",
            text = "Nalla neram paathu thaan unga profile-ku swipe pannene! Calendar-la 'Amirtha Yogam' dhaan paatha mathiri super-ah match aayiduchu.",
            category = "Traditional 🪔",
            descriptionTamil = "Witty horoscope matches",
            englishMeaning = "I swiped on your profile specifically looking at a good hour! It matched so beautifully as if it was written in the stars."
        ),

        // IT / Tech
        CuratedOpener(
            id = "i1",
            text = "Naan software engineer! En standard code debug aayidum, aana unga profile pathathula en heart loop-la infinite runtime error log aayiduchu! Fix panna system analyst-ah varelaama?",
            category = "IT & Tech 💻",
            descriptionTamil = "Software engineering error pitch",
            englishMeaning = "I am a software engineer! My programs get resolved, but seeing your profile has thrown my heart into an infinite loop/runtime exception! Will you guide me as my analyst?"
        ),
        CuratedOpener(
            id = "i2",
            text = "OMR IT Corridor traffic vida romba heavy-ah iruku en thought box. Filter coffee break-la short chat panna ping pannalaama?",
            category = "IT & Tech 💻",
            descriptionTamil = "OMR work life connection",
            englishMeaning = "My thoughts are more jammed with you than the OMR IT Corridor traffic. Mind a coffee break and a quick chat?"
        ),
        CuratedOpener(
            id = "i3",
            text = "Work From Home romba dull-ah podhu. Unge ping filter coffee vida powerful boost-ah irukum nu nenaikuren. Project approval code kedaikuma?",
            category = "IT & Tech 💻",
            descriptionTamil = "WFH connection request",
            englishMeaning = "Working from home is going pretty dull. I believe your chat notification would be more energizing than filter coffee. Can I get project approval?"
        ),
        CuratedOpener(
            id = "i4",
            text = "Java code mathiri safe-ah and structured-ah start pannalama, illa JavaScript mathiri fast-ah dynamic-ah vibing-ah poga poroma? Neenga thaan compiler!",
            category = "IT & Tech 💻",
            descriptionTamil = "Safe vs dynamic coding query",
            englishMeaning = "Should we start structured and secure like Java, or should we go fast and dynamic like JavaScript? You are the runtime compiler!"
        ),

        // Local Slang
        CuratedOpener(
            id = "l1",
            text = "Inna paa! Marina beach side-la sundal saptutu sun-set paaka unga auto-va thirupalaama? Extra ride illa, straight route thaan!",
            category = "Local Slang 😎",
            descriptionTamil = "Marina beach sundal auto ride",
            englishMeaning = "What boss! Shall we steer the auto towards Marina Beach to eat sundal and watch the sunset? No detours, straight ride!"
        ),
        CuratedOpener(
            id = "l2",
            text = "Chennai metro traffic-la maatikiratha vida, unga chat box-la swipe panni seat pudikiranathu instant peaceful transition!",
            category = "Local Slang 😎",
            descriptionTamil = "Metro ride versus chat seat",
            englishMeaning = "Swiping right into your chat box and securing a seat is a far more peaceful transition than navigating Chennai Metro peak hour crowd!"
        ),
        CuratedOpener(
            id = "l3",
            text = "No scene, no build-up. Enakku ungala pidichiruku. Bun-butter-jam saptutte local tea shop-la simple conversation thodangalaama?",
            category = "Local Slang 😎",
            descriptionTamil = "Straightforward local talk",
            englishMeaning = "No show, no false build-ups. I simply like your vibe. Shall we spark a raw conversation over bun-butter-jam at a tea shop?"
        ),
        CuratedOpener(
            id = "l4",
            text = "Unga profile single status-ah update panna en auto-la meter podama ride vara ready-ah? Extra cost kidayathu, cute conversation dhaan rental!",
            category = "Local Slang 😎",
            descriptionTamil = "Local ride pun as picker",
            englishMeaning = "Ready to hitch an off-meter ride in my metaphorical auto to update your single status? Rent is just a charming conversation!"
        )
    )
}
