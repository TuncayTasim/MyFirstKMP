package com.example.myfirstkmp.di

import com.example.myfirstkmp.notifications.AndroidNotificationScheduler
import com.example.myfirstkmp.services.notifications.NotificationScheduler
import org.koin.core.module.Module
import org.koin.dsl.module
import android.content.Context

actual val platformModule: Module = module {
    single<NotificationScheduler> { AndroidNotificationScheduler(get<Context>()) }
}
