package sn.dev.listesn.ui.detail


import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import sn.dev.listesn.data.model.User
import sn.dev.listesn.data.repository.UsersRepository
import sn.dev.listesn.ui.DetailRoute

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: UsersRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<DetailRoute>()

    val user: StateFlow<User?> = repository.getUserById(route.userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )
}