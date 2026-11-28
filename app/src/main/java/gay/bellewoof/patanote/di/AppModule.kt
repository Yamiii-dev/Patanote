package gay.bellewoof.patanote.di

import gay.bellewoof.patanote.ui.activity.main.MainViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val AppModule = module {
    viewModelOf(::MainViewModel)
}