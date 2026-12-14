package com.ooredoo_robot_app.data.remote.http.di.feedback

import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.repository_impl.feedback.FeedbackRepositoryImpl
import com.ooredoo_robot_app.domain.remote.http.repository.feedback.FeedbackRepository
import com.ooredoo_robot_app.domain.remote.http.usecase.feedback.SubmitFeedbackUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object FeedbackModule {
    @Provides
    fun provideFeedbackRepository(
        ooredooApi: OoredooApi
    ): FeedbackRepository = FeedbackRepositoryImpl(ooredooApi)

    @Provides
    fun provideSubmitFeedbackUseCase(repository: FeedbackRepository) = SubmitFeedbackUseCase(repository)
}
