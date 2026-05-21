package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Appointment
import com.example.data.model.Reminder
import com.example.ui.theme.*
import com.example.ui.viewmodel.CareViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DailyCareScreen(
    viewModel: CareViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appointments by viewModel.appointments.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val priorityAppointment by viewModel.priorityAppointment.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0: Schedule, 1: Reminders, 2: History, 3: Settings
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SleekBg,
        bottomBar = {
            SleekBottomNavigation(
                activeTab = activeTab,
                onTabSelected = { activeTab = it },
                onAddClicked = { showAddDialog = true }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header
            SleekHeader(
                onMenuClick = {
                    Toast.makeText(context, "Menu opened", Toast.LENGTH_SHORT).show()
                },
                onProfileClick = {
                    Toast.makeText(
                        context, 
                        "Daily Care v1.0 • Designed with Sleek theme", 
                        Toast.LENGTH_LONG
                    ).show()
                }
            )

            // Screen Content with slide/fade animations
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn() + slideInVertically { it / 6 } togetherWith
                            fadeOut() + slideOutVertically { it / 6 }
                },
                label = "TabContentTransition"
            ) { targetTab ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    when (targetTab) {
                        0 -> ScheduleTab(
                            appointments = appointments,
                            priorityAppointment = priorityAppointment,
                            onDeleteAppointment = { viewModel.deleteAppointment(it) },
                            onGetDirections = { name ->
                                Toast.makeText(context, "Calculating directions to $name", Toast.LENGTH_SHORT).show()
                            },
                            onCall = { phone ->
                                Toast.makeText(context, "Calling $phone...", Toast.LENGTH_SHORT).show()
                            }
                        )
                        1 -> RemindersTab(
                            reminders = reminders.filter { !it.isCompleted },
                            completedReminders = reminders.filter { it.isCompleted },
                            onToggleCompletion = { viewModel.toggleReminderCompletion(it) },
                            onDeleteReminder = { viewModel.deleteReminder(it) }
                        )
                        2 -> HistoryTab(
                            appointments = appointments,
                            reminders = reminders,
                            onDeleteAppointment = { viewModel.deleteAppointment(it) },
                            onDeleteReminder = { viewModel.deleteReminder(it) }
                        )
                        3 -> SettingsTab(
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }

    // Modal dialog to add reminders or appointments
    if (showAddDialog) {
        AddDailyCareDialog(
            onDismiss = { showAddDialog = false },
            onAddAppointment = { doctor, specialty, time, isUrgent, phone, notes ->
                viewModel.addAppointment(doctor, specialty, time, isUrgent, phone, notes)
                showAddDialog = false
                activeTab = 0 // Auto navigate to Schedule tab
                Toast.makeText(context, "Appointment created", Toast.LENGTH_SHORT).show()
            },
            onAddReminder = { title, time, category, notes ->
                viewModel.addReminder(title, time, category, notes)
                showAddDialog = false
                activeTab = 1 // Auto navigate to Reminders tab
                Toast.makeText(context, "Reminder added", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// Header
@Composable
fun SleekHeader(
    onMenuClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.testTag("menu_header_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = SleekTextGray
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SleekPrimaryContainer)
                    .clickable { onProfileClick() }
                    .testTag("profile_header_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = SleekOnPrimaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Daily Care",
            fontSize = 32.sp,
            fontWeight = FontWeight.Normal,
            color = SleekTextDark,
            letterSpacing = (-0.5).sp
        )
    }
}

// Bottom Navigation Bar matching Tailwind CSS spec
@Composable
fun SleekBottomNavigation(
    activeTab: Int,
    onTabSelected: (Int) -> Unit,
    onAddClicked: () -> Unit
) {
    Column {
        Divider(color = SleekBorder, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SleekBottomNavBg)
                .navigationBarsPadding()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Tab 0: Schedule
            IconButtonWithLabel(
                icon = Icons.Default.DateRange,
                label = "Schedule",
                isActive = activeTab == 0,
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_nav_tab_0"),
                onClick = { onTabSelected(0) }
            )

            // Tab 1: Reminders
            IconButtonWithLabel(
                icon = Icons.Default.Notifications,
                label = "Reminders",
                isActive = activeTab == 1,
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_nav_tab_1"),
                onClick = { onTabSelected(1) }
            )

            // Center: Add Button (Elevated)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .offset(y = (-18).dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(12.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(SleekPrimaryContainer)
                        .clickable { onAddClicked() }
                        .testTag("floating_add_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Item",
                        tint = SleekOnPrimaryContainer,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            // Tab 2: History
            IconButtonWithLabel(
                icon = Icons.Default.Check,
                label = "History",
                isActive = activeTab == 2,
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_nav_tab_2"),
                onClick = { onTabSelected(2) }
            )

            // Tab 3: Settings
            IconButtonWithLabel(
                icon = Icons.Default.Settings,
                label = "Settings",
                isActive = activeTab == 3,
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_nav_tab_3"),
                onClick = { onTabSelected(3) }
            )
        }
    }
}

@Composable
fun IconButtonWithLabel(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isActive) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(SleekPrimaryContainer)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = SleekOnPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = SleekTextGray.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (isActive) SleekOnPrimaryContainer else SleekTextGray.copy(alpha = 0.6f)
        )
    }
}

// TAB 1: Schedule Tab
@Composable
fun ScheduleTab(
    appointments: List<Appointment>,
    priorityAppointment: Appointment?,
    onDeleteAppointment: (Appointment) -> Unit,
    onGetDirections: (String) -> Unit,
    onCall: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Priority Area
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Priority Appointment",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextGray,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Urgent",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SleekUrgent
                    )
                }

                if (priorityAppointment != null) {
                    PriorityBannerCard(
                        appointment = priorityAppointment,
                        onGetDirections = { onGetDirections(priorityAppointment.doctorName) },
                        onCall = { onCall(priorityAppointment.phone) }
                    )
                } else {
                    CardEmptyState(
                        text = "No Urgent Appointments scheduled today. Tap (+) below to add.",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // List Area
        item {
            Text(
                text = "All Appointments",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SleekTextGray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        val nonPriorityAppointments = appointments.filter { it.id != (priorityAppointment?.id ?: -1) }

        if (nonPriorityAppointments.isEmpty()) {
            item {
                Text(
                    text = "No secondary appointments scheduled.",
                    fontSize = 14.sp,
                    color = SleekTextGray.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                )
            }
        } else {
            items(nonPriorityAppointments, key = { it.id }) { appt ->
                AppointmentCard(
                    appointment = appt,
                    onDelete = { onDeleteAppointment(appt) },
                    onCall = { onCall(appt.phone) },
                    onDirections = { onGetDirections(appt.doctorName) }
                )
            }
        }
    }
}

@Composable
fun PriorityBannerCard(
    appointment: Appointment,
    onGetDirections: () -> Unit,
    onCall: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .testTag("priority_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SleekPrimary)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = appointment.timeLabel,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = appointment.doctorName,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = appointment.specialty,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star, // substitute for medical_services
                        contentDescription = "Medical",
                        tint = Color.White
                    )
                }
            }

            if (appointment.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = appointment.notes,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onGetDirections,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SleekPrimaryContainer,
                        contentColor = SleekOnPrimaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("get_directions_button"),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(text = "Get Directions", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                OutlinedButton(
                    onClick = onCall,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("call_doctor_button"),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Call Logo",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Call", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun AppointmentCard(
    appointment: Appointment,
    onDelete: () -> Unit,
    onCall: () -> Unit,
    onDirections: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SleekBorder, RoundedCornerShape(20.dp))
            .clickable { expanded = !expanded }
            .testTag("appointment_card_${appointment.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SleekWaterBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Appointment",
                        tint = SleekOnPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = appointment.doctorName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextDark
                        )
                        if (appointment.isUrgent) {
                            Text(
                                text = "Urgent",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekUrgent,
                                modifier = Modifier
                                    .background(SleekTaskBg, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${appointment.specialty} • ${appointment.timeLabel}",
                        fontSize = 12.sp,
                        color = SleekTextGray
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    if (appointment.notes.isNotEmpty()) {
                        Text(
                            text = "Notes:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextDark
                        )
                        Text(
                            text = appointment.notes,
                            fontSize = 13.sp,
                            color = SleekTextGray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Text(
                        text = "Phone: ${appointment.phone}",
                        fontSize = 12.sp,
                        color = SleekTextGray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDelete,
                            colors = IconButtonDefaults.iconButtonColors(contentColor = SleekUrgent)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Cancel Appointment"
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = onDirections) {
                                Text("Get Directions", color = SleekPrimary)
                            }
                            TextButton(onClick = onCall) {
                                Text("Call", color = SleekPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// TAB 2: Reminders Tab
@Composable
fun RemindersTab(
    reminders: List<Reminder>,
    completedReminders: List<Reminder>,
    onToggleCompletion: (Reminder) -> Unit,
    onDeleteReminder: (Reminder) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Active Reminders (${reminders.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SleekTextGray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (reminders.isEmpty()) {
            item {
                CardEmptyState(
                    text = "All reminders completed! Outstanding job. 🌿",
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(reminders, key = { it.id }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onToggleCompletion = { onToggleCompletion(reminder) },
                    onDelete = { onDeleteReminder(reminder) },
                    modifier = Modifier.testTag("reminder_card_${reminder.id}")
                )
            }
        }

        if (completedReminders.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Completed (${completedReminders.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekTextGray,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            items(completedReminders, key = { it.id }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onToggleCompletion = { onToggleCompletion(reminder) },
                    onDelete = { onDeleteReminder(reminder) },
                    modifier = Modifier
                        .testTag("completed_reminder_card_${reminder.id}")
                        .alpha(0.6f)
                )
            }
        }
    }
}

@Composable
fun ReminderCard(
    reminder: Reminder,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    // Map categories to styling colors and icons based on sleek specs
    val categoryStyle = when (reminder.category.lowercase()) {
        "pill" -> ReminderCatStyle(SleekPillBg, SleekPillText, Icons.Default.Favorite) // substitute pill icon
        "assignment" -> ReminderCatStyle(SleekTaskBg, SleekTaskText, Icons.Default.List) // substitute assignment
        "water" -> ReminderCatStyle(SleekWaterBg, SleekWaterText, Icons.Default.Refresh) // substitute hydration
        else -> ReminderCatStyle(SleekPrimaryContainer, SleekOnPrimaryContainer, Icons.Default.Notifications)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SleekBorder, RoundedCornerShape(20.dp))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Left Icon Box with Sleek style
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(categoryStyle.bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryStyle.icon,
                        contentDescription = "Category Icon",
                        tint = categoryStyle.textColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Mid Text
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reminder.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = SleekTextDark,
                        textDecoration = if (reminder.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                    )
                    Text(
                        text = reminder.timeLabel,
                        fontSize = 12.sp,
                        color = SleekTextGray
                    )
                }

                // Check Circle Toggle
                IconButton(
                    onClick = onToggleCompletion,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (reminder.isCompleted) Icons.Default.CheckCircle else Icons.Default.PlayArrow, // Outlined equivalent
                        contentDescription = "Toggle completion",
                        tint = if (reminder.isCompleted) categoryStyle.textColor else SleekTextLight,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    if (reminder.notes.isNotEmpty()) {
                        Text(
                            text = "Instructions:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextDark
                        )
                        Text(
                            text = reminder.notes,
                            fontSize = 13.sp,
                            color = SleekTextGray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Category: ${reminder.category.replaceFirstChar { it.uppercase() }}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = SleekTextGray
                        )

                        IconButton(
                            onClick = onDelete,
                            colors = IconButtonDefaults.iconButtonColors(contentColor = SleekUrgent)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Reminder"
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ReminderCatStyle(
    val bgColor: Color,
    val textColor: Color,
    val icon: ImageVector
)

// TAB 3: History Timeline Logs
@Composable
fun HistoryTab(
    appointments: List<Appointment>,
    reminders: List<Reminder>,
    onDeleteAppointment: (Appointment) -> Unit,
    onDeleteReminder: (Reminder) -> Unit
) {
    val completedReminers = reminders.filter { it.isCompleted }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Completed Activities Archive",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SleekTextGray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (completedReminers.isEmpty()) {
            item {
                CardEmptyState(
                    text = "No recorded history for today. Check off reminders daily to populate your history logs.",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            items(completedReminers, key = { "rem_${it.id}" }) { reminder ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SleekBorder.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(SleekPillBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Completed",
                                    tint = SleekPillText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = reminder.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = SleekTextDark,
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                )
                                Text(
                                    text = "Checked off: ${reminder.timeLabel}",
                                    fontSize = 11.sp,
                                    color = SleekTextGray
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDeleteReminder(reminder) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Purge historical item",
                                tint = SleekTextLight,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// TAB 4: Settings Tab
@Composable
fun SettingsTab(
    viewModel: CareViewModel
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Dashboard Configuration",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SleekTextGray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SleekBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Demo Sandbox controls",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "If you delete all reminders or priority appointments, you can restore Dr. Thorne and the initial test settings with one tap.",
                        fontSize = 12.sp,
                        color = SleekTextGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.resetData()
                            Toast.makeText(context, "Demo settings restored!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SleekPrimaryContainer,
                            contentColor = SleekOnPrimaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_data_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset & Populate Default Demo Data")
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SleekBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Daily Care Information",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextDark
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SleekInfoRow(label = "Developer Profile", value = "ahujasparsh0@gmail.com")
                    Divider(color = SleekBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
                    SleekInfoRow(label = "Application Version", value = "1.0.0 (Sleek Theme)")
                    Divider(color = SleekBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
                    SleekInfoRow(label = "Engine Persistence", value = "Local SQLite Room")
                }
            }
        }
    }
}

@Composable
fun SleekInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, color = SleekTextGray)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
    }
}

@Composable
fun CardEmptyState(
    text: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SleekBorder, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = SleekTextGray,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

// Add Modal Dialog (Supports creation of Reminders and Appointments)
@Composable
fun AddDailyCareDialog(
    onDismiss: () -> Unit,
    onAddAppointment: (doctor: String, specialty: String, time: String, isUrgent: Boolean, phone: String, notes: String) -> Unit,
    onAddReminder: (title: String, time: String, category: String, notes: String) -> Unit
) {
    var activeCreationTab by remember { mutableStateOf(0) } // 0: Reminder, 1: Appointment

    // Common Text Fields State
    var fieldTitleOrDoctor by remember { mutableStateOf("") }
    var fieldTimeLabel by remember { mutableStateOf("") }
    var fieldNotes by remember { mutableStateOf("") }

    // Appointment Specific State
    var fieldSpecialty by remember { mutableStateOf("") }
    var fieldPhone by remember { mutableStateOf("") }
    var fieldIsUrgent by remember { mutableStateOf(false) }

    // Reminder Specific State
    var selectedCategory by remember { mutableStateOf("pill") } // pill, assignment, water

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(28.dp))
                .testTag("add_dialog"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                // Headline
                Text(
                    text = "Add Daily Entry",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekTextDark,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Dialog tab selection
                TabRow(
                    selectedTabIndex = activeCreationTab,
                    containerColor = SleekBottomNavBg,
                    indicator = { tabPositions ->
                        Box(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[activeCreationTab])
                                .height(3.dp)
                                .background(SleekPrimary)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .padding(bottom = 16.dp)
                ) {
                    Tab(
                        selected = activeCreationTab == 0,
                        onClick = { activeCreationTab = 0 },
                        text = { Text("Reminder", fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                        selectedContentColor = SleekPrimary,
                        unselectedContentColor = SleekTextGray
                    )
                    Tab(
                        selected = activeCreationTab == 1,
                        onClick = { activeCreationTab = 1 },
                        text = { Text("Appointment", fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                        selectedContentColor = SleekPrimary,
                        unselectedContentColor = SleekTextGray
                    )
                }

                if (activeCreationTab == 0) {
                    // Create Reminder Form
                    OutlinedTextField(
                        value = fieldTitleOrDoctor,
                        onValueChange = { fieldTitleOrDoctor = it },
                        label = { Text("Reminder Title (e.g. Omega 3 Medication)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = fieldTimeLabel,
                        onValueChange = { fieldTimeLabel = it },
                        label = { Text("Time Label (e.g. Breakfast • 8:00 AM)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Category Selection Buttons matching Tailwind
                    Text(
                        text = "Category Icon Palette",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextGray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategorySelectionButton(
                            title = "Pill 💊",
                            selected = selectedCategory == "pill",
                            color = SleekPillBg,
                            onClick = { selectedCategory = "pill" },
                            modifier = Modifier.weight(1f)
                        )
                        CategorySelectionButton(
                            title = "Task 📋",
                            selected = selectedCategory == "assignment",
                            color = SleekTaskBg,
                            onClick = { selectedCategory = "assignment" },
                            modifier = Modifier.weight(1f)
                        )
                        CategorySelectionButton(
                            title = "Water 💧",
                            selected = selectedCategory == "water",
                            color = SleekWaterBg,
                            onClick = { selectedCategory = "water" },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = fieldNotes,
                        onValueChange = { fieldNotes = it },
                        label = { Text("Instructions/Notes (Optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .padding(bottom = 24.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Save Core Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", color = SleekTextGray)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = {
                                if (fieldTitleOrDoctor.isNotBlank()) {
                                    onAddReminder(
                                        fieldTitleOrDoctor,
                                        fieldTimeLabel.ifEmpty { "10:00 AM" },
                                        selectedCategory,
                                        fieldNotes
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                            modifier = Modifier.testTag("submit_reminder_button")
                        ) {
                            Text("Save Reminder")
                        }
                    }
                } else {
                    // Create Appointment Form
                    OutlinedTextField(
                        value = fieldTitleOrDoctor,
                        onValueChange = { fieldTitleOrDoctor = it },
                        label = { Text("Doctor's Name (e.g. Dr. Lin)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = fieldSpecialty,
                        onValueChange = { fieldSpecialty = it },
                        label = { Text("Specialty (e.g. Cardiology review)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = fieldTimeLabel,
                        onValueChange = { fieldTimeLabel = it },
                        label = { Text("Meeting Time (e.g. 2:30 PM • Today)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = fieldPhone,
                        onValueChange = { fieldPhone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Mark urgent priority appointment", fontSize = 14.sp)
                        Switch(
                            checked = fieldIsUrgent,
                            onCheckedChange = { fieldIsUrgent = it }
                        )
                    }

                    OutlinedTextField(
                        value = fieldNotes,
                        onValueChange = { fieldNotes = it },
                        label = { Text("Clinic notes/Instructions (Optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .padding(bottom = 24.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Final Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", color = SleekTextGray)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = {
                                if (fieldTitleOrDoctor.isNotBlank()) {
                                    onAddAppointment(
                                        fieldTitleOrDoctor,
                                        fieldSpecialty.ifEmpty { "General Physician" },
                                        fieldTimeLabel.ifEmpty { "Today" },
                                        fieldIsUrgent,
                                        fieldPhone.ifEmpty { "555-0100" },
                                        fieldNotes
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                            modifier = Modifier.testTag("submit_appointment_button")
                        ) {
                            Text("Save Appointment")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategorySelectionButton(
    title: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) color else Color.White)
            .border(
                width = 1.dp,
                color = if (selected) color else SleekBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = SleekTextDark
        )
    }
}
