package com.orihon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.orihon.app.billing.BillingController
import com.orihon.app.platform.ReminderScheduler
import com.orihon.app.ui.OrihonApp

class MainActivity : ComponentActivity() {
    private lateinit var billing: BillingController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as OrihonApplication).repository
        billing = BillingController(this) { repository.refreshOwnership() }
        billing.connect()
        setContent { OrihonApp(repository, billing) }
    }

    override fun onResume() {
        super.onResume()
        if (::billing.isInitialized) billing.refresh()
        ReminderScheduler(this).reschedule()
    }

    override fun onDestroy() {
        if (::billing.isInitialized) billing.close()
        super.onDestroy()
    }
}
