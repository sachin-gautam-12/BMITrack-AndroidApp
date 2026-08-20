# Firebase / Firestore model classes keep rules
-keepclassmembers class com.ivinnovations.bmitrack.data.remote.dto.** {
    <init>(...);
    <fields>;
}
-keep class com.google.firebase.** { *; }
