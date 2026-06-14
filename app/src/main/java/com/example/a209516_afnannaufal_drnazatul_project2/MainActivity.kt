package com.example.a209516_afnannaufal_drnazatul_project2

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.compose.AppTheme
import kotlinx.coroutines.delay
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.OutlinedTextFieldDefaults

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme(dynamicColor = false) {
                val navController = rememberNavController()
                val vm: UserViewModel = viewModel()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    floatingActionButton = {
                        if (currentRoute == "home") {
                            FloatingActionButton(
                                onClick = {
                                    vm.clearDrafts()
                                    navController.navigate("add_form")
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Course")
                            }
                        }
                    },
                    bottomBar = {
                        if (currentRoute != "login" && currentRoute != null) {
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f)) {
                                NavigationBarItem(
                                    selected = currentRoute == "home",
                                    onClick = { navController.navigate("home") },
                                    icon = { Icon(Icons.Default.Dashboard, null) },
                                    label = { Text("Hub") })
                                NavigationBarItem(
                                    selected = currentRoute == "focus",
                                    onClick = { navController.navigate("focus") },
                                    icon = { Icon(Icons.Default.Timer, null) },
                                    label = { Text("Focus") })
                                NavigationBarItem(
                                    selected = currentRoute == "motivation",
                                    onClick = { navController.navigate("motivation") },
                                    icon = { Icon(Icons.Default.LightbulbCircle, null) },
                                    label = { Text("Motivate") })
                                NavigationBarItem(
                                    selected = currentRoute == "community",
                                    onClick = { navController.navigate("community") },
                                    icon = { Icon(Icons.Default.Group, null) },
                                    label = { Text("Community") })
                                NavigationBarItem(
                                    selected = currentRoute == "profile",
                                    onClick = { navController.navigate("profile") },
                                    icon = { Icon(Icons.Default.Person, null) },
                                    label = { Text("Profile") })
                            }
                        }
                    }
                ) { padding ->
                    NavHost(navController, "login", Modifier.padding(padding)) {
                        composable("login") { LoginScreen(navController, vm) }
                        composable("home") { HomeScreen(navController, vm) }
                        composable("focus") { FocusScreen(vm) }
                        composable("motivation") { MotivationScreen() }
                        composable("community") { CommunityScreen() }
                        composable("profile") { ProfileScreen(navController, vm) }
                        composable("add_form") { FormScreen(navController, vm) }
                    }
                }
            }
        }
    }
}

// ── SCREEN 1: LOGIN ─────────────────────────────────────────────────────────
@Composable
fun LoginScreen(navController: NavController, vm: UserViewModel) {
    LoginContent(
        name = vm.profile.name,
        onNameChange = { vm.updateName(it) },
        onLoginClick = { if (vm.profile.name.isNotBlank()) navController.navigate("home") }
    )
}

@Composable
fun LoginContent(
    name: String,
    onNameChange: (String) -> Unit,
    onLoginClick: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Image(painter = painterResource(R.drawable.bghome), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Color.Black.copy(0.5f)))
        Column(
            Modifier.fillMaxSize().padding(32.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Bottom
        ) {
            Spacer(Modifier.height(60.dp))
            Text("Simplify Your\nAcademic Life.", fontSize = 42.sp, fontWeight = FontWeight.Black, color = Color.White, lineHeight = 46.sp)
            Spacer(Modifier.height(24.dp))
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text("Full Name", color = Color.Black) },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.Black)
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onLoginClick, Modifier.fillMaxWidth().height(52.dp)) {
                        Text("ENTER HUB", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

// ── SCREEN 2: HUB (HOME) ────────────────────────────────────────────────────
@Composable
fun HomeScreen(navController: NavController, vm: UserViewModel) {
    val subjects by vm.subjects.collectAsState()
    val filteredSubjects = if (vm.searchQuery.isEmpty()) subjects
    else subjects.filter { it.name.contains(vm.searchQuery, ignoreCase = true) }

    HomeContent(
        subjects = filteredSubjects,
        searchQuery = vm.searchQuery,
        onSearchQueryChange = { vm.searchQuery = it },
        userName = vm.profile.name,
        onProfileClick = { navController.navigate("profile") },
        onEditSubject = { subject ->
            vm.startEditing(subject)
            navController.navigate("add_form")
        },
        onDeleteSubject = { vm.deleteSubject(it) }
    )
}

@Composable
fun HomeContent(
    subjects: List<SubjectRecord>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    userName: String,
    onProfileClick: () -> Unit,
    onEditSubject: (SubjectRecord) -> Unit,
    onDeleteSubject: (SubjectRecord) -> Unit
) {
    var subjectToDelete by remember { mutableStateOf<SubjectRecord?>(null) }

    if (subjectToDelete != null) {
        AlertDialog(
            onDismissRequest = { subjectToDelete = null },
            title = { Text("Delete Course") },
            text = { Text("Are you sure you want to delete \"${subjectToDelete?.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    subjectToDelete?.let { onDeleteSubject(it) }
                    subjectToDelete = null
                }) {
                    Text("Delete", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { subjectToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Box(Modifier.fillMaxSize()) {
        Image(painter = painterResource(R.drawable.bghome), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(0.4f), Color.Black.copy(0.9f)))))

        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 48.dp, bottom = 20.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("EduFlow.", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                IconButton(onClick = onProfileClick,
                    Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)) {
                    val initial = if (userName.isNotEmpty()) userName.take(1) else "A"
                    Text(initial, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search your courses...", color = Color.White) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.White) },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.White.copy(0.25f), unfocusedContainerColor = Color.White.copy(0.2f)
                )
            )

            Spacer(Modifier.height(24.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                item {
                    Text("My Courses", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                }
                items(subjects) { subject ->
                    var expanded by remember { mutableStateOf(false) }
                    Card(
                        modifier = Modifier.fillMaxWidth().animateContentSize().clickable { expanded = !expanded },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                                        .background(subject.color.copy(alpha = 0.2f)),
                                    Alignment.Center
                                ) {
                                    Icon(Icons.Default.Book, null, tint = subject.color)
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(subject.name, fontWeight = FontWeight.Bold, color = Color.Black)
                                    Text("Credits: ${subject.credits}", fontSize = 12.sp, color = Color.DarkGray)
                                }
                                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Color.Black)
                            }
                            if (expanded) {
                                Spacer(Modifier.height(16.dp))
                                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                                    Column {
                                        Text("Grade: ${subject.grade}", fontWeight = FontWeight.SemiBold, color = Color.Black)
                                        Text("Lecturer: ${subject.lecturer}", fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Row {
                                        IconButton(
                                            onClick = { onEditSubject(subject) },
                                            modifier = Modifier.background(MaterialTheme.colorScheme.primary.copy(0.1f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        IconButton(
                                            onClick = { subjectToDelete = subject },
                                            modifier = Modifier.background(Color.Red.copy(0.1f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

// ── SCREEN 3: FOCUS ─────────────────────────────────────────────────────────
@Composable
fun FocusScreen(vm: UserViewModel) {
    LaunchedEffect(vm.isTimerRunning) {
        while (vm.isTimerRunning && vm.timeLeft > 0) { delay(1000L); vm.timeLeft-- }
    }
    FocusContent(
        isTimerRunning = vm.isTimerRunning,
        timeLeft = vm.timeLeft,
        onToggleTimer = { vm.isTimerRunning = !vm.isTimerRunning },
        onResetTimer = { vm.timeLeft = 1500; vm.isTimerRunning = false }
    )
}

@Composable
fun FocusContent(
    isTimerRunning: Boolean,
    timeLeft: Int,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit
) {
    var studyMode by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Focus Mode", fontSize = 28.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Lofi Mode", fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Switch(checked = studyMode, onCheckedChange = { studyMode = it })
        }
        Spacer(Modifier.height(32.dp))
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(progress = { timeLeft / 1500f }, modifier = Modifier.size(200.dp), strokeWidth = 8.dp)
            Text("%02d:%02d".format(timeLeft / 60, timeLeft % 60), fontSize = 42.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(40.dp))
        Button(onClick = onToggleTimer, modifier = Modifier.fillMaxWidth(0.6f).height(54.dp)) {
            Text(if (isTimerRunning) "PAUSE" else "START FOCUS", fontWeight = FontWeight.ExtraBold)
        }
        TextButton(onClick = onResetTimer) { Text("Reset", fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(20.dp))
    }
}

// ── SCREEN 6: MOTIVATION ─────────────────────────────────────────────────────
@Composable
fun MotivationScreen(motivationVm: MotivationViewModel = viewModel()) {
    DisposableEffect(Unit) {
        motivationVm.registerSensor()
        onDispose { motivationVm.unregisterSensor() }
    }

    MotivationContent(
        quote = motivationVm.quote,
        author = motivationVm.author,
        isLoading = motivationVm.isLoading,
        shakeDetected = motivationVm.shakeDetected,
        onFetchQuote = { motivationVm.fetchQuote() }
    )
}

@Composable
fun MotivationContent(
    quote: String,
    author: String,
    isLoading: Boolean,
    shakeDetected: Boolean,
    onFetchQuote: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bghome),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            listOf(Color(0xFF1A237E).copy(0.85f), Color(0xFF0D47A1).copy(0.95f))
        )))

        Column(
            Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.LightbulbCircle, null, tint = Color(0xFFFFD700), modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text("Daily Motivation", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text("Shake your phone for a new quote! 📱", fontSize = 14.sp, color = Color.White.copy(0.7f))
            Spacer(Modifier.height(40.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.15f))
            ) {
                Column(
                    Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White)
                    } else {
                        Text(
                            "\"$quote\"",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            lineHeight = 28.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "— $author",
                            fontSize = 14.sp,
                            color = Color(0xFFFFD700),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            if (shakeDetected) {
                Text("🔄 Fetching new quote...", color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
            }

            Button(
                onClick = onFetchQuote,
                modifier = Modifier.fillMaxWidth(0.7f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
            ) {
                Icon(Icons.Default.Refresh, null, tint = Color.Black)
                Spacer(Modifier.width(8.dp))
                Text("New Quote", fontWeight = FontWeight.Bold, color = Color.Black)
            }

            Spacer(Modifier.height(16.dp))
            Text("Powered by ZenQuotes API", fontSize = 11.sp, color = Color.White.copy(0.4f))
        }
    }
}

// ── SCREEN 7: COMMUNITY ──────────────────────────────────────────────────────
@Composable
fun CommunityScreen() {
    val communityVm: CommunityViewModel = viewModel()

    if (communityVm.postSuccess) {
        LaunchedEffect(Unit) {
            delay(2000)
            communityVm.clearSuccess()
        }
    }

    CommunityContent(
        tips = communityVm.tips,
        draftAuthor = communityVm.draftAuthor,
        onDraftAuthorChange = { communityVm.draftAuthor = it },
        draftTip = communityVm.draftTip,
        onDraftTipChange = { communityVm.draftTip = it },
        onPostTip = { communityVm.postTip() },
        postSuccess = communityVm.postSuccess,
        isLoading = communityVm.isLoading,
        tipToDelete = communityVm.tipToDelete,
        onConfirmDelete = { communityVm.deleteTip(it) },
        onDismissDelete = { communityVm.tipToDelete = null },
        onDeleteRequest = { communityVm.tipToDelete = it },
        isEditing = communityVm.isEditing,
        editDraftAuthor = communityVm.editDraftAuthor,
        onEditDraftAuthorChange = { communityVm.editDraftAuthor = it },
        editDraftTip = communityVm.editDraftTip,
        onEditDraftTipChange = { communityVm.editDraftTip = it },
        onSaveEdit = { communityVm.saveEdit() },
        onCancelEdit = { communityVm.cancelEdit() },
        onStartEditing = { communityVm.startEditing(it) }
    )
}

@Composable
fun CommunityContent(
    tips: List<StudyTip>,
    draftAuthor: String,
    onDraftAuthorChange: (String) -> Unit,
    draftTip: String,
    onDraftTipChange: (String) -> Unit,
    onPostTip: () -> Unit,
    postSuccess: Boolean,
    isLoading: Boolean,
    tipToDelete: StudyTip?,
    onConfirmDelete: (StudyTip) -> Unit,
    onDismissDelete: () -> Unit,
    onDeleteRequest: (StudyTip) -> Unit,
    isEditing: Boolean,
    editDraftAuthor: String,
    onEditDraftAuthorChange: (String) -> Unit,
    editDraftTip: String,
    onEditDraftTipChange: (String) -> Unit,
    onSaveEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onStartEditing: (StudyTip) -> Unit
) {
    if (tipToDelete != null) {
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Delete Tip") },
            text = { Text("Are you sure you want to delete this tip?") },
            confirmButton = {
                TextButton(onClick = { onConfirmDelete(tipToDelete) }) {
                    Text("Delete", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDelete) {
                    Text("Cancel")
                }
            }
        )
    }

    if (isEditing) {
        AlertDialog(
            onDismissRequest = onCancelEdit,
            title = { Text("Edit Tip", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = editDraftAuthor,
                        onValueChange = onEditDraftAuthorChange,
                        label = { Text("Your Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editDraftTip,
                        onValueChange = onEditDraftTipChange,
                        label = { Text("Study tip...") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onSaveEdit) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelEdit) {
                    Text("Cancel")
                }
            }
        )
    }

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bghome),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            listOf(Color.Black.copy(0.5f), Color.Black.copy(0.95f))
        )))

        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(48.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Group, null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Community", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("Share your study tips!", fontSize = 13.sp, color = Color.White.copy(0.6f))
                }
            }

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Share a Study Tip", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = draftAuthor,
                        onValueChange = onDraftAuthorChange,
                        label = { Text("Your Name (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draftTip,
                        onValueChange = onDraftTipChange,
                        label = { Text("Your study tip...") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black
                        )
                    )
                    Spacer(Modifier.height(12.dp))

                    if (postSuccess) {
                        Text("✅ Tip posted successfully!", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                    }

                    Button(
                        onClick = onPostTip,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Post Tip", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text("Community Tips", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))

            if (isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tips) { tip ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tip.author.take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = tip.author,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black,
                                        maxLines = 1,
                                        fontSize = 14.sp,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.wrapContentWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(0.1f))
                                            .clickable { onStartEditing(tip) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color.Red.copy(0.1f))
                                            .clickable { onDeleteRequest(tip) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color.Red,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(tip.tip, color = Color.DarkGray, fontSize = 14.sp)
                        }
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

// ── SCREEN 4: PROFILE ───────────────────────────────────────────────────────
@Composable
fun ProfileScreen(navController: NavController, vm: UserViewModel) {
    ProfileContent(
        userName = vm.profile.name,
        faculty = vm.profile.faculty,
        studentId = vm.profile.studentId,
        totalGPA = vm.totalGPA,
        onLogout = {
            vm.logout()
            navController.navigate("login") { popUpTo("home") { inclusive = true } }
        }
    )
}

@Composable
fun ProfileContent(
    userName: String,
    faculty: String,
    studentId: String,
    totalGPA: Double,
    onLogout: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bghome),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Color.Black.copy(0.85f)))

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            Box(Modifier.size(100.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), Alignment.Center) {
                Text(if (userName.isNotEmpty()) userName.take(1) else "A",
                    fontSize = 40.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text(userName, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("$faculty | $studentId", color = Color.White)

            Spacer(Modifier.height(32.dp))
            Card(modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Current GPA", fontWeight = FontWeight.ExtraBold, color = Color.Black)
                            Text("%.2f".format(totalGPA), color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Year", fontWeight = FontWeight.ExtraBold, color = Color.Black)
                            Text("3", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text("Progress to 4.0", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { (totalGPA / 4.0).toFloat() },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                }
            }
            Spacer(Modifier.height(40.dp))
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("LOGOUT", fontWeight = FontWeight.Black, color = Color.White)
            }
        }
    }
}

// ── SCREEN 5: ADD/EDIT FORM ────────────────────────────────────────────────
@Composable
fun FormScreen(navController: NavController, vm: UserViewModel) {
    val colorOptions = listOf(Color(0xFF2196F3), Color(0xFF4CAF50), Color(0xFFFF9800), Color(0xFFE91E63))

    FormContent(
        isEditing = vm.isEditing,
        draftName = vm.draftName,
        onDraftNameChange = { vm.draftName = it },
        draftCredits = vm.draftCredits,
        onDraftCreditsChange = { vm.draftCredits = it },
        draftGrade = vm.draftGrade,
        onDraftGradeChange = { vm.draftGrade = it },
        draftColor = vm.draftColor,
        colorOptions = colorOptions,
        onSave = { selectedColor ->
            if (vm.isEditing) vm.saveEdit(selectedColor)
            else vm.addSubject(selectedColor)
            navController.popBackStack()
            vm.clearDrafts()
        },
        onBack = { navController.popBackStack() }
    )
}

@Composable
fun FormContent(
    isEditing: Boolean,
    draftName: String,
    onDraftNameChange: (String) -> Unit,
    draftCredits: String,
    onDraftCreditsChange: (String) -> Unit,
    draftGrade: String,
    onDraftGradeChange: (String) -> Unit,
    draftColor: Color?,
    colorOptions: List<Color>,
    onSave: (Color) -> Unit,
    onBack: () -> Unit
) {
    var selectedColor by remember { mutableStateOf(draftColor ?: colorOptions[0]) }

    Box(Modifier.fillMaxSize()) {
        Image(painter = painterResource(R.drawable.bghome), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Color.Black.copy(0.75f)))

        Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
            }
            Text(if(isEditing) "Edit Course" else "Add New Course", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color.White)
            Spacer(Modifier.height(32.dp))

            val fieldColors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)

            OutlinedTextField(
                value = draftName, onValueChange = onDraftNameChange,
                label = { Text("Course Name") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = draftCredits, onValueChange = onDraftCreditsChange,
                label = { Text("Credits") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = draftGrade, onValueChange = onDraftGradeChange,
                label = { Text("Grade (e.g., A, B+)") }, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
            Spacer(Modifier.height(24.dp))

            Text("Choose Tag Color", color = Color.White, fontWeight = FontWeight.Bold)
            Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                colorOptions.forEach { color ->
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(color)
                            .clickable { selectedColor = color }
                            .border(if (selectedColor == color) 3.dp else 0.dp, Color.White, CircleShape)
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
            Button(
                onClick = { onSave(selectedColor) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("SAVE CHANGES", fontWeight = FontWeight.Black) }
        }
    }
}

// ── PREVIEWS ────────────────────────────────────────────────────────────────

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun PreviewLogin() {
    AppTheme {
        LoginContent(
            name = "Afnan Naufal",
            onNameChange = {},
            onLoginClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun PreviewHome() {
    val sampleSubjects = listOf(
        SubjectRecord(1, "Mobile Programming", 3, "A", "Dr. Nazatul", Color(0xFF2196F3)),
        SubjectRecord(2, "Data Structures", 4, "B+", "Dr. Abu", Color(0xFF4CAF50)),
        SubjectRecord(3, "Web Development", 3, "A-", "Dr. Siti", Color(0xFFFF9800))
    )
    AppTheme {
        HomeContent(
            subjects = sampleSubjects,
            searchQuery = "",
            onSearchQueryChange = {},
            userName = "Afnan Naufal",
            onProfileClick = {},
            onEditSubject = {},
            onDeleteSubject = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun PreviewFocus() {
    AppTheme {
        FocusContent(
            isTimerRunning = false,
            timeLeft = 1500,
            onToggleTimer = {},
            onResetTimer = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun PreviewProfile() {
    AppTheme {
        ProfileContent(
            userName = "Afnan Naufal",
            faculty = "Faculty of Computing",
            studentId = "A209516",
            totalGPA = 3.85,
            onLogout = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun PreviewForm() {
    AppTheme {
        FormContent(
            isEditing = false,
            draftName = "Mobile Programming",
            onDraftNameChange = {},
            draftCredits = "3",
            onDraftCreditsChange = {},
            draftGrade = "A",
            onDraftGradeChange = {},
            draftColor = Color(0xFF2196F3),
            colorOptions = listOf(Color(0xFF2196F3), Color(0xFF4CAF50)),
            onSave = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Screen 6 - Motivation")
@Composable
fun PreviewMotivation() {
    AppTheme {
        MotivationContent(
            quote = "Success is not final, failure is not fatal: it is the courage to continue that counts.",
            author = "Winston Churchill",
            isLoading = false,
            shakeDetected = false,
            onFetchQuote = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Screen 7 - Community")
@Composable
fun PreviewCommunity() {
    val sampleTips = listOf(
        StudyTip("Afnan", "Take short breaks every 25 minutes."),
        StudyTip("Naufal", "Explain what you learned to someone else.")
    )
    AppTheme {
        CommunityContent(
            tips = sampleTips,
            draftAuthor = "",
            onDraftAuthorChange = {},
            draftTip = "",
            onDraftTipChange = {},
            onPostTip = {},
            postSuccess = false,
            isLoading = false,
            tipToDelete = null,
            onConfirmDelete = {},
            onDismissDelete = {},
            onDeleteRequest = {},
            isEditing = false,
            editDraftAuthor = "",
            onEditDraftAuthorChange = {},
            editDraftTip = "",
            onEditDraftTipChange = {},
            onSaveEdit = {},
            onCancelEdit = {},
            onStartEditing = {}
        )
    }
}