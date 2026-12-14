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

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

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
            val ok = repo.importFromUri(uri)
            _items.value = repo.listItems()
            _loading.value = false
            _message.value = if (ok) "✅ تم حفظ الملف في الخزنة" else "❌ فشل الحفظ — قد يكون الملف محمياً"
        }
    }

    fun restore(item: VaultItem) {
        viewModelScope.launch {
            val ok = repo.restoreItem(item)
            _items.value = repo.listItems()
            _message.value = if (ok) "✅ تم الاسترجاع إلى المعرض" else "❌ فشل الاسترجاع"
        }
    }

    fun delete(item: VaultItem) {
        viewModelScope.launch {
            val ok = repo.deleteItem(item)
            _items.value = repo.listItems()
            _message.value = if (ok) "🗑 تم الحذف نهائياً" else "❌ فشل الحذف"
        }
    }

    fun select(item: VaultItem?) { _selected.value = item }
    fun clearMessage() { _message.value = null }
}
