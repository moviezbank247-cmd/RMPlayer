# RM Player (প্রাথমিক Native Android ভিত্তি)

এটি RM Player-এর Kotlin Android Studio প্রজেক্টের প্রথম ধাপ।

## এখন যা কাজ করে
- Android-এর ফোল্ডার পিকার দিয়ে একটি ফোল্ডার নির্বাচন
- নির্বাচিত ফোল্ডারের ভেতরের সাবফোল্ডার ও মিডিয়া ফাইল তালিকাভুক্ত করা
- Media3/ExoPlayer দিয়ে সমর্থিত অডিও-ভিডিও চালানো
- বেসিক প্লেব্যাক কন্ট্রোল ও সিকিং

## এখনো তৈরি হয়নি
Private/Hidden Gallery, PIN ও recovery question, কপি/মুভ, সব ফোল্ডারের Last Played, gesture controls, advanced subtitle tools, AI translation/equalizer, downloader, Spotify OAuth এবং পূর্ণ background playback service।

## বিল্ড
Android Studio-তে এই ফোল্ডারটি Open করে Gradle Sync করুন, তারপর Build > Build APK(s) নির্বাচন করুন।
প্রয়োজন: JDK 17+, Android SDK Platform 35, Android Gradle Plugin 8.7.3 সমর্থিত Gradle।

এই পরিবেশে Android SDK/Gradle ইনস্টল নেই, তাই এখানে APK কম্পাইল করা সম্ভব হয়নি। এটি সোর্স প্রজেক্ট, ইনস্টলযোগ্য APK নয়।
