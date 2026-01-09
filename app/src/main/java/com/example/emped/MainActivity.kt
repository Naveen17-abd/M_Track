package com.example.emped

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.emped.ui.theme.EmpEdTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase Auth using getInstance() instead of KTX
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        
        enableEdgeToEdge()
        setContent {
            EmpEdTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        var currentScreen by remember { mutableStateOf("role_selection") }
                        
                        // Dashboard state
                        var totalEmployees by remember { mutableIntStateOf(5) }
                        var tasksAssigned by remember { mutableIntStateOf(3) }
                        var pendingReviews by remember { mutableIntStateOf(3) }
                        
                        // Team Directory state
                        val teamMembers = remember { mutableStateListOf<TeamMember>() }
                        
                        // Fetch employees (simplified)
                        LaunchedEffect(Unit) {
                            firestore.collection("employees").get()
                                .addOnSuccessListener { result ->
                                    teamMembers.clear()
                                    for (document in result) {
                                        val name = document.getString("name") ?: "Unknown"
                                        val role = document.getString("position") ?: "Employee" // Using 'position' as role
                                        val id = document.id
                                        // Default mock values for rating and progress until implemented in DB
                                        val rating = 4.5f 
                                        val progress = 0.7f
                                        teamMembers.add(TeamMember(id, name, role, rating, progress))
                                    }
                                    totalEmployees = teamMembers.size
                                }
                        }

                        when (currentScreen) {
                            "role_selection" -> RoleSelectionScreen(
                                onAdminSelected = { currentScreen = "admin_login" },
                                onEmployeeSelected = { currentScreen = "employee_login" }
                            )
                            "admin_login" -> AdminLoginScreen(
                                onBackClick = { currentScreen = "role_selection" },
                                onSignInClick = { email, password ->
                                    signIn(email, password) { success ->
                                        if (success) {
                                            currentScreen = "admin_dashboard"
                                        }
                                    }
                                },
                                onCreateAccountClick = {
                                    currentScreen = "admin_signup"
                                }
                            )
                            "admin_signup" -> AdminSignupScreen(
                                onBackClick = { currentScreen = "admin_login" },
                                onSignUpClick = { email, password ->
                                    createAccount(email, password) { success ->
                                        if (success) {
                                            currentScreen = "admin_login"
                                        }
                                    }
                                }
                            )
                            "admin_dashboard" -> AdminDashboardScreen(
                                totalEmployees = totalEmployees,
                                tasksAssigned = tasksAssigned,
                                pendingReviews = pendingReviews,
                                onLogoutClick = {
                                    auth.signOut()
                                    currentScreen = "role_selection"
                                },
                                onAddStaffClick = {
                                    currentScreen = "add_staff"
                                },
                                onNewTaskClick = {
                                    currentScreen = "assign_task"
                                },
                                onReviewClick = {
                                    currentScreen = "review_screen"
                                },
                                onTeamsClick = {
                                    currentScreen = "team_directory"
                                },
                                onChartsClick = {
                                    currentScreen = "analytics_screen"
                                },
                                onProfileClick = {
                                    currentScreen = "my_profile"
                                }
                            )
                            "add_staff" -> AddStaffScreen(
                                onBackClick = { currentScreen = "admin_dashboard" },
                                onAddStaffClick = { name, email, position, department ->
                                    val employee = hashMapOf(
                                        "name" to name,
                                        "email" to email,
                                        "position" to position,
                                        "department" to department
                                    )
                                    
                                    firestore.collection("employees")
                                        .add(employee)
                                        .addOnSuccessListener { documentReference ->
                                            Toast.makeText(this@MainActivity, "Staff Added to Firestore", Toast.LENGTH_SHORT).show()
                                            // Update local list
                                            teamMembers.add(TeamMember(documentReference.id, name, position, 4.5f, 0.7f))
                                            totalEmployees = teamMembers.size
                                            currentScreen = "admin_dashboard"
                                        }
                                        .addOnFailureListener { e ->
                                            Toast.makeText(this@MainActivity, "Error adding staff: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            )
                            "assign_task" -> AssignTaskScreen(
                                onBackClick = { currentScreen = "admin_dashboard" },
                                onAssignTaskClick = { employee, title, desc, deadline, priority ->
                                    val task = hashMapOf(
                                        "assignedTo" to employee,
                                        "title" to title,
                                        "description" to desc,
                                        "deadline" to deadline,
                                        "priority" to priority,
                                        "status" to "PENDING"
                                    )
                                    
                                    firestore.collection("tasks")
                                        .add(task)
                                        .addOnSuccessListener {
                                            tasksAssigned++
                                            Toast.makeText(this@MainActivity, "Task Assigned: $title", Toast.LENGTH_SHORT).show()
                                            currentScreen = "admin_dashboard"
                                        }
                                        .addOnFailureListener { e ->
                                            Toast.makeText(this@MainActivity, "Error assigning task: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            )
                            "review_screen" -> ReviewScreen(
                                onBackClick = { currentScreen = "admin_dashboard" },
                                onSubmitReviewClick = { employee, ratings, feedback ->
                                    val review = hashMapOf(
                                        "employee" to employee,
                                        "ratings" to ratings,
                                        "feedback" to feedback,
                                        "timestamp" to com.google.firebase.Timestamp.now()
                                    )
                                    
                                    firestore.collection("reviews")
                                        .add(review)
                                        .addOnSuccessListener {
                                            if (pendingReviews > 0) pendingReviews--
                                            Toast.makeText(this@MainActivity, "Review Submitted", Toast.LENGTH_SHORT).show()
                                            currentScreen = "admin_dashboard"
                                        }
                                        .addOnFailureListener { e ->
                                            Toast.makeText(this@MainActivity, "Error submitting review: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            )
                            "team_directory" -> TeamDirectoryScreen(
                                teamMembers = teamMembers,
                                onBackClick = { currentScreen = "admin_dashboard" },
                                onMemberClick = { memberId ->
                                    currentScreen = "admin_employee_detail"
                                }
                            )
                            "admin_employee_detail" -> EmployeeProfileScreen(
                                onBackClick = { currentScreen = "team_directory" },
                                onAssignTaskClick = { currentScreen = "assign_task" },
                                onAddReviewClick = { currentScreen = "review_screen" },
                                onLogoutClick = {
                                    auth.signOut()
                                    currentScreen = "role_selection"
                                },
                                onTeamsClick = { currentScreen = "team_directory" }
                            )
                            "analytics_screen" -> AnalyticsScreen(
                                onBackClick = { currentScreen = "admin_dashboard" },
                                onHomeClick = { currentScreen = "admin_dashboard" },
                                onTeamsClick = { currentScreen = "team_directory" }
                            )
                            "my_profile" -> MyProfileScreen(
                                onHomeClick = { currentScreen = "admin_dashboard" },
                                onTeamsClick = { currentScreen = "team_directory" },
                                onChartsClick = { currentScreen = "analytics_screen" },
                                onLogoutClick = {
                                    auth.signOut()
                                    currentScreen = "role_selection"
                                },
                                onAccountSettingsClick = {
                                    currentScreen = "account_settings"
                                },
                                onPrivacyPolicyClick = {
                                    currentScreen = "privacy_policy"
                                },
                                onHelpSupportClick = {
                                    currentScreen = "help_support"
                                },
                                onEditProfileClick = {
                                    currentScreen = "edit_profile"
                                }
                            )
                            "edit_profile" -> EditProfileScreen(
                                onBackClick = { currentScreen = "my_profile" },
                                onLogoutClick = {
                                    auth.signOut()
                                    currentScreen = "role_selection"
                                },
                                onHomeClick = { currentScreen = "admin_dashboard" },
                                onTeamsClick = { currentScreen = "team_directory" },
                                onChartsClick = { currentScreen = "analytics_screen" },
                                onMeClick = { currentScreen = "my_profile" },
                                onSaveChangesClick = { name, email, phone ->
                                    val user = auth.currentUser
                                    if (user != null) {
                                        val profileUpdates = hashMapOf<String, Any>(
                                            "name" to name,
                                            "email" to email,
                                            "phone" to phone
                                        )
                                        // Store admin profile in 'admins' collection or just generic 'users'
                                        firestore.collection("admins").document(user.uid)
                                            .set(profileUpdates)
                                            .addOnSuccessListener {
                                                Toast.makeText(this@MainActivity, "Profile Updated: $name", Toast.LENGTH_SHORT).show()
                                                currentScreen = "my_profile"
                                            }
                                            .addOnFailureListener { e ->
                                                Toast.makeText(this@MainActivity, "Error updating profile: ${e.message}", Toast.LENGTH_SHORT).show()
                                            }
                                    } else {
                                        Toast.makeText(this@MainActivity, "User not authenticated", Toast.LENGTH_SHORT).show()
                                        // Fallback for demo without auth
                                        Toast.makeText(this@MainActivity, "Profile Updated: $name (Demo)", Toast.LENGTH_SHORT).show()
                                        currentScreen = "my_profile"
                                    }
                                }
                            )
                            "help_support" -> HelpSupportScreen(
                                onBackClick = { currentScreen = "my_profile" },
                                onLogoutClick = {
                                    auth.signOut()
                                    currentScreen = "role_selection"
                                },
                                onHomeClick = { currentScreen = "admin_dashboard" },
                                onTeamsClick = { currentScreen = "team_directory" },
                                onChartsClick = { currentScreen = "analytics_screen" },
                                onMeClick = { currentScreen = "my_profile" }
                            )
                            "account_settings" -> SettingsScreen(
                                onBackClick = { currentScreen = "my_profile" },
                                onLogoutClick = {
                                    auth.signOut()
                                    currentScreen = "role_selection"
                                },
                                onHomeClick = { currentScreen = "admin_dashboard" },
                                onTeamsClick = { currentScreen = "team_directory" },
                                onChartsClick = { currentScreen = "analytics_screen" },
                                onMeClick = { currentScreen = "my_profile" }
                            )
                            "privacy_policy" -> PrivacyPolicyScreen(
                                onBackClick = { currentScreen = "my_profile" },
                                onLogoutClick = {
                                    auth.signOut()
                                    currentScreen = "role_selection"
                                },
                                onHomeClick = { currentScreen = "admin_dashboard" },
                                onTeamsClick = { currentScreen = "team_directory" },
                                onChartsClick = { currentScreen = "analytics_screen" },
                                onMeClick = { currentScreen = "my_profile" }
                            )
                            "employee_login" -> EmployeeLoginScreen(
                                onBackClick = { currentScreen = "role_selection" },
                                onSignInClick = { id, password ->
                                    signIn(id, password) { success ->
                                        if (success) {
                                            currentScreen = "employee_dashboard"
                                        }
                                    }
                                },
                                onCreateAccountClick = {
                                    currentScreen = "employee_signup"
                                }
                            )
                            "employee_signup" -> EmployeeSignupScreen(
                                onBackClick = { currentScreen = "employee_login" },
                                onSignUpClick = { email, password ->
                                    createAccount(email, password) { success ->
                                        if (success) {
                                            currentScreen = "employee_login"
                                        }
                                    }
                                }
                            )
                            "employee_dashboard" -> EmployeeDashboardScreen(
                                onLogoutClick = {
                                    currentScreen = "role_selection"
                                },
                                onTasksClick = {
                                    currentScreen = "employee_tasks"
                                },
                                onReviewsClick = {
                                    currentScreen = "employee_reviews"
                                },
                                onMeClick = {
                                    currentScreen = "employee_me"
                                }
                            )
                            "employee_tasks" -> EmployeeTasksScreen(
                                onHomeClick = {
                                    currentScreen = "employee_dashboard"
                                },
                                onLogoutClick = {
                                    currentScreen = "role_selection"
                                },
                                onReviewsClick = {
                                    currentScreen = "employee_reviews"
                                },
                                onMeClick = {
                                    currentScreen = "employee_me"
                                }
                            )
                            "employee_reviews" -> EmployeeReviewsScreen(
                                onHomeClick = {
                                    currentScreen = "employee_dashboard"
                                },
                                onLogoutClick = {
                                    currentScreen = "role_selection"
                                },
                                onTasksClick = {
                                    currentScreen = "employee_tasks"
                                },
                                onMeClick = {
                                    currentScreen = "employee_me"
                                }
                            )
                            "employee_me" -> EmployeeMeScreen(
                                onHomeClick = { currentScreen = "employee_dashboard" },
                                onTasksClick = { currentScreen = "employee_tasks" },
                                onReviewsClick = { currentScreen = "employee_reviews" },
                                onLogoutClick = {
                                    auth.signOut()
                                    currentScreen = "role_selection"
                                },
                                onEditProfileClick = {
                                    currentScreen = "edit_profile" // Reuse or create separate employee edit if needed
                                },
                                onAccountSettingsClick = {
                                    currentScreen = "account_settings"
                                },
                                onPrivacyPolicyClick = {
                                    currentScreen = "privacy_policy"
                                },
                                onHelpSupportClick = {
                                    currentScreen = "help_support"
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun signIn(email: String, password: String, onResult: (Boolean) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
            return
        }
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    Toast.makeText(this, "Authentication Success: ${user?.email}", Toast.LENGTH_SHORT).show()
                    onResult(true)
                } else {
                    Toast.makeText(this, "Authentication Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    onResult(false)
                }
            }
    }

    private fun createAccount(email: String, password: String, onResult: (Boolean) -> Unit) {
         if (email.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
             onResult(false)
            return
        }
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    Toast.makeText(this, "Account Created: ${user?.email}", Toast.LENGTH_SHORT).show()
                    onResult(true)
                } else {
                    Toast.makeText(this, "Creation Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                     onResult(false)
                }
            }
    }
}