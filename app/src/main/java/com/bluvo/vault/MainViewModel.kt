package com.bluvo.vault

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bluvo.vault.data.Prefs
import com.bluvo.vault.data.VaultRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    val prefs = Prefs(app)
    val repo = VaultRepository(app)

    private val _screen = MutableStateFlow(Screen.SPLASH)
    val screen = _screen.asStateFlow()

    private val _items = MutableStateFlow<List<VaultItem>>(emptyList())
    val items = _items.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _selected = MutableStateFlow<VaultItem?>(null)
    val selected = _selected.asStateFlow()

    fun go(s: Screen) { _screen.value = s }

    fun refresh() {
        viewModelScope.launch {
            _loading.value = true
            _items.value = repo.listItems()
            _loading.value = false
        }
    }

    fun import(uri: Uri) {
        viewModelScope.launch {
            _loading.value = true
            repo.importFromUri(uri)
            _items.value = repo.listItems()
            _loading.value = false
        }
    }

    fun restore(item: VaultItem) {
        viewModelScope.launch {
            repo.restoreItem(item)
            _items.value = repo.listItems()
        }
    }

    fun delete(item: VaultItem) {
        viewModelScope.launch {
            repo.deleteItem(item)
            _items.value = repo.listItems()
        }
    }

    fun select(item: VaultItem?) { _selected.value = item }
}
