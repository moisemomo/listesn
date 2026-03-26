package sn.dev.listesn.ui.liste


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import sn.dev.listesn.data.model.User
import sn.dev.listesn.data.repository.UsersRepository
import javax.inject.Inject

sealed class ListeUiState {
    object Loading : ListeUiState()
    data class Success(val users: List<User>) : ListeUiState()
    data class Error(val message: String) : ListeUiState()
}

@HiltViewModel
class ListeViewModel @Inject constructor(
    private val repository: UsersRepository,
) : ViewModel() {

    val uiState: StateFlow<ListeUiState> = repository.users
        .map { users ->
            if (users.isEmpty()) ListeUiState.Loading
            else ListeUiState.Success(users)
        }
        .catch { emit(ListeUiState.Error(it.message ?: "Erreur inconnue")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ListeUiState.Loading,
        )

    init {
        sync()
    }

    fun sync() {
        viewModelScope.launch {
            try {
                repository.sync()
            } catch (e: Exception) {
                // Room émettra l'erreur via le Flow si nécessaire
            }
        }
    }
}