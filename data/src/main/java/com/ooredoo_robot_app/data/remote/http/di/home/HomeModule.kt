package com.ooredoo_robot_app.data.remote.http.di.home

import android.content.Context
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.repository_impl.home.HomeScreenRepositoryImpl
import com.ooredoo_robot_app.domain.remote.http.repository.home.HomeScreenRepo
import com.ooredoo_robot_app.domain.remote.http.usecase.home.GetHomeCategoriesDataUseCase
import com.ooredoo_robot_app.domain.remote.http.usecase.home.GetHomePromotionsDataUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
@InstallIn(SingletonComponent::class)
object HomeModule {
    @Provides
    fun provideHomeScreenRepo(
        ooredooApi: OoredooApi,
        @ApplicationContext context: Context
    ): HomeScreenRepo = HomeScreenRepositoryImpl(
        ooredooApi,
        context
    )

    @Provides
    fun provideHomePromotionsUseCase(
        repository: HomeScreenRepo
    ): GetHomePromotionsDataUseCase = GetHomePromotionsDataUseCase(repository)

    @Provides
    fun provideHomeCategoriesUseCase(
        repository: HomeScreenRepo
    ): GetHomeCategoriesDataUseCase = GetHomeCategoriesDataUseCase(repository)
}
