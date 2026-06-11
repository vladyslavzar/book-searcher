# Book Searcher

Android book search app that queries the Google Books API.

## Features

- Search by book title or author
- Browse recent searches as tappable chips
- Clear recent search history from the main screen
- Save books to favorites from the detail screen
- Open the favorites list from the overflow menu
- Clear all favorites from the favorites screen

## Authentication / API key

This app does **not** use a user account, OAuth login, or stored password credentials.

An optional Google Books API key can be supplied for quota tracking and higher limits:

- Preferred local storage: `local.properties`
- Property name: `GOOGLE_BOOKS_API_KEY`

Example:

```properties
GOOGLE_BOOKS_API_KEY=AIza...
```

You can also provide the same value via the `GOOGLE_BOOKS_API_KEY` environment variable.

If no key is provided, the app still runs and makes anonymous Google Books requests, but it may hit Google’s shared/default quota more quickly.

If you do provide a fresh key and see `Google Books API is not enabled for this key`, make sure the **Books API** is enabled in the matching Google Cloud project, then wait a few minutes for the change to propagate.

## Build and test

```powershell
.\gradlew.bat testDebugUnitTest
```

```powershell
.\gradlew.bat assembleDebug
```

```powershell
.\gradlew.bat installDebug
```



