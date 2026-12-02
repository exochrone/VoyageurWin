package com.jb.voyageur.core.di

import com.jb.voyageur.core.domain.usecase.ExportVoyageurPdfUseCase
import com.jb.voyageur.core.domain.usecase.JvmExportVoyageurPdfUseCase
import org.koin.dsl.module

actual val platformModule = module {
    single<ExportVoyageurPdfUseCase> { JvmExportVoyageurPdfUseCase(get()) }
}
