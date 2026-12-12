# 🍒 CherrygramXXL

> **English TL;DR:** `CherrygramXXL` is an open-source, satirical Android Telegram fork based on Cherrygram `11.4.0` (upstream: Telegram App for Android, licensed under GNU GPLv2 — see [`LICENSE`](./LICENSE)). All telemetry, remote wipe/logout triggers, hidden admin kill-switches, and `TEST-NET` proxy sabotage have been stripped and covered by JUnit regression tests. On top of the clean base, it ships strictly local, offline-only parody modules poking fun at Telegram fork security drama.

---

## О проекте

**CherrygramXXL** — открытый сатирический форк на базе **Cherrygram `11.4.0`** (upstream: [Telegram App for Android](https://github.com/DrKLO/Telegram), лицензия GNU GPLv2 — [`./LICENSE`](./LICENSE)).

В отличие от «закрытых» сборок из сторов, в этом репозитории:
- **вычищены** телеметрия, скрытые админ-триггеры, механизмы принудительного выхода/вайпа, фейковый саботаж прокси и принудительные апдейтеры;
- **добавлены** локальные сатирические модули (без единого сетевого запроса и без деструктивных действий).

---

## Сравнительная таблица безопасности (факты)

| Механизм / Аспект | Cherrygram (Google Play 13.2.2) | exteraGram / AyuGram (12.9.0) | CherrygramXXL (11.4.0) |
| :--- | :--- | :--- | :--- |
| **Исходный код и GPLv2** | Закрытые куски, R8 с Unicode-словарём | `LSParanoid` + Cython/OLLVM без `strip` | Открытый репозиторий без обфускаторов |
| **Удалённый контроль / kill-switch** | `!avadakedavra` / `!luck`, 68 ID + `TRUSTED_ADMINS` в `ChatsHelper` | Загрузка `python_sdk_stable` из TG-постов с `can_not_skip=true` без подписи | Полностью вычищено и покрыто регрессионными тестами |
| **Изоляция / анти-тампер** | `TEST-NET` саботаж прокси в `ConnectionsManager` | `MVEL` + `JavaHook` без песочницы, «безопасный режим» `if (safeMode) return;` | Выпилено; нативные заглушки нейтральны |
| **Телеметрия, реклама и скрытые RPC** | Firebase/Crashlytics с `@username`, `AdsGram` с `ipify.org`/батареей, тихий SafeStars RPC | `InvisibleEncryptor` пробелами и `DevServer` в проде | Firebase, `AdsGram`, `RemoteConfig` и апдейтер изолированы и отключены |

Подробный публичный разбор на Хабре: <https://habr.com/ru/articles/1069358/>.

---

## Что вычищено в `CherrygramXXL` и чем это проверяется

Все критические механизмы обезврежены и зафиксированы регрессионными JUnit-тестами (с лексическим разбором исходников без наивных регулярок):

- [`XXLTelemetryIsolationTest.kt`](TMessagesProj/src/test/java/uz/unnarsx/cherrygram/xxl/security/XXLTelemetryIsolationTest.kt) — отсутствие `google-services.json`, `tg_keep.xml`, Firebase/Crashlytics/Analytics, OAuth ID и вайпалок (`clearApplicationUserData`, `performLogout`), а также отключение `AdsGram`, `RemoteConfig` и `DeletedGiftsManager`.
- [`XXLRealUpdaterDisabledTest.kt`](TMessagesProj/src/test/java/uz/unnarsx/cherrygram/xxl/security/XXLRealUpdaterDisabledTest.kt) — ранний возврат (`early return`) в настоящем апдейтере (`LaunchActivity`, `UpdateHelper`, `BaseRemoteHelper`, `UpdaterBottomSheet`) при сохранении пародийного диалога `!update`.
- [`XXLBackdoorAuditCleanupTest.kt`](TMessagesProj/src/test/java/uz/unnarsx/cherrygram/xxl/security/XXLBackdoorAuditCleanupTest.kt) — удаление `TRUSTED_ADMINS`, `AppRestartHelper.killApp()` / `restartApp()` из `ChatsHelper.checkDeepLink`, выпиливание `TEST-NET` (`203.0.113.x`, `198.51.100.x`, `192.0.2.x`) саботажа прокси из `ConnectionsManager` и замена `CG_CheckContent3` в `CherrygramCoreConfig` на константную заглушку `false`.

---

## Что добавлено (модули XXL — строго локальные, 0 сетевых запросов)

- **🪄 Пульт Арслана (GPLv2 Remote):** локальные пародии `!avadakedavra`, `!luck`, `!restart`, `!update`, «Анти-Вайп Монитор», тумблер `notAllowedIDs`.
- **🤡 Цирк форков & DevLog:**
  - экран «Плагины 1:1» (`2562664432`, `Culprit Detector 2.6.0`, `if (safeMode) return;`, утка `can_not_skip=true`);
  - «DevLog & Enterprise-Криптография» (`InvisibleEncryptor`, `strings metadata_parser.so`, кликер 2000 реакций);
  - «Детектор смартфона», «Зал славы критиков», «Тест ИИ (+7/+8)», «Тупой пиар».
- **UI и прочие локальные приколы:** вращение текста в чатах, ВИБ-МЕНЮ XXL и локальные шутки.

---

<details>
<summary>Архив скриншотов-пруфов (вшито в клиент)</summary>

- [`roast_ilya_claude.jpg`](TMessagesProj/src/main/assets/exteraroast/roast_ilya_claude.jpg)
- [`roast_ilya_apk_ai.jpg`](TMessagesProj/src/main/assets/exteraroast/roast_ilya_apk_ai.jpg)
- [`roast_badges_backdoor.png`](TMessagesProj/src/main/assets/exteraroast/roast_badges_backdoor.png)
- [`roast_culprit_plugin.png`](TMessagesProj/src/main/assets/exteraroast/roast_culprit_plugin.png)
- [`roast_devlog_lalala.png`](TMessagesProj/src/main/assets/exteraroast/roast_devlog_lalala.png)
- [`roast_vladislav_1to1.png`](TMessagesProj/src/main/assets/exteraroast/roast_vladislav_1to1.png)
- [`roast_arslan_comment.png`](TMessagesProj/src/main/assets/exteraroast/roast_arslan_comment.png)
- [`roast_arslan_tos14.jpg`](TMessagesProj/src/main/assets/exteraroast/roast_arslan_tos14.jpg)
- [`roast_ilya_vibecode.jpg`](TMessagesProj/src/main/assets/exteraroast/roast_ilya_vibecode.jpg)
- [`roast_sandbox_xposed.jpg`](TMessagesProj/src/main/assets/exteraroast/roast_sandbox_xposed.jpg)

</details>

---

## Сборка и лицензия

- **Сборка и тесты:** выполняются через GitHub Actions CI.
- **Отказ от ответственности:** `CherrygramXXL` является образовательным и сатирическим форком, не содержит вредоносного функционала и не предназначен для деанонимизации или атак на пользователей.
- **Лицензия:** проект распространяется на условиях **GNU General Public License v2.0** — см. [`./LICENSE`](./LICENSE).
