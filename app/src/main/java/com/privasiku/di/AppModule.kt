package com.privasiku.di

import com.privasiku.core.engine.BreachCheckerEngine
import com.privasiku.core.engine.DeviceHardeningInspector
import com.privasiku.core.engine.PdpImpactTracker
import com.privasiku.core.engine.PermissionRiskEngine
import com.privasiku.data.local.PrivasiKuDatabase
import com.privasiku.data.repository.PdpLiteracyRepositoryImpl
import com.privasiku.data.repository.SecurityAuditRepositoryImpl
import com.privasiku.domain.repository.PdpLiteracyRepository
import com.privasiku.domain.repository.SecurityAuditRepository
import com.privasiku.presentation.breach.DataBreachViewModel
import com.privasiku.presentation.dashboard.DashboardViewModel
import com.privasiku.presentation.hardening.DeviceHardeningViewModel
import com.privasiku.presentation.permissions.PermissionAuditViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // Core Security & Cryptographic Engines
    single { PermissionRiskEngine(androidContext()) }
    single { BreachCheckerEngine() }
    single { DeviceHardeningInspector(androidContext()) }
    single { PdpImpactTracker() }

    // Encrypted SQLCipher Local Database & DAOs
    single { PrivasiKuDatabase.getInstance(androidContext()) }
    single { get<PrivasiKuDatabase>().auditHistoryDao() }
    single { get<PrivasiKuDatabase>().pdpQuizResultDao() }

    // Repositories
    single<SecurityAuditRepository> {
        SecurityAuditRepositoryImpl(
            permissionRiskEngine = get(),
            hardeningInspector = get(),
            breachCheckerEngine = get(),
            auditHistoryDao = get()
        )
    }

    single<PdpLiteracyRepository> {
        PdpLiteracyRepositoryImpl(
            pdpImpactTracker = get(),
            pdpQuizResultDao = get()
        )
    }

    // Presentation ViewModels
    viewModel { DashboardViewModel(securityRepository = get(), pdpRepository = get()) }
    viewModel { PermissionAuditViewModel(securityRepository = get(), permissionRiskEngine = get()) }
    viewModel { DataBreachViewModel(securityRepository = get(), breachEngine = get()) }
    viewModel { DeviceHardeningViewModel(securityRepository = get(), pdpRepository = get(), hardeningInspector = get()) }
}
