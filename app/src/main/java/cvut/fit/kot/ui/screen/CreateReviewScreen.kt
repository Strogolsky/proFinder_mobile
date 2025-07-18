package cvut.fit.kot.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import cvut.fit.kot.ui.components.BackButton
import cvut.fit.kot.ui.components.CenterError
import cvut.fit.kot.ui.components.CenterProgress
import cvut.fit.kot.ui.viewModel.CreateReviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReviewScreen(
    rootNav: NavHostController,
    vm: CreateReviewViewModel = hiltViewModel()
) {
    val st by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New review") },
                navigationIcon = { BackButton(navController = rootNav) },
                actions = {
                    TextButton(
                        enabled = !st.saving,
                        onClick = { vm.save { rootNav.popBackStack() } }
                    ) { Text("Save") }
                }
            )
        }
    ) { pad ->
        when {
            st.saving  -> CenterProgress(pad)
            st.error != null -> CenterError(pad, st.error!!)
            else -> ReviewForm(
                modifier = Modifier
                    .padding(pad)
                    .padding(24.dp),
                rating = st.rating,
                comment = st.comment,
                setRating = vm::setRating,
                setComment = vm::setComment
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewForm(
    modifier: Modifier = Modifier,
    rating: Int,
    comment: String,
    setRating: (Int) -> Unit,
    setComment: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier
    ) {
        var expanded by remember { mutableStateOf(false) }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                readOnly = true,
                value = rating.toString(),
                onValueChange = { },
                label = { Text("Rating") },
                trailingIcon = {
                    Icon(
                        Icons.Filled.ArrowDropDown,
                        contentDescription = "Open ratings"
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                (1..5).forEach { r ->
                    DropdownMenuItem(
                        text = { Text(r.toString()) },
                        onClick = {
                            setRating(r)
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = comment,
            onValueChange = setComment,
            label = { Text("Comment") },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            maxLines = 6
        )
    }
}
