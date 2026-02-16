package com.example.myapplication

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onHeroClick: (String) -> Unit, onLogout: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Full list of heroes based on your drawables
    val allHeroes = listOf(
        Triple("Mahatma Gandhi", "Father of the Nation", R.drawable.gandhi),
        Triple("Bhagat Singh", "Shaheed-e-Azam", R.drawable.bhagat),
        Triple("Netaji Bose", "Commander of INA", R.drawable.bose),
        Triple("Rani Lakshmibai", "Warrior Queen", R.drawable.rani)
    )

    val filteredHeroes = allHeroes.filter {
        it.first.contains(searchQuery, ignoreCase = true)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Column(modifier = Modifier.padding(24.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = null,
                        modifier = Modifier.size(80.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Admin User", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("admin@heritage.com", color = Color.Gray, fontSize = 14.sp)
                }
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("My Profile") },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() } },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Sign Out") },
                    selected = false,
                    onClick = { onLogout() },
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = null,
                                modifier = Modifier.size(35.dp).clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Freedom Legends")
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                // Search Bar implementation
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    placeholder = { Text("Search Hero...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    filteredHeroes.forEach { (name, title, img) ->
                        HeroListItem(name, title, img, onHeroClick)
                    }
                }
            }
        }
    }
}

@Composable
fun HeroListItem(name: String, title: String, img: Int, onClick: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable { onClick(name) },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = img), contentDescription = null,
                modifier = Modifier.size(60.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(title, color = Color.Gray, fontSize = 14.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroDetailScreen(heroName: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val detailData = when(heroName) {
        "Mahatma Gandhi" -> Pair(R.drawable.gandhi, "Mahatma Gandhi is known as the \"Father of the Nation\" for his pivotal role in India's independence. He pioneered the path of Ahimsa (non-violence) and Satyagraha (truth-force) to fight against British rule. Leading movements like the Dandi March and Quit India, he inspired millions to join the struggle peacefully.")
        "Bhagat Singh" -> Pair(R.drawable.bhagat, "Bhagat Singh was one of the most influential and courageous young revolutionaries of India. He is remembered for his fearless slogan, \"Inquilab Zindabad,\" which ignited a fire of patriotism across the country. At a very young age, he sacrificed his life for the motherland.")
        "Netaji Bose" -> Pair(R.drawable.bose, "Popularly known as \"Netaji,\" Subhash Chandra Bose was a leader of extraordinary courage and vision. He formed the Azad Hind Fauj (Indian National Army) to fight the British from outside India’s borders. His famous call, \"Give me blood, and I shall give you freedom,\" motivated thousands.")
        "Rani Lakshmibai" -> Pair(R.drawable.rani, "Rani Lakshmibai, the Queen of Jhansi, was a leading figure in the First War of Indian Independence in 1857. She is celebrated for her incredible bravery, fighting the British forces while carrying her young son on her back.")
        else -> Pair(R.drawable.gandhi, "")
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Biography") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        // Fixes deprecation warning
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painter = painterResource(id = detailData.first), contentDescription = null,
                modifier = Modifier.size(150.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
            Spacer(modifier = Modifier.height(24.dp))
            Text(heroName, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text(detailData.second, modifier = Modifier.padding(top = 16.dp), fontSize = 16.sp, lineHeight = 24.sp)
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://en.wikipedia.org/wiki/${heroName.replace(" ", "_")}"))
                context.startActivity(intent)
            }) { Text("View Full History") }
        }
    }
}