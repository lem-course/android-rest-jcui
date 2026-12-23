package ep.rest

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch


class MainActivityViewModel : ViewModel() {
    val books = mutableStateOf(emptyList<Book>())

    val isRefreshing = mutableStateOf(false)
    fun getAll() {
        viewModelScope.launch {
            try {
                isRefreshing.value = true
                books.value = BookService.instance.getAll()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isRefreshing.value = false
            }
        }
    }
}
