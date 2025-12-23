package com.fordflow.di

import com.fordflow.data.repository.CommuteRepositoryImpl
import com.fordflow.data.repository.MaintenanceRepositoryImpl
import com.fordflow.data.repository.VehicleRepositoryImpl
import com.fordflow.domain.repository.CommuteRepository
import com.fordflow.domain.repository.MaintenanceRepository
import com.fordflow.domain.repository.VehicleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    
    @Binds
    @Singleton
    abstract fun bindVehicleRepository(
        impl: VehicleRepositoryImpl
    ): VehicleRepository
    
    @Binds
    @Singleton
    abstract fun bindCommuteRepository(
        impl: CommuteRepositoryImpl
    ): CommuteRepository
    
    @Binds
    @Singleton
    abstract fun bindMaintenanceRepository(
        impl: MaintenanceRepositoryImpl
    ): MaintenanceRepository
}
