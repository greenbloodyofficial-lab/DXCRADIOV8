# DXCRADIO

Sri Lankan Sinhala & Buddhist online radio player built natively for Android using Kotlin, Jetpack Compose, Material 3, and Media3 ExoPlayer.

## Features
- **Live Radio Streaming**: Background playback service powered by Media3 ExoPlayer & HLS support with lock screen and notification controls (`RadioPlaybackService`).
- **Stations & Discovery**: Browse Sri Lankan Sinhala & Buddhist stations with Radio Browser API integration (`RadioBrowserApi`) and local Room caching (`HelaWaveDatabase`).
- **Audio Effects & Visualizer**: Equalizer and audio effects (`AudioEffectsManager`) plus real-time PCM audio visualizer (`PcmVisualizerAudioProcessor`).
- **Live Recording & Clips**: Record live streams directly to Downloads/Radio (`StreamRecorderManager`) and play saved clips (`ClipPlayerManager`).
- **Alarms, Scheduled Recordings & Sleep Timer**: Wake-up radio alarms, scheduled recordings (`RadioAlarmScheduler`, `ScheduledRecordingScheduler`, `BootAlarmRescheduleReceiver`), and sleep timer (`SleepTimerController`).
- **Dhamma Schedule**: Built-in schedule view for Dhamma programs (`DhammaScheduleScreen`).
- **Home Screen Widget**: AMOLED glass controller widget (`RadioAppWidgetProvider`).
- **Themes & Localization**: Liquid Glass UI, AMOLED Black & Neon themes, bundled fonts (`Space Grotesk`, `JetBrains Mono`, `Noto Sans Sinhala`), and bilingual string support.
