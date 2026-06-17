package com.raponisoftware.canidrive



import android.app.Application
import com.raponisoftware.canidrive.data.db.AppDatabase

class CanIDriveApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
}