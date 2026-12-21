package com.route.ecommercec20.features.commerce.presentation.home.sections_factory

import androidx.compose.runtime.Composable
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.base.Status
import com.route.ecommercec20.features.commerce.domain.enitites.HomeSection

interface HomeSectionsFactory<T : HomeSection> {
    val sectionClass: Class<T>

    @Composable
    fun BuildUI(section: Resources<HomeSection>) {
        val typedData = section.data
            ?.takeIf { sectionClass.isInstance(it) }
            ?.let { sectionClass.cast(it) }

        when (section.status) {
            Status.SUCCESS -> BuildSuccess(typedData)
            Status.ERROR -> BuildError(typedData)
            Status.LOADING, Status.INITIAL -> BuildLoading(typedData)
        }
    }

    @Composable
    fun BuildSuccess(section: T?)

    @Composable
    fun BuildError(section: T?)

    @Composable
    fun BuildLoading(section: T?)
}