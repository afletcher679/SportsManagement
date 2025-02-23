package org.sports_management.dep_inject

import org.koin.core.module.Module

fun appModule() = listOf (
    commonModule,
    platformModule,
    getViewModelModule()
)