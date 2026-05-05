# 🎬 CineMatch — AI-Powered Movie & TV Recommendation App

[![Android](https://img.shields.io/badge/Android-SDK%2035-3DDC84?logo=android&logoColor=white)](./)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white)](./)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-FFCA28?logo=firebase&logoColor=black)](./)
[![OpenAI](https://img.shields.io/badge/OpenAI-GPT--4-412991?logo=openai&logoColor=white)](./)

An Android app that combines real-time movie/TV data from **three external APIs** with an **AI-powered chat assistant** to deliver personalized recommendations. Users can browse trending content, search by genre, chat with an AI movie advisor, manage a personal watchlist, and discover streaming availability by country.

---

## ✨ Key Features

### 🤖 AI Movie Chat Assistant
Built-in chat interface powered by **OpenAI GPT-4**. Ask in natural language:
- *"What should I watch if I loved Interstellar?"*
- *"Recommend a dark thriller with a twist ending"*
- *"What's a good movie for a Friday night with kids?"*

The AI has access to real movie data context, enabling grounded, specific recommendations rather than generic responses.

### 🎬 Multi-API Movie Discovery
Pulls data from three sources simultaneously:
| API | Purpose |
|-----|---------|
| **TMDB API** | Trending, genre browsing, cast, trailers, streaming providers |
| **OMDB API** | IMDb ratings, Rotten Tomatoes scores, Metacritic |
| **RapidAPI** | Extended metadata and regional data |

### 🌍 Streaming Availability by Country
Integrated with TMDB Watch Providers — see exactly which streaming service has a movie/show in your country (Netflix, HBO Max, Disney+, etc.).

### 📋 Personal Watchlist
- Add/remove movies and series
- Firebase Firestore sync across devices
- Room DB for offline access
- Status tracking

### 🎭 Genre-Based Browsing + Search History
- Browse by genre with TMDB genre filter
- Persistent search history (Room DB)
- Onboarding flow for first-time users

---

## 🏗️ Architecture

```
CineMatch/
├── presentation/          MVVM — Activities + ViewModels
│   ├── main/              Home screen, search, trending
│   ├── detail/            Movie/TV detail + ratings + providers
│   ├── chat/              AI chat with OpenAI GPT-4
│   ├── genre/             Genre filter browsing
│   ├── watchlist/         Personal watchlist (Firebase + Room)
│   ├── onboarding/        First-launch setup
│   └── settings/          User preferences
│
├── network/               API layer (Retrofit + OkHttp)
│   ├── ApiService.java    TMDB endpoints
│   ├── OmdbApiService     OMDB ratings
│   └── ImdbApiService     Extended metadata
│
├── model/                 Data models
│   ├── Movie.java
│   ├── OmdbResponse.java  (IMDb + RT + Metacritic ratings)
│   ├── CountryProviders   Streaming availability per country
│   └── chat/              Chat message models
│
├── repository/            Data access abstraction
└── db/                    Room Database (offline watchlist + search history)
```

**Pattern:** MVVM + Repository + Clean separation of concerns

---

## 🛠️ Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin |
| Architecture | MVVM + Repository Pattern |
| UI | ViewBinding + RecyclerView + Material Design |
| Networking | Retrofit 2 + OkHttp + Gson |
| AI | OpenAI API (GPT-4) |
| Movie Data | TMDB API + OMDB API + RapidAPI |
| Auth | Firebase Authentication |
| Cloud DB | Firebase Firestore (watchlist sync) |
| Local DB | Room (offline cache + search history) |
| Image Loading | Glide |
| Build | Gradle KTS, compileSdk 35, minSdk 24 |

---

## 🚀 Quick Start

```bash
# 1. Clone the repo
git clone https://github.com/BATTLEMETAL/CineMatch.git

# 2. Open in Android Studio Hedgehog or newer

# 3. Add API keys to local.properties:
#    TMDB_API_KEY=your_key_here
#    OPENAI_API_KEY=your_key_here
#    OMDB_API_KEY=your_key_here
#    RAPIDAPI_KEY=your_key_here

# 4. Connect Firebase:
#    - Create project at console.firebase.google.com
#    - Download google-services.json → place in app/
#    - Enable: Authentication + Firestore

# 5. Build and run (device/emulator API 24+)
```

---

## 📋 Roadmap

- [x] TMDB integration (trending, genre, providers)
- [x] OMDB ratings (IMDb, Rotten Tomatoes, Metacritic)
- [x] Firebase Auth + Firestore watchlist sync
- [x] Room DB offline cache
- [x] OpenAI AI chat assistant
- [x] Streaming availability by country
- [ ] Push notifications for new releases on watchlist
- [ ] Trailer playback (YouTube Player API)
- [ ] Social — share watchlist with friends
- [ ] Offline mode — full watchlist available without internet
