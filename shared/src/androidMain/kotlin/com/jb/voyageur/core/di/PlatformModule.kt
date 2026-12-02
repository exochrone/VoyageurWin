package com.jb.voyageur.core.di

import com.jb.voyageur.core.domain.usecase.AndroidExportVoyageurPdfUseCase
import com.jb.voyageur.core.domain.usecase.ExportVoyageurPdfUseCase
import org.koin.dsl.module

actual val platformModule = module {
    single<ExportVoyageurPdfUseCase> { AndroidExportVoyageurPdfUseCase(get(), get()) }
}
