# Add project specific ProGuard rules here.
# Keep Hilt generated classes.
-keep class dagger.hilt.** { *; }
-keep class androidx.hilt.** { *; }
-keep class com.indpro.calendarapp.** { *; }
-dontwarn javax.annotation.**
-dontwarn dagger.hilt.internal.**
