# Consumer ProGuard rules for GitHub Trending App
# These rules will be applied to consumers of this library

# Keep public API classes
-keep public class com.example.githubtrending.** {
    public protected *;
}

# Keep data model classes
-keep class com.example.githubtrending.data.model.** { *; }

# Keep Hilt generated classes
-keep class **_HiltModules { *; }
-keep class **_HiltComponents { *; }
-keep class **_Factory { *; }
-keep class **_MembersInjector { *; }