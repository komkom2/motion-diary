<img src="https://github.com/user-attachments/assets/db646dcb-e658-4c0b-877e-1567d3654135" width="200" />
<img src="https://github.com/user-attachments/assets/e8664297-5dfa-4cc5-9f59-c87eb39ae315" width="200" />
<img src="https://github.com/user-attachments/assets/7922fb52-7694-4c62-8f9d-0a903c99507b" width="200" />
<img src="https://github.com/user-attachments/assets/559db850-9724-4377-9efa-481e6a171b8b" width="200" />
<img src="https://github.com/user-attachments/assets/02f57b57-3f59-41dc-b479-545e1d40b33a" width="200" />
<img src="https://github.com/user-attachments/assets/87a4721b-40fa-4168-ae36-68888522ef80" width="200" />
<img src="https://github.com/user-attachments/assets/1d03ceff-8908-47f4-bb44-a879d2881af3" width="200" />
<img src="https://github.com/user-attachments/assets/d5dd2c10-8d61-4e7c-b018-073d2d658f9a" width="200" />

# MotionDialy

MotionDialy は、日々の出来事や気分をシンプルに記録できるアプリです。  
チャット形式で日記を残すことができ、カレンダーにその日の感情を色で残すことができます。

「気軽に一言から続けられる日記」をコンセプトに、  
・チャットUI  
・カレンダー表示  
・感情カラー記録  
を組み合わせたアプリになっています。

<br>
<br>
<br>

## Features

### チャット形式の日記
- その日の出来事をチャット形式でつぶやいて記録
- メッセージは時系列で保存
- メッセージの追加・編集・削除が可能

### カレンダー表示
- 月ごとのカレンダー表示（初回起動前月〜現在月の１年後までを表示可能）
- 各日の感情カラーを表示
- 日付をタップするとその日のチャット履歴をボトムシートで表示

### 感情カラー記録
- 日ごとに気分を色で記録
- カレンダーから一目で振り返り可能

### 検索機能
- 日記本文からキーワード検索
- 該当する日付を一覧表示
- 検索結果から該当日のチャットへ移動

### テーマカスタマイズ
- ダークモード(背景黒) / ライトモード(背景白)
- メインカラー変更

### 言語設定
- 日本語 / 英語

<br>
<br>

## Screens

- CalendarScreen（カレンダー画面）
- ChatScreen（チャット日記画面）
- SettingsScreen（設定画面）
- ColorChangeScreen（テーマカラー変更）
- SearchModal（検索画面）

<br>
<br>


## Architecture

このアプリは **MVVM + Repository パターン** を採用しています。

UIとデータ層を分離することで、保守性と拡張性を高めています。
```
UI (Jetpack Compose)
↓
ViewModel
↓
Repository
↓
DAO (Room)
↓
Database
```

<br>
<br>

## Tech Stack

### UI
- Jetpack Compose
- Material3

### Architecture
- MVVM
- Repository Pattern

### Data
- Room Database
- DataStore (Preferences)

### Navigation
- Navigation Compose

### Async
- Kotlin Coroutines
- Flow

<br>
<br>

## Project Structure

```
data
├ database
│   ├ AppDatabase
│   ├ DiaryMessageDao
│   └ DayEmotionDao
│
├ entity
│   ├ DiaryMessage
│   └ DayEmotion
│
└ repository
├ DiaryRepository
└ SettingsRepository

ui
├ calendar
│   ├ CalendarScreen
│   └ CalendarViewModel
│
├ chat
│   ├ ChatScreen
│   ├ ChatViewModel
│   └ PastChatContent
│
├ settings
│   ├ SettingsScreen
│   ├ SettingsViewModel
│   └ ColorChangeScreen
│
└ components
├ BottomNavBar
└ SearchModal

util
├ DateUtils
└ AppLanguage

theme
├ Color
├ Theme
└ Type
```

<br>
<br>

## Database Schema

### diary_messages

日記メッセージを保存するテーブル
```
id           Long   (Primary Key)
date         Int    (YYYYMMDD)
text         String
timestamp    Long
sortOrder    Int
```
### day_emotions

日ごとの感情カラー

date         Int    (Primary Key)
colorInt     Int

<br>
<br>

## How Date Is Stored

日付は `YYYYMMDD` の Int 形式で管理しています。
```
例:20250228
```
この形式にすることで

- SQLiteで扱いやすい
- ソートが簡単
- パフォーマンスが良い

という利点があります。

<br>
<br>

## Search

検索機能では、日記本文を対象に部分一致検索を行います。
```
SELECT * FROM diary_messages
WHERE text LIKE ‘%keyword%’
```
<br>
<br>

## Future Improvements

- 過去記録の編集・削除機能追加
- 言語追加（韓国語）
- 画像添付機能追加
- ウィジェット対応
- 検索機能拡張（結果蘭に該当文言を一部表示）
- メインカラーのカラーピッカー導入（有料機能想定）
