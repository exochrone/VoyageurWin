package com.jb.voyageur.core.domain.usecase

interface ExportVoyageurPdfUseCase {
    suspend operator fun invoke(voyageurId: Long): ByteArray?
}
