# Add project specific ProGuard rules here.
-keepattributes Signature
-keepattributes *Annotation*
-keep class kotlin.Metadata { *; }
-keep class com.example.tvmazeapp.data.remote.dto.** { *; }
-keep class com.example.tvmazeapp.domain.model.** { *; }
