package sn.dev.listesn.ui.liste

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import sn.dev.listesn.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeScreen(
    onUserClick: (Int) -> Unit,
    viewModel: ListeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("ListeSN") })
        }
    ) { padding ->
        when (val state = uiState) {
            is ListeUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ListeUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("Erreur : ${state.message}", color = MaterialTheme.colorScheme.error)
                }
            }
            is ListeUiState.Success -> {
                LazyColumn(contentPadding = padding) {
                    items(items = state.users, key = { it.id }) { user ->
                        UserItem(user = user, onClick = { onUserClick(user.id) })
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun UserItem(user: User, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable { onClick() },
        headlineContent = { Text("${user.firstname} ${user.lastname}") },
        supportingContent = { Text(user.email) },
        trailingContent = { Text(user.phone, style = MaterialTheme.typography.bodySmall) },
        leadingContent = {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    )
}
