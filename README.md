# 💺 Team Seat — نظام حجز مقاعد فرق المشاريع

<p align="center">
  <img src="docs/screenshots/hero_banner.png" width="100%" alt="TeamSeat — تيم مشروعك بطريقة حجز السينما" />
</p>

> **تطبيق Android مبني بلغة Kotlin وJetpack Compose ومربوط بـ Firebase، يحل فوضى تكوين فرق مشاريع التخرج والمواد الدراسية عبر نظام خريطة مقاعد تفاعلية (Cinema-Style Seat Map).**

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20FCM-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)

> **🌐 نسخة الويب:** https://teamseat-app-2026.web.app/ — نفس الحسابات ونفس قاعدة البيانات بتاعة التطبيق، وتشتغل من أي متصفح خصوصًا على iPhone.

---

## 📌 فكرة المشروع (Overview)

يعالج **Team Seat** مشكلة عشوائية البحث عن فرق المشاريع داخل جروبات الدفعة. بدلاً من الرسائل المتكررة غير المنظمة، يقوم **قائد الفريق (Team Leader)** بإنشاء المشروع وتحديد عدد المقاعد والتخصص المطلوب لكل مقعد (مثل: `Android`, `Backend`, `Frontend`, `UI/UX`)، ويدخل الطلبة لاستعراض الفرق وحجز المقعد المناسب لمهاراتهم تماماً مثل حجز مقاعد السينما.

### 🎯 المشكلة التي يحلها التطبيق
- **للطلبة:** وضوح الفرق المتاحة، عدد المقاعد المتبقية، والتخصصات المطلوبة بدقة، مع متابعة حالة الطلبات لحظياً.
- **لقائد الفريق:** مراجعة طلبات الانضمام مباشرة من الشاشة الرئيسية ومعاينة ملف الطالب وروابط `GitHub` و`LinkedIn` قبل القبول.
- **للإشراف الأكاديمي (الدكتور / المعيد):** اعتماد وإغلاق الفريق عند اكتماله وتصدير كشف تسليم رسمي بصيغة **PDF** يتضمن بيانات المشروع والمشرفين وأعضاء الفريق.

---

## ✨ المميزات الأساسية (Key Features)

- **💺 خريطة المقاعد التفاعلية (Interactive Seat Map):**
  - 🟢 **متاح (`AVAILABLE`):** مقعد شاغر جاهز لتلقي الطلبات.
  - 🟡 **قيد المراجعة (`PENDING`):** طلب حجز بانتظار قرار القائد (بحد أقصى **3 طلبات معلقة** للطالب وبمهلة **48 ساعة** تلقائية).
  - 🔵 **محجوز (`BOOKED`):** مقعد معتمد باسم عضو الفريق (تُخفى أسماء الأعضاء عن غير المقبولين حفاظاً على الخصوصية).
  - 🔒 **مقفل (`LOCKED`):** إغلاق الفريق نهائياً بعد اكتمال الأعضاء.
- **⚡ القبول الموحد (`Atomic Batch Write`):** بمجرد قبول الطالب في مقعد، يتم تأكيد مقعده وإلغاء باقي طلباته المعلقة في الفرق الأخرى تلقائياً لفتحها لغيره.
- **💬 مساحة عمل متكاملة للفريق (`Team Workspace`):**
  - شات جماعي لحظي يدعم **الرسائل الصوتية (Voice Notes)**، وعلامات القراءة (**✓ / ✓✓**)، وصورة واسم المرسل.
  - تقويم تفاعلي ديناميكي لمتابعة مواعيد المناقشات والتسليمات مع إشعار الأعضاء عند إضافة موعد جديد.
  - روابط المشروع (`GitHub` و`Google Drive`) وأسماء الدكتور المشرف والمعيد مع تصنيف **تم تنفيذه** للمشاريع المكتملة.
- **📄 تصدير كشف التسليم الرسمي (`PDF Export`):** توليد كشف PDF رسمي وحفظه مباشرة في مجلد `Downloads/TeamSeat` على الهاتف.
- **🔔 نظام إشعارات ذكي وخلفي:** مركز إشعارات مصنّف (جديدة / سابقة + فلاتر حسب النوع)، مع دعم **FCM** ومزامنة خلفية عبر **WorkManager**.
- **🌙 دعم كامل للوضع الليلي (`Dark Mode`) وتبديل الحسابات:** واجهة متجاوبة مريحة للعين مع إمكانية حفظ والتبديل بين أكثر من حساب.
- **🛡️ لوحة تحكم المشرف (`Super Admin`) وحماية البيانات:** متابعة المستخدمين والفرق لحظياً، بث رسائل جماعية لكل المستخدمين، وتأمين قواعد البيانات عبر **Firestore Security Rules**.

---

## 📱 لقطات الشاشة (App Screenshots)

### 1. البداية، تسجيل الدخول، والاستكشاف (Light & Dark Mode)
| شاشة البداية | تسجيل الدخول | الرئيسية (الوضع الفاتح) | الرئيسية (الوضع الداكن) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_splash.png" width="200" alt="Splash Screen" /> | <img src="docs/screenshots/06_notifications.jpg" width="200" alt="Login Screen" /> | <img src="docs/screenshots/03_home_light.jpg" width="200" alt="Home Light" /> | <img src="docs/screenshots/08_calendar.jpg" width="200" alt="Home Dark" /> |

### 2. البحث، حجز المقاعد، الإشعارات، ومساحة العمل
| البحث والاستكشاف | خريطة المقاعد (`Seat Map`) | مركز الإشعارات | مساحة عمل الفريق |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/13_search_explore.jpg" width="200" alt="Search and Explore" /> | <img src="docs/screenshots/05_seat_map.jpg" width="200" alt="Interactive Seat Map" /> | <img src="docs/screenshots/09_profile.jpg" width="200" alt="Notifications" /> | <img src="docs/screenshots/07_workspace.jpg" width="200" alt="Team Workspace" /> |

### 3. شات الفريق، التقويم، والملف الشخصي
| شات الفريق (فويس و✓✓) | تقويم الفريق | الملف الشخصي |
| :---: | :---: | :---: |
| <img src="docs/screenshots/12_team_chat.png" width="200" alt="Team Group Chat" /> | <img src="docs/screenshots/02_login.jpg" width="200" alt="Team Calendar" /> | <img src="docs/screenshots/04_home_dark.jpg" width="200" alt="My Profile" /> |

### 4. لوحة تحكم المسؤول (`Super Admin`)
| إدارة الفرق والمستخدمين | البث الجماعي للإشعارات |
| :---: | :---: |
| <img src="docs/screenshots/10_admin_teams.jpg" width="200" alt="Super Admin Teams" /> | <img src="docs/screenshots/11_admin_broadcast.jpg" width="200" alt="Admin Broadcast" /> |

---

## 🛠️ التقنيات وهندسة الباك إند (Tech Stack & Architecture)

- **اللغة وواجهة المستخدم:** `Kotlin` + `Jetpack Compose` (`Material Design 3`).
- **إدارة الحالة والتدفق اللحظي:** `Kotlin Coroutines` & `Flow` / `StateFlow`.
- **المصادقة (`Authentication`):** `Firebase Auth` (Email/Password + `Google Sign-In`).
- **قاعدة البيانات (`Backend`):** `Cloud Firestore` مع:
  - `Transactions` لمنع تضارب حجز نفس المقعد في نفس اللحظة.
  - `WriteBatch` لتنفيذ القبول الموحد وتحديث المقاعد بشكل ذري (`Atomic`).
  - `Firestore Security Rules` مخصصة لحماية بيانات المستخدمين والفرق والمحادثات.
- **الإشعارات والمهام الخلفية:** `Firebase Cloud Messaging (FCM)` + `WorkManager`.
- **تصدير الملفات:** `Android PdfDocument` + `MediaStore.Downloads`.

### 🗄️ هيكلة Collections في Firestore
- **`users/{uid}`:** بيانات الطالب، التخصص، روابط `GitHub`/`LinkedIn`، الصورة، `fcmToken`، وصلاحيات `isAdmin`/`isBanned` (مع Subcollection **`notifications`**).
- **`teams/{teamId}`:** بيانات المشروع، القائد `leaderId`، الأعضاء `memberIds`، حالة القفل/الاكتمال، وروابط المشروع (مع Subcollections **`messages`** و**`events`**).
- **`seats/{seatId}`:** تفاصيل كل مقعد (`teamId`, `seatNumber`, `roleRequired`, `status`, `applicantId`, `expiresAt`).
- **`broadcasts/{broadcastId}`:** سجل الإعلانات الجماعية المرسلة من لوحة المسؤول.
- **`app_config/{docId}`:** إعدادات التطبيق مثل `app_version` (التحديث التلقائي OTA) و`admin_settings`.

---

## 🏗️ هيكل التطبيق والمعمارية (App Architecture & Navigation)

```mermaid
flowchart TD
    %% 1. Entry & Auth Layer
    A["Splash & Onboarding<br/>(البداية والتعريف)"] --> B["Auth Flow<br/>Login / Register / Google Sign-In"]
    B --> C["MainAppShell<br/>(الشاشات الرئيسية الأربعة)"]

    %% 2. 4 Main Tabs
    C --> D["Home Screen<br/>(الفرق والمشاريع المكتملة)"]
    C --> E["Explore & Search<br/>(البحث، الفلاتر، وCourse Hub)"]
    C --> F["My Team Workspace<br/>(مساحة عمل الفريق)"]
    C --> G["My Profile<br/>(الملف الشخصي والإعدادات)"]

    %% 3. Seat Booking & Leader Review Flow
    D --> H["Interactive Seat Map<br/>(خريطة المقاعد التفاعلية)"]
    E --> H
    H --> I["Seat Booking Sheet<br/>(تقديم طلب + حد أقصى 3 و48 ساعة)"]
    F --> J["Review Applications<br/>(مراجعة الطلبات وبروفايل الطالب)"]
    F --> K["Team Group Chat<br/>(شات لايف + Voice Notes)"]
    F --> L["Team Calendar<br/>(مواعيد التسليم والـ Meetings)"]
    F --> M["TA Sheet & Lock Team<br/>(اعتماد الفريق وتصدير PDF)"]

    %% 4. Profile, Notifications & Admin
    G --> N["My Applications & Notifications<br/>(طلباتي ومركز الإشعارات)"]
    G --> O["Super Admin Dashboard<br/>(إدارة المستخدمين والفرق والبث)"]

    %% 5. Backend & Data Layer
    subgraph DATA ["Data & Firebase Layer (Kotlin Flow + Real-Time)"]
        R1["FirebaseAuthRepository<br/>(Auth & SavedAccounts)"]
        R2["FirebaseTeamSeatRepository<br/>(Transactions & Batch Writes)"]
        R3["Cloud Firestore + FCM + WorkManager<br/>(users / teams / seats / broadcasts)"]
        R4["Hybrid OTA Auto-Update<br/>(GitHub Releases + FileProvider)"]
    end

    B -.-> R1
    H -.-> R2
    J -.-> R2
    K -.-> R2
    L -.-> R2
    O -.-> R2
    R1 --> R3
    R2 --> R3
    C -.-> R4
```

---

## 👥 فريق العمل

| الاسم | الدور والمسؤولية |
| :--- | :--- |
| **يوسف محمد البسيوني** | قيادة الفريق، الباك إند (`Firebase` / `Security Rules` / `FCM`)، لوحة `Super Admin`، وتصدير الـ `PDF` |
| **خالد محمد السعيد** | الشاشة الرئيسية، البحث والفلاتر، صفحة المواد، وتفاصيل الفرق |
| **حسام الجوهري** | الملف الشخصي، معاينة بروفايل الطالب، طلباتي، ومركز الإشعارات |
| **إسراء محمد أحمد** | محرك خريطة المقاعد التفاعلية وخطوات إنشاء الفريق |
| **نها أحمد محمد** | شاشة البداية، الشرح الترحيبي، وتسجيل الدخول وإنشاء الحساب |
| **آلاء عصام حامد** | مساحة عمل الفريق، الشات الجماعي والفويس، التقويم، ومراجعة الطلبات |

---

## 🚀 خطوات التشغيل والاختبار (Getting Started)

1. عمل Clone للمشروع:
   ```bash
   git clone https://github.com/YousefEl-Basuony/TeamSeat-App.git
   ```
2. فتح المشروع في **Android Studio** وإضافة ملف `google-services.json` الخاص بمشروع Firebase داخل مجلد `app/`.
3. تشغيل الاختبارات وبناء نسخة الـ APK:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```

---

## 🔒 License & Copyright

**All Rights Reserved © 2026 Yousef Mohamed Saad El-Basuony & Stack Mates Team.**  
This repository is made public strictly for academic evaluation and portfolio showcase purposes. Copying, redistributing, or reusing the source code or UI assets without explicit written permission is prohibited.

