package com.codewithdipesh.wifilistener.di

import android.content.Context
import com.codewithdipesh.wifilistener.data.WifiObserver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WifiModule {

    @Provides
    @Singleton
    fun provideWifiObserver(@ApplicationContext context: Context): WifiObserver =
        WifiObserver(context)
}
