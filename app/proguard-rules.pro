# 1. CRITICAL: KEEP GENERICS & KOTLIN METADATA
# This allows Retrofit to read 'suspend fun getAccounts(): List<Account>'
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations

# Keep Kotlin's internal metadata (Required for Coroutines support)
-keep class kotlin.Metadata { *; }

# 2. RETROFIT & API
# Keep the interface and its methods explicitly
-keep interface com.example.mybank.data.remote.** { *; }
-keep class retrofit2.** { *; }

# 3. DATA MODELS
# Keep the classes used in the network response
-keep class com.example.mybank.data.model.** { *; }

# 4. LIBRARIES
-dontwarn okhttp3.**
-dontwarn sun.misc.Unsafe
-keep class com.google.gson.** { *; }
-keep class com.example.mybank.services.MyFirebaseMessagingService { *; }