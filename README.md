# GitHub Trending Android App

An Android application that displays GitHub trending repositories with enhanced reading experience through zread.ai integration.

## Features

- Display daily GitHub trending repositories
- Modern Material Design 3 UI with Jetpack Compose
- Link conversion from GitHub to zread.ai for enhanced reading
- Offline support with local caching
- Pull-to-refresh functionality
- Error handling with user-friendly messages

## Technical Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM + Repository Pattern
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp
- **Local Storage**: Room Database
- **Image Loading**: Coil
- **Async Processing**: Kotlin Coroutines + Flow

## Requirements

- Android 7.0 (API level 24) or higher
- Internet connection for fetching trending repositories

## Project Structure

```
app/
├── src/main/java/com/example/githubtrending/
│   ├── data/           # Data layer (repositories, data sources, models)
│   ├── di/             # Dependency injection modules
│   ├── domain/         # Domain layer (use cases, repositories interfaces)
│   ├── presentation/   # UI layer (activities, composables, view models)
│   ├── ui/theme/       # Theme and styling
│   └── utils/          # Utility classes
├── src/test/           # Unit tests
└── src/androidTest/    # Instrumentation tests
```

## Setup

1. Clone the repository
2. Open the project in Android Studio
3. Sync the project with Gradle files
4. Update the API endpoint in the network configuration
5. Build and run the app

## Configuration

### GitHub API Token (Optional)

To increase API rate limits, you can configure a GitHub Personal Access Token:

#### Method 1: In gradle.properties (Recommended)
```properties
GITHUB_API_TOKEN=your_github_token_here
```

#### Method 2: Environment Variable
```bash
export GITHUB_API_TOKEN=your_github_token_here
```

#### Method 3: Runtime System Property
```bash
./gradlew assembleDebug -DGITHUB_API_TOKEN=your_github_token_here
```

#### Getting a GitHub Token
1. Go to [GitHub Settings > Developer settings > Personal access tokens](https://github.com/settings/tokens)
2. Click "Generate new token"
3. Select appropriate scopes (only `public_repo` is needed)
4. Copy the generated token and configure it in one of the above locations

**Note:** The app works without a token, but you'll have lower rate limits (60 requests/hour vs 5,000 requests/hour).

### Network Security

The app is configured with network security policies that:
- Enforce HTTPS connections
- Trust system certificate authorities
- Block cleartext traffic

### ProGuard

Release builds are configured with ProGuard for:
- Code obfuscation
- Size optimization
- Unused code removal

## Building

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

## Testing

### Unit Tests
```bash
./gradlew test
```

### Instrumentation Tests
```bash
./gradlew connectedAndroidTest
```

## License

This project is part of the GitHub Trending application suite.