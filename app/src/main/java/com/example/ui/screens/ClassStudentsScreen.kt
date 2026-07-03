package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.VanFeeViewModel
import com.example.ui.SortOption
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassStudentsScreen(
    className: String,
    viewModel: VanFeeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToFamilyDetail: (Int) -> Unit,
    onNavigateToRecordPayment: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    
    val currentMonthString = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Calendar.getInstance().time) }
    
    val classStudents = remember(uiState.families, sortOption) {
        val list = uiState.families.filter { it.family.standard == className }
        when (sortOption) {
            SortOption.NAME -> list.sortedBy { it.family.studentName }
            SortOption.FEE_STATUS -> list.sortedWith(compareBy({ it.isPaidThisMonth }, { it.family.studentName }))
            else -> list.sortedBy { it.family.studentName }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(className) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    var sortMenuExpanded by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { sortMenuExpanded = true }) {
                            Icon(Icons.Default.Sort, contentDescription = "Sort")
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("By Name") },
                                onClick = { viewModel.sortOption.value = SortOption.NAME; sortMenuExpanded = false },
                                leadingIcon = { if (sortOption == SortOption.NAME) Icon(Icons.Default.Check, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("By Fee Status") },
                                onClick = { viewModel.sortOption.value = SortOption.FEE_STATUS; sortMenuExpanded = false },
                                leadingIcon = { if (sortOption == SortOption.FEE_STATUS) Icon(Icons.Default.Check, null) }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(classStudents, key = { it.family.id }) { item ->
                StudentListItem(item, onNavigateToFamilyDetail, viewModel, currentMonthString)
            }
        }
    }
}
