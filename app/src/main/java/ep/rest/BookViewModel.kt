package ep.rest

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class BookViewModel : ViewModel() {
    // Hrani vsebino obrazca
    val book = mutableStateOf(Book())

    // zaradi validacije hranimo ceno in leto posebej
    val inputPrice = mutableStateOf("")
    val inputYear = mutableStateOf("")

    fun onTitleChange(newTitle: String) {
        book.value = book.value.copy(title = newTitle)
    }

    fun onAuthorChange(newAuthor: String) {
        book.value = book.value.copy(author = newAuthor)
    }

    fun onPriceChange(newPrice: String) {
        inputPrice.value = newPrice
    }

    fun onYearChange(newYear: String) {
        inputYear.value = newYear
    }

    fun onDescriptionChange(newDescription: String) {
        book.value = book.value.copy(description = newDescription)
    }

    val addResult = MutableStateFlow<Result<Int>?>(null)

    val editResult = MutableStateFlow<Result<Int>?>(null)

    val deleteResult = MutableStateFlow<Result<Unit>?>(null)

    fun insert() {
        viewModelScope.launch {
            try {
                // nastavi ceno in leto
                book.value = book.value.copy(price = inputPrice.value.toDoubleOrNull() ?: 0.0)
                book.value = book.value.copy(
                    year = inputYear.value.toIntOrNull() ?: Calendar.getInstance()
                        .get(Calendar.YEAR)
                )

                // Pošlji zahtevo
                val response = BookService.instance.insert(
                    book.value.author,
                    book.value.title,
                    book.value.price,
                    book.value.year,
                    book.value.description
                )

                // Vnos uspel, sporočimo URL novega vira
                if (response.isSuccessful && response.headers().get("Location") != null) {

                    val id = response.headers().get("Location")?.split("/".toRegex())
                        ?.dropLastWhile { it.isEmpty() }
                        ?.toTypedArray()?.lastOrNull()?.toIntOrNull()
                    if (id == null) {
                        addResult.value = Result.failure(Exception("Invalid ID"))
                    } else {
                        addResult.value = Result.success(id)
                    }
                } else { // Vnos ni uspel
                    addResult.value = Result.failure(Exception(response.message()))
                }
            } catch (e: CancellationException) {
                throw e;
            } catch (e: Exception) {
                addResult.value = Result.failure(e)
            }
        }
    }

    fun edit() {
        viewModelScope.launch {
            try {
                // nastavi ceno in leto
                book.value = book.value.copy(
                    price = inputPrice.value.toDoubleOrNull() ?: 0.0,
                    year = inputYear.value.toIntOrNull() ?: Calendar.getInstance()
                        .get(Calendar.YEAR)
                )

                // Pošlji zahtevo
                BookService.instance.update(
                    book.value.id,
                    book.value.author,
                    book.value.title,
                    book.value.price,
                    book.value.year,
                    book.value.description
                )

                editResult.value = Result.success(book.value.id)
            } catch (e: CancellationException) {
                throw e;
            } catch (e: Exception) {
                editResult.value = Result.failure(e)
            }
        }
    }

    fun get(id: Int) {
        viewModelScope.launch {
            try {
                book.value = BookService.instance.get(id)
                inputPrice.value = book.value.price.toString()
                inputYear.value = book.value.year.toString()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            try {
                BookService.instance.delete(id)
                deleteResult.value = Result.success(Unit)
            } catch (e: CancellationException) {
                throw e;
            } catch (e: Exception) {
                e.printStackTrace()
                deleteResult.value = Result.failure(e)
            }
        }
    }
}
