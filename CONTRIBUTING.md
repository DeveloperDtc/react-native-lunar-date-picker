# Contributing to @datacomvn/lunar-date-picker

Thank you for your interest in contributing to the lunar date picker library! This document provides guidelines and information for contributors.

## 🤝 Code of Conduct

This project and everyone participating in it is governed by our [Code of Conduct](CODE_OF_CONDUCT.md). By participating, you are expected to uphold this code.

## 🚀 Getting Started

### Prerequisites

- Node.js 18 or higher
- Yarn 3.6.1 or higher
- React Native development environment (iOS/Android)
- Git

### Development Setup

1. **Fork and Clone**
   ```bash
   git clone https://github.com/YOUR_USERNAME/react-native-lunar-date-picker.git
   cd react-native-lunar-date-picker
   ```

2. **Install Dependencies**
   ```bash
   yarn install
   ```

3. **Generate Native Code**
   ```bash
   yarn nitrogen
   ```

4. **Build the Library**
   ```bash
   yarn prepare
   ```

5. **Run Example App**
   ```bash
   # iOS
   yarn example ios
   
   # Android
   yarn example android
   ```

## 📝 Development Workflow

### Project Structure

```
├── src/                    # TypeScript source code
├── android/               # Android native implementation
├── ios/                   # iOS native implementation  
├── nitrogen/              # Nitro module specifications
├── example/               # Example React Native app
├── lib/                   # Built output (generated)
└── docs/                  # Documentation
```

### Key Technologies

- **Nitro Modules**: For native performance and cross-platform consistency
- **TypeScript**: For type safety and better developer experience
- **Kotlin**: For Android native implementation
- **Swift**: For iOS native implementation
- **React Native Builder Bob**: For library building and packaging

### Development Commands

```bash
# Development
yarn typecheck          # Type checking
yarn lint               # Linting
yarn test               # Run tests
yarn nitrogen           # Generate native code
yarn prepare            # Build library

# Example app
yarn example ios        # Run on iOS
yarn example android    # Run on Android

# Maintenance
yarn clean              # Clean build outputs
```

## 🐛 Reporting Issues

### Before Submitting an Issue

1. **Search existing issues** to avoid duplicates
2. **Test with the latest version** of the library
3. **Reproduce the issue** in the example app if possible
4. **Check platform-specific issues** (iOS vs Android)

### Issue Template

When creating an issue, please include:

- **Environment information** (React Native version, platform, device)
- **Library version** you're using
- **Clear description** of the expected vs actual behavior
- **Minimal reproduction steps** or code example
- **Screenshots or videos** if applicable
- **Relevant logs or error messages**

## 💻 Contributing Code

### Branching Strategy

- `main`: Stable release branch
- `develop`: Development branch for next release
- `feature/[feature-name]`: Feature development
- `fix/[bug-description]`: Bug fixes
- `docs/[documentation-topic]`: Documentation updates

### Pull Request Process

1. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make your changes**
   - Follow the coding standards below
   - Add/update tests as needed
   - Update documentation if necessary

3. **Test your changes**
   ```bash
   yarn typecheck
   yarn lint
   yarn test
   yarn example ios
   yarn example android
   ```

4. **Commit your changes**
   - Use [Conventional Commits](https://conventionalcommits.org/) format
   - Examples:
     ```
     feat: add lazy loading support for price data
     fix: resolve timezone handling in Android date picker
     docs: update README with new API examples
     ```

5. **Push and create PR**
   ```bash
   git push origin feature/your-feature-name
   ```
   Then create a Pull Request on GitHub

### Code Style Guidelines

#### TypeScript/JavaScript

- Use TypeScript for type safety
- Follow ESLint configuration
- Use meaningful variable and function names
- Add JSDoc comments for public APIs
- Prefer functional programming patterns

```typescript
/**
 * Converts a date string to a Date object using the configured timezone
 * @param dateString - Date in DD/MM/YYYY format
 * @param timeZone - Timezone for conversion
 * @returns Date object or null if parsing fails
 */
function dateFromString(dateString: string, timeZone: TimeZone): Date | null {
  // Implementation
}
```

#### Kotlin (Android)

- Follow Kotlin coding conventions
- Use meaningful class and method names
- Add KDoc comments for public APIs
- Prefer data classes for models
- Use proper null safety

```kotlin
/**
 * Converts a date string to a Date object using the specified timezone
 * @param dateString Date string in DD/MM/YYYY format
 * @param timeZone Optional timezone, defaults to system timezone
 * @return Date object or null if parsing fails
 */
fun dateFromString(dateString: String, timeZone: TimeZone = TimeZone.getDefault()): Date? {
    // Implementation
}
```

#### Swift (iOS)

- Follow Swift naming conventions
- Use meaningful property and method names
- Add documentation comments
- Prefer value types over reference types
- Use proper optionals

```swift
/**
 * Converts a date string to a Date object using the specified timezone
 * - Parameter dateString: Date string in DD/MM/YYYY format
 * - Parameter timeZone: Optional timezone, defaults to current timezone
 * - Returns: Date object or nil if parsing fails
 */
func dateFromString(_ dateString: String, timeZone: TimeZone? = nil) -> Date? {
    // Implementation
}
```

## 🧪 Testing

### Test Categories

1. **Unit Tests**: Test individual functions and components
2. **Integration Tests**: Test feature workflows
3. **Platform Tests**: Test iOS and Android implementations
4. **Example App Tests**: Test real-world usage

### Adding Tests

- Add unit tests for new utility functions
- Add integration tests for new features
- Test both iOS and Android platforms
- Update example app to demonstrate new features

### Running Tests

```bash
# Run all tests
yarn test

# Run tests in watch mode
yarn test --watch

# Run tests with coverage
yarn test --coverage
```

## 📚 Documentation

### Types of Documentation

1. **API Documentation**: In-code JSDoc/KDoc comments
2. **User Guide**: README.md with examples
3. **Developer Guide**: This CONTRIBUTING.md
4. **Change Log**: CHANGELOG.md with version history

### Documentation Standards

- Keep README.md up to date with new features
- Add examples for new APIs
- Update CHANGELOG.md with all changes
- Include TypeScript type definitions
- Add comments for complex logic

## 🔄 Release Process

### Version Types

- **Patch** (0.0.x): Bug fixes and minor improvements
- **Minor** (0.x.0): New features, backward compatible
- **Major** (x.0.0): Breaking changes

### Release Checklist

1. Update CHANGELOG.md
2. Run full test suite
3. Test example app on both platforms
4. Update version in package.json
5. Create and test build
6. Publish to npm
7. Create GitHub release
8. Update documentation

See [PUBLISHING.md](PUBLISHING.md) for detailed release instructions.

## 🎯 Feature Development Guidelines

### Before Starting a New Feature

1. **Discuss the feature** in an issue first
2. **Check existing PRs** to avoid duplicate work
3. **Consider platform differences** between iOS and Android
4. **Plan for backward compatibility**

### Architecture Considerations

- **Cross-platform consistency**: Ensure identical behavior on iOS and Android
- **Performance**: Consider impact on rendering and memory usage
- **API design**: Keep APIs simple and intuitive
- **Timezone awareness**: All date operations should respect configured timezone
- **Native performance**: Leverage Nitro Modules for optimal performance

### Common Development Tasks

#### Adding a New API Method

1. Define TypeScript interface in `src/type.ts`
2. Add method to `src/LunarDatePicker.nitro.ts`
3. Implement in Android (`android/src/main/java/...`)
4. Implement in iOS (`ios/...`)
5. Run `yarn nitrogen` to generate bindings
6. Add example usage to example app
7. Update documentation

#### Modifying Date Handling

1. Ensure timezone awareness in all implementations
2. Test with different timezone configurations
3. Verify lunar calendar calculations remain accurate
4. Test edge cases (DST transitions, leap years)

## 🏆 Recognition

Contributors will be recognized in:

- README.md contributors section
- Release notes for significant contributions
- GitHub contributor graphs

## 📞 Getting Help

- **GitHub Issues**: For bugs and feature requests
- **GitHub Discussions**: For questions and community support
- **Email**: duongnv.datacom@gmail.com for urgent issues

## 📄 License

By contributing, you agree that your contributions will be licensed under the MIT License.

---

Thank you for contributing to make this library better! 🚀
