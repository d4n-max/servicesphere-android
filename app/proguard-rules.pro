# ServiceSphere release R8 rules.
#
# Room, WorkManager, Firebase, Play Services, RevenueCat, Coil, DataStore and
# Compose ship their own consumer rules. The app uses no reflection-based
# serialization: exports, backups and sync payloads are built by hand with
# org.json and Firestore maps, so data classes do not need keep rules.

# Readable stack traces in Play Console (mapping.txt is bundled in the AAB).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# WorkManager stores worker class names in its own database. Reminders and
# sync work enqueued by an older (non-obfuscated) build must still resolve
# after the upgrade, so worker class names must never be renamed.
# (WorkManager's consumer rules already do this; kept explicit on purpose.)
-keep class com.servicesphere.** extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
