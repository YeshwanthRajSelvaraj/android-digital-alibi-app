package com.digitalalibi.chronologer

import android.app.Application
import com.digitalalibi.chronologer.data.local.DigitalAlibiDatabase
import com.digitalalibi.chronologer.data.repository.ForensicRepository

class DigitalAlibiApp : Application() {

    lateinit var repository: ForensicRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = DigitalAlibiDatabase.getInstance(this)
        repository = ForensicRepository(this, database)
    }
}
