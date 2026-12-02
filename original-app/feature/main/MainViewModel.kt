package com.jb.voyageur.feature.main

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jb.voyageur.core.domain.repository.VoyageurRepository
import com.jb.voyageur.core.domain.usecase.ChampDescription
import com.jb.voyageur.core.domain.usecase.ExportVoyageurPdfUseCase
import com.jb.voyageur.core.domain.usecase.ModifierDescriptionUseCase
import com.jb.voyageur.core.domain.usecase.SerializerVoyageurUseCase
import android.content.Context
import android.net.Uri
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MainViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val voyageurRepository: VoyageurRepository,
    private val modifierDescriptionUseCase: ModifierDescriptionUseCase,
    private val exportVoyageurPdfUseCase: ExportVoyageurPdfUseCase,
    private val serializerVoyageurUseCase: SerializerVoyageurUseCase
) : ViewModel() {

    private val voyageurIdFlow: StateFlow<Long> = savedStateHandle.getStateFlow("voyageurId", 0L)
    private val voyageurId: Long get() = voyageurIdFlow.value

    val isVoyageurValide: StateFlow<Boolean?> = voyageurIdFlow.flatMapLatest { id ->
        voyageurRepository.observerVoyageur(id)
    }.map { it != null }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null // null means "not checked yet"
    )

    val voyageurNom: StateFlow<String> = voyageurIdFlow.flatMapLatest { id ->
        voyageurRepository.observerVoyageur(id)
    }
        .filterNotNull()
        .map { it.nom }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ""
        )

    val hautRevant: StateFlow<Boolean> = voyageurIdFlow.flatMapLatest { id ->
        voyageurRepository.observerVoyageur(id)
    }
        .filterNotNull()
        .map { it.hautRevant }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    val isSpellMenuEnabled: StateFlow<Boolean> = voyageurIdFlow.flatMapLatest { id ->
        voyageurRepository.observerVoyageur(id)
    }
        .filterNotNull()
        .map { v -> v.hautRevant }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    private val _pdfExportState = MutableStateFlow<PdfExportState>(PdfExportState.Idle)
    val pdfExportState = _pdfExportState.asStateFlow()

    fun onRename(nouveauNom: String) {
        viewModelScope.launch {
            modifierDescriptionUseCase(voyageurId, ChampDescription.NOM, nouveauNom)
        }
    }

    fun onExportPdf() {
        viewModelScope.launch {
            _pdfExportState.value = PdfExportState.Loading
            val pdfData = exportVoyageurPdfUseCase(voyageurId)
            if (pdfData != null) {
                _pdfExportState.value = PdfExportState.Success(pdfData, voyageurNom.value.ifBlank { "Voyageur" } + ".pdf")
            } else {
                _pdfExportState.value = PdfExportState.Error("Erreur lors de la génération du PDF")
            }
        }
    }

    fun onPdfExportConsumed() {
        _pdfExportState.value = PdfExportState.Idle
    }

    fun onSaveJson(context: Context, uri: Uri) {
        viewModelScope.launch {
            val voyageur = voyageurRepository.charger(voyageurId) ?: return@launch
            val json = serializerVoyageurUseCase(voyageur)
            
            try {
                context.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(json.toByteArray())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

sealed interface PdfExportState {
    data object Idle : PdfExportState
    data object Loading : PdfExportState
    data class Success(val data: ByteArray, val fileName: String) : PdfExportState {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false
            other as Success
            if (!data.contentEquals(other.data)) return false
            if (fileName != other.fileName) return false
            return true
        }
        override fun hashCode(): Int {
            var result = data.contentHashCode()
            result = 31 * result + fileName.hashCode()
            return result
        }
    }
    data class Error(val message: String) : PdfExportState
}
