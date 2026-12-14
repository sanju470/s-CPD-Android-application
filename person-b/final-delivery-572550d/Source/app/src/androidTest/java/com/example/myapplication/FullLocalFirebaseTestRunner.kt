package com.example.myapplication

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.functions.FirebaseFunctions

/** All three SDKs are redirected before FirebaseInitProvider; never uses live accounts. */
class FullLocalFirebaseTestRunner : AndroidJUnitRunner() {
    override fun newApplication(cl: ClassLoader, className: String, context: Context): Application {
        val application = super.newApplication(cl, LocalFirestoreTestApplication::class.java.name, context)
        check(FirebaseApp.getApps(application).none { it.name == FirebaseApp.DEFAULT_APP_NAME })
        val app = FirebaseApp.initializeApp(application, FirebaseOptions.Builder()
            .setProjectId("demo-sqa-full")
            .setApplicationId("1:000000000000:android:0000000000000000")
            // SDK validates the shape even for localhost; this is a dummy, not a credential.
            .setApiKey("A" + "0".repeat(38))
            .build())
        app.isDataCollectionDefaultEnabled = false
        FirebaseAuth.getInstance(app).useEmulator("127.0.0.1", 9099)
        val db = FirebaseFirestore.getInstance(app)
        db.firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build()).build()
        db.useEmulator("127.0.0.1", 8085)
        FirebaseFunctions.getInstance(app, "us-central1").useEmulator("127.0.0.1", 5001)
        check(app.options.projectId == "demo-sqa-full")
        check(db.firestoreSettings.host == "127.0.0.1:8085" && !db.firestoreSettings.isSslEnabled)
        return application
    }
}
