package com.example.myapplication

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings

/**
 * Opt-in runner for the two local-only suites. Initialise the demo default BEFORE
 * FirebaseInitProvider runs. Never delete a live FirebaseApp: asynchronous Firebase
 * Installations tasks may still hold it, even before any test body starts.
 */
class LocalFirestoreTestRunner : AndroidJUnitRunner() {
    override fun newApplication(cl: ClassLoader, className: String, context: Context): Application {
        val application = super.newApplication(cl, LocalFirestoreTestApplication::class.java.name, context)
        check(FirebaseApp.getApps(application).none { it.name == FirebaseApp.DEFAULT_APP_NAME }) {
            "Local runner must initialise demo Firebase before the default app exists."
        }
        val app = FirebaseApp.initializeApp(application, FirebaseOptions.Builder()
            .setProjectId("demo-sqa-local")
            .setApplicationId("1:000000000000:android:sqalocal")
            .setApiKey("local-demo-not-a-real-key")
            .build())
        app.isDataCollectionDefaultEnabled = false
        val db = FirebaseFirestore.getInstance(app)
        db.firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
            .build()
        db.useEmulator("127.0.0.1", 8085)
        check(app.options.projectId == "demo-sqa-local")
        check(db.firestoreSettings.host == "127.0.0.1:8085" && !db.firestoreSettings.isSslEnabled)
        return application
    }
}

/**
 * LoadedApk has not published its Application when newApplication returns. Firebase's
 * eager App Check components need a real Application context at this earlier point.
 */
class LocalFirestoreTestApplication : Application() {
    override fun getApplicationContext(): Context = this
}
