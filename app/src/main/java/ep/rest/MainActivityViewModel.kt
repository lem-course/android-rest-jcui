package ep.rest

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch


class MainActivityViewModel : ViewModel() {
    val books: MutableState<List<Book>> = mutableStateOf(emptyList())

    fun getAll() {
        viewModelScope.launch {
            try {
                books.value = BookService.instance.getAll()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
