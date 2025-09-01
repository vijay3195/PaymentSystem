package com.example.paymentsystem.di


import com.example.paymentsystem.data.FakePaymentsRepository
import com.example.paymentsystem.domain.repository.PaymentsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun providePaymentsRepository(): PaymentsRepository = FakePaymentsRepository()
}
