package cvut.fit.kot.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import cvut.fit.kot.ui.components.BackButton
import cvut.fit.kot.ui.viewModel.ReviewListViewModel
import cvut.fit.kot.ui.viewModel.ReviewUiModel
import cvut.fit.kot.util.OnResume

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewListScreen(
    rootNav: NavHostController,
    vm: ReviewListViewModel = hiltViewModel()
) {
    val uiState by vm.state.collectAsState()
    OnResume { vm.load() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Reviews") },
                navigationIcon = { BackButton(navController = rootNav) },
                actions = {
                    IconButton(onClick = { rootNav.navigate("review/new/${vm.specialistId}") }) {
                        Icon(Icons.Default.Add, contentDescription = "Add review")
                    }
                }
            )
        }
    ) { inner ->
        Box(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
        ) {
            when (uiState) {
                ReviewListViewModel.UiState.Loading ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                is ReviewListViewModel.UiState.Error ->
                    Text(
                        "Error: ${(uiState as ReviewListViewModel.UiState.Error).throwable.localizedMessage}",
                        modifier = Modifier.align(Alignment.Center)
                    )

                is ReviewListViewModel.UiState.Success -> {
                    val data = (uiState as ReviewListViewModel.UiState.Success).data
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(data) { review -> ReviewCard(review) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(review: ReviewUiModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(review.authorName, style = MaterialTheme.typography.titleMedium)
                    Text("Rating: ${review.rating}", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(review.comment, style = MaterialTheme.typography.bodyMedium)
        }
    }
}


