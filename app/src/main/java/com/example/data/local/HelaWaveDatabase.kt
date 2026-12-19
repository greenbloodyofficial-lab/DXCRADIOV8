package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.LocalAudioTrackEntity
import com.example.data.model.RadioAlarmEntity
import com.example.data.model.RecordedClipEntity
import com.example.data.model.ScheduledRecordingEntity
import com.example.data.model.StationCategory
import com.example.data.model.StationEntity

@Database(
    entities = [
        StationEntity::class,
        RadioAlarmEntity::class,
        RecordedClipEntity::class,
        ScheduledRecordingEntity::class,
        LocalAudioTrackEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class HelaWaveDatabase : RoomDatabase() {
    abstract fun radioDao(): RadioDao

    companion object {
        @Volatile
        private var INSTANCE: HelaWaveDatabase? = null

        fun getInstance(context: Context): HelaWaveDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HelaWaveDatabase::class.java,
                    "dxcradio.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        /**
         * Curated Sri Lankan Sinhala & Buddhist channels ONLY.
         * Every primary streamUrl is strictly unique (no two stations share the same URL).
         * Cross-station fake fallbacks have been removed so a failing station never plays
         * a different channel's audio. Stations awaiting a verified unique URL use "" and
         * are automatically populated via multi-query Radio-Browser sync.
         */
        val curatedSinhalaBuddhistStations: List<StationEntity> = listOf(
            // Buddhist Channels
            StationEntity(
                id = "rangiri_sl",
                nameSinhala = "Rangiri Sri Lanka",
                subtitleSinhala = "Buddhist Dhamma & Cultural FM • Dambulla",
                frequency = "104.4 / 105.7 FM",
                categoryName = StationCategory.BUDDHIST.name,
                streamUrl = "https://rangiri.radioca.st/stream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 1
            ),
            StationEntity(
                id = "shraddha_lakviru",
                nameSinhala = "Lakviru / Shraddha",
                subtitleSinhala = "Sri Lanka Buddhist Dhamma & Bana",
                frequency = "107.1 FM",
                categoryName = StationCategory.BUDDHIST.name,
                streamUrl = "http://cp11.serverse.com:7643/stream",
                fallbackUrl = "https://str.pcradio.ru/lakviru_lk-hi",
                bitrateKbps = 192,
                codec = "MP3",
                sortOrder = 2
            ),
            StationEntity(
                id = "pirith_247",
                nameSinhala = "Seth Pirith 24/7",
                subtitleSinhala = "Continuous Sinhala Pirith Chanting",
                frequency = "Pirith FM",
                categoryName = StationCategory.BUDDHIST.name,
                streamUrl = "https://stream.zeno.fm/0r0xa792kwzuv",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 3
            ),
            StationEntity(
                id = "the_buddhist",
                nameSinhala = "The Buddhist Radio",
                subtitleSinhala = "Sri Sambodhi Dhamma",
                frequency = "101.3 FM",
                categoryName = StationCategory.BUDDHIST.name,
                streamUrl = "https://uk14freenew.listen2myradio.com/live.mp3?typeportmount=s1_20718_stream_305194565",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 4
            ),
            StationEntity(
                id = "waharaka_radio",
                nameSinhala = "Waharaka Dhamma",
                subtitleSinhala = "24/7 Saddhamma Deshana",
                frequency = "Dhamma Stream",
                categoryName = StationCategory.BUDDHIST.name,
                streamUrl = "",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 5
            ),
            StationEntity(
                id = "damsara_radio",
                nameSinhala = "Damsara Buddhist",
                subtitleSinhala = "Pirith Chanting & Meditation Archive",
                frequency = "24/7 Pirith",
                categoryName = StationCategory.BUDDHIST.name,
                streamUrl = "",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 6
            ),
            // Sinhala Music & Popular FM
            StationEntity(
                id = "hiru_fm",
                nameSinhala = "Hiru FM",
                subtitleSinhala = "No. 1 Sinhala Music & Hits",
                frequency = "96.1 / 96.3 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://radio.lotustechnologieslk.net:2020/stream/hirufmgarden",
                fallbackUrl = "https://radio.lotustechnologieslk.net:2020/stream/hirufmgarden/stream/1/",
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 7
            ),
            StationEntity(
                id = "sirasa_fm",
                nameSinhala = "Sirasa FM",
                subtitleSinhala = "Sinhala Music & Entertainment",
                frequency = "106.5 / 106.7 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "http://live.trusl.com:1170/;",
                fallbackUrl = null,
                bitrateKbps = 64,
                codec = "AAC",
                sortOrder = 8
            ),
            StationEntity(
                id = "fm_derana",
                nameSinhala = "FM Derana",
                subtitleSinhala = "Sinhala Hits & Live Shows",
                frequency = "92.2 / 92.4 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://cp12.serverse.com/proxy/fmderana/stream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 9
            ),
            StationEntity(
                id = "shaa_fm",
                nameSinhala = "Shaa FM",
                subtitleSinhala = "Sinhala Youth & Remix Hits",
                frequency = "90.9 / 91.1 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://radio.lotustechnologieslk.net:2020/stream/shaafmgarden",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 10
            ),
            StationEntity(
                id = "siyatha_fm",
                nameSinhala = "Siyatha FM",
                subtitleSinhala = "Popular Sinhala Songs",
                frequency = "98.2 / 98.4 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://srv01.onlineradio.voaplus.com/siyathafm",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 11
            ),
            StationEntity(
                id = "shree_fm",
                nameSinhala = "Shree FM",
                subtitleSinhala = "Classic & Modern Sinhala Songs",
                frequency = "100.0 / 100.2 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://a3.asurahosting.com/listen/shreefm/radio.mp3",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 12
            ),
            StationEntity(
                id = "ran_fm",
                nameSinhala = "Ran FM",
                subtitleSinhala = "Golden Sinhala Classics (70s/80s/90s)",
                frequency = "100.5 / 88.1 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://a3.asurahosting.com/listen/ranfm/radio.mp3",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 13
            ),
            StationEntity(
                id = "sitha_fm",
                nameSinhala = "Sitha FM",
                subtitleSinhala = "Heartfelt Sinhala Melodies",
                frequency = "88.6 / 88.8 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://shaincast.caster.fm:48148/listen.mp3",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 14
            ),
            StationEntity(
                id = "y_fm",
                nameSinhala = "Y FM",
                subtitleSinhala = "Youth Sinhala Hit Radio",
                frequency = "92.7 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "http://live.trusl.com:1180/;",
                fallbackUrl = "https://mbc.thestreamtech.com:7032/",
                bitrateKbps = 64,
                codec = "AAC",
                sortOrder = 15
            ),
            StationEntity(
                id = "rhythm_world",
                nameSinhala = "Rhythm World FM",
                subtitleSinhala = "Sri Lankan Sinhala Rhythm",
                frequency = "95.6 / 95.8 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "http://live.trusl.com:1160/;",
                fallbackUrl = null,
                bitrateKbps = 64,
                codec = "AAC",
                sortOrder = 16
            ),
            StationEntity(
                id = "classic_radio",
                nameSinhala = "Classic Radio",
                subtitleSinhala = "Retro Sinhala Hits & Classics",
                frequency = "Online FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://cp11.serverse.com/proxy/classic/stream",
                fallbackUrl = null,
                bitrateKbps = 64,
                codec = "AAC",
                sortOrder = 17
            ),
            StationEntity(
                id = "parani_gee",
                nameSinhala = "Parani Gee Radio",
                subtitleSinhala = "Old Sinhala Classic Songs 24/7",
                frequency = "Classics",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "http://151.80.42.191:8288/stream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 18
            ),
            StationEntity(
                id = "radio_plus_sl",
                nameSinhala = "Radio Plus SL",
                subtitleSinhala = "Sinhala Nonstop Music & Hits",
                frequency = "Live HD",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://altair.streamerr.co/stream/8036",
                fallbackUrl = null,
                bitrateKbps = 320,
                codec = "MP3",
                sortOrder = 19
            ),
            StationEntity(
                id = "hitzlive_sl",
                nameSinhala = "HitzLive Sinhala",
                subtitleSinhala = "Sinhala Pop & Nonstop DJ Hits",
                frequency = "Online HD",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://altair.streamerr.co:8054/hitzlive",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 20
            ),
            StationEntity(
                id = "v_fm_sl",
                nameSinhala = "V FM Sri Lanka",
                subtitleSinhala = "Sinhala Entertainment Radio",
                frequency = "107.0 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "http://dc1.serverse.com:7178/stream/1/",
                fallbackUrl = null,
                bitrateKbps = 80,
                codec = "MP3",
                sortOrder = 21
            ),
            StationEntity(
                id = "kothmale_fm",
                nameSinhala = "Kothmale FM",
                subtitleSinhala = "Sinhala Community Radio",
                frequency = "98.4 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://s11.myradiostream.com:25116/listen.mp3",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "AAC",
                sortOrder = 22
            ),
            StationEntity(
                id = "laksara_fm",
                nameSinhala = "Laksara FM",
                subtitleSinhala = "Sinhala Digital Radio",
                frequency = "HLS Live",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://5a1178b42cc03.streamlock.net/laksara/laksara/chunklist_w1617919055.m3u8",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "AAC",
                sortOrder = 23
            ),
            StationEntity(
                id = "freefm_lk",
                nameSinhala = "FreeFM.lk",
                subtitleSinhala = "Sinhala Online Music Radio",
                frequency = "Web FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://stream-49.zeno.fm/1tcs4fbw7rquv",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 24
            ),
            StationEntity(
                id = "raafm_sinhala",
                nameSinhala = "RaaFM Sinhala",
                subtitleSinhala = "Sinhala Pilot Online Radio",
                frequency = "Web HD",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://stream.raafm.com/listen/raafm_sinhala_pilot/radio.mp3",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 25
            ),
            StationEntity(
                id = "lak_fm",
                nameSinhala = "Lak FM",
                subtitleSinhala = "Sinhala Music & Hits",
                frequency = "92.0 FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "https://r1.comcities.com/proxy/oxmycwll/stream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 26
            ),
            StationEntity(
                id = "mihira_fm",
                nameSinhala = "Mihira FM",
                subtitleSinhala = "Sweet Sinhala Classic Melodies",
                frequency = "Online FM",
                categoryName = StationCategory.SINHALA_MUSIC.name,
                streamUrl = "",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 27
            ),
            // News, Talk & SLBC Regional Sinhala Services
            StationEntity(
                id = "neth_fm",
                nameSinhala = "Neth FM",
                subtitleSinhala = "Balumgala & Live Sinhala News",
                frequency = "95.0 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "https://cp11.serverse.com/proxy/nethfm/stream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 28
            ),
            StationEntity(
                id = "lakhanda_radio",
                nameSinhala = "Lakhanda Radio",
                subtitleSinhala = "ITN National Sinhala Service",
                frequency = "93.5 / 93.7 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "https://cp12.serverse.com/proxy/itnfm?mp=/stream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 29
            ),
            StationEntity(
                id = "slbc_sinhala",
                nameSinhala = "SLBC Swadeshiya",
                subtitleSinhala = "National Sinhala Service",
                frequency = "94.3 / 102.1 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "http://220.247.227.6:8000/Snsstream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 30
            ),
            StationEntity(
                id = "city_fm",
                nameSinhala = "City FM (SLBC)",
                subtitleSinhala = "Sinhala Urban & Cultural Talk",
                frequency = "89.6 / 89.8 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "http://220.247.227.20:8000/citystream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 31
            ),
            StationEntity(
                id = "slbc_rsl",
                nameSinhala = "Radio Sri Lanka",
                subtitleSinhala = "SLBC 97.4 Sinhala & Heritage",
                frequency = "97.4 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "http://220.247.227.20:8000/RSLstream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 32
            ),
            StationEntity(
                id = "slbc_kandurata",
                nameSinhala = "Kandurata Sevaya",
                subtitleSinhala = "SLBC Kandy Sinhala Service",
                frequency = "90.1 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "http://220.247.227.20:8000/kandystream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 33
            ),
            StationEntity(
                id = "slbc_rajarata",
                nameSinhala = "Rajarata Sevaya",
                subtitleSinhala = "SLBC North-Central Sinhala Service",
                frequency = "90.1 / 107.3 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "http://220.247.227.20:8000/rajaratastream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 34
            ),
            StationEntity(
                id = "slbc_welanda",
                nameSinhala = "Velanda Sevaya",
                subtitleSinhala = "SLBC Commercial Service",
                frequency = "94.5 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "http://220.247.227.6:8000/Scomstream",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 35
            ),
            StationEntity(
                id = "slbc_ruhunu",
                nameSinhala = "Ruhunu Sevaya",
                subtitleSinhala = "SLBC Southern Sinhala Service",
                frequency = "107.3 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 36
            ),
            StationEntity(
                id = "slbc_wayamba",
                nameSinhala = "Wayamba Handa",
                subtitleSinhala = "SLBC North-Western Sinhala Service",
                frequency = "101.9 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 37
            ),
            StationEntity(
                id = "slbc_uva",
                nameSinhala = "Uva Sevaya",
                subtitleSinhala = "SLBC Uva Provincial Sinhala Service",
                frequency = "102.7 FM",
                categoryName = StationCategory.NEWS_TALK.name,
                streamUrl = "",
                fallbackUrl = null,
                bitrateKbps = 128,
                codec = "MP3",
                sortOrder = 38
            )
        )
    }
}
