# Жизненный цикл тестов — рабочий реестр

Аудит TEST-C01, 27.11.2026. Изменены только этот реестр и корневой AGENTS.md.
На момент TEST-C01 ни одно удаление/слияние ниже не было выполнено.
Фактически применённые решения и замеры записаны в разделах
[TEST-C02](#test-c02-выполненная-очистка-до-функциональных-изменений) и
[TEST-C03](#test-c03-финальная-очистка).
Решения относятся к фактическому коду до FA-01–FA-11, FIRE-M01–M09 и FIRE-UI-01.
Будущие требования очереди не считаются реализованными. Квоты удаления нет.

## Исходный прогон

Предварительно запущено `bash ./gradlew testDebugUnitTest --offline --console=plain`:
BUILD SUCCESSFUL за 23 с, но testDebugUnitTest был UP-TO-DATE; этот результат
не включён в замер и не считается выполнением тестов.

Измеренный запуск: 27.11.2026, **11:45:43–11:49:16 UTC**, JDK Temurin 21.0.13,
Gradle wrapper 9.3.1, Linux, SDK и зависимости уже в кеше. Полный обычный набор,
без `--tests`, без screenshot opt-in; GENERATE_STORE_SCREENSHOTS удалён из окружения.
Команда: `bash ./gradlew testDebugUnitTest --offline --console=plain --no-configuration-cache --init-script /tmp/test-c01-d5n02gu4/force-test.gradle`.
Одноразовый init script вне репозитория применял только к `:app:testDebugUnitTest`
`outputs.upToDateWhen { false }` и `outputs.doNotCacheIf(...) { true }`, а doFirst/doLast
печатали System.nanoTime. Зависимые задачи не перезапускались; ни clean, ни
--rerun-tasks не использовались. Постоянная конфигурация Gradle не изменена.

| Показатель | Результат |
|---|---:|
| JUnit cases / XML classes | 333 / 43 |
| Выполнено и успешно | 332 |
| Skipped | 1 — StoreScreenshotsTest.captureLocalizedStoreScreenshots |
| Failures / errors | 0 / 0 |
| Wall time всего subprocess (time.monotonic) | **212,961 с** |
| Интервал doFirst–doLast задачи (System.nanoTime) | **209,998 с** |
| Gradle | BUILD SUCCESSFUL; 1 executed, 29 up-to-date |

Все 43 XML в `app/build/test-results/testDebugUnitTest` имеют mtime внутри
этого запуска; проверены tests/skipped/failures/errors и timestamp.
Старые XML от 24.11 не использованы. Длительности классов ниже — атрибут `time`
XML, **не wall time**; их сумма не используется как время сборки.

| Самые дорогие классы | Cases | XML time, с |
|---|---:|---:|
| FireSimulationStickySummaryRobolectricTest | 9 | 24,827 |
| UnifiedStatusColorsRobolectricTest | 5 | 24,760 |
| TypographyLayoutRobolectricTest | 1 | 23,254 |
| AuditScoreScreenRobolectricTest | 13 | 20,706 |
| FireRetirementScreenRobolectricTest | 17 | 18,690 |
| UiDisclosureStateRobolectricTest | 3 | 18,683 |
| InputDataScreenRobolectricTest | 10 | 15,534 |
| MetricsScreenRobolectricTest | 7 | 11,116 |
| FinanceAppRobolectricTest | 11 | 10,302 |
| FinancialConsistencyIntegrationTest | 6 | 6,897 |

StoreScreenshotsTest: **0,089 с**, skipped. В этом прогоне существенная стоимость
его пропуска не наблюдалась; затраты общего cold start Robolectric этим числом
не изолированы. Повторный замер после очистки выполнять в таком же окружении:
прогретые зависимости/daemon, только тестовая задача принудительно, без параллельной
сборки, без opt-in и с теми же флагами. Один запуск не задаёт статистическую норму.
Отдельный gate выполняет оркестратор, здесь он не запускался.

## Источники и границы аудита

Изучены корневой AGENTS.md, README.md, APP_DESCRIPTION.md, существующие docs,
app/build.gradle.kts, все 44 Kotlin-файла тестов и оставшаяся очередь
orchestrator/TASKS.md (только чтение). Отчёты о релизах — исторические свидетельства,
а не baseline текущего набора. Методические документы FA/FIRE ещё не созданы.

В `app/src/test` 43 класса: 13 pure JVM и 30 с RobolectricTestRunner;
в `app/src/androidTest` один instrumentation-класс. Единственный отдельный ресурс
тестов — `app/src/test/resources/robolectric.properties` (API 35).
LocalizationFormattersTest явно использует API 28; LaunchThemeRobolectricTest
проверяет Android resource/API-ветви 24/26/27/35. Это не эмуляторы.
ScenarioSimulationTest и TypographyTest, несмотря на имена, используют Robolectric.

Основные production-источники доказательств (далее P1–P7):

- **P1:** [FinanceCalculator.kt](../app/src/main/java/com/example/domain/FinanceCalculator.kt),
  [FinancialMetricEvaluator.kt](../app/src/main/java/com/example/domain/FinancialMetricEvaluator.kt):
  округление валют, формулы/статусы, Fidelity, четыре оценки, целочисленные сотые
  суммарного балла, cap при CFS score < 5. Новая оценка девяти показателей отсутствует.
- **P2:** [ProjectionEngine.kt](../app/src/main/java/com/example/domain/ProjectionEngine.kt):
  FIRE start = max(0, Fidelity capital), в исходной модели до FIRE-M02 taxInfo обнулял налог при F=0,
  последняя точка + бисекция, накопление/пенсионная траектория с нижним ограничением 0.
- **P3:** [MainViewModel.kt](../app/src/main/java/com/example/ui/MainViewModel.kt),
  [LocalPreferencesManager.kt](../app/src/main/java/com/example/data/repository/LocalPreferencesManager.kt),
  [ScenarioConstants.kt](../app/src/main/java/com/example/domain/ScenarioConstants.kt),
  [SimulatorScaleCalculator.kt](../app/src/main/java/com/example/domain/SimulatorScaleCalculator.kt):
  раздельные base/simulation, 14 сценариев, jobLoss пока разовая потеря активов,
  clamp при загрузке/изменениях, debounce/flush, dateProvider, first-launch marker.
- **P4:** [FinanceApp.kt](../app/src/main/java/com/example/ui/FinanceApp.kt),
  [MainActivity.kt](../app/src/main/java/com/example/MainActivity.kt), ui/screens:
  четыре основные вкладки, rememberSaveableStateHolder, отдельный выбранный FIRE
  subtab, списки/раскрытия, ON_RESUME refresh, onStop flush. FIRE показывает base
  hero/график; Simulation — sticky comparison и управление. Старый бейдж hero уже
  отсутствует в коде; его отсутствие — действующий контракт, несмотря на старую
  запись о расположении бейджа в frozen decisions. В TEST-C01 это расхождение не меняется.
- **P5:** [StatusColors.kt](../app/src/main/java/com/example/ui/theme/StatusColors.kt),
  [ScoreColorEvaluator.kt](../app/src/main/java/com/example/ui/theme/ScoreColorEvaluator.kt),
  [Type.kt](../app/src/main/java/com/example/ui/theme/Type.kt): отдельные accent/text
  цвета, тема по luminance, общие sp-роли и lineHeight; UI должен применять токены.
- **P6:** [Formatters.kt](../app/src/main/java/com/example/util/Formatters.kt),
  util/localization, Android resources, [AuditorAnalysisGenerator.kt](../app/src/main/java/com/example/domain/AuditorAnalysisGenerator.kt):
  шесть языков, JPY, округление/множественные формы, статусы FIRE, группировка аудита.
  Три пути share: шаблон в AuditScoreScreen, toFormattedShareText,
  generateExportSummary/ExportResultsButton. Сейчас текстовый аудит ещё содержит общий балл.
- **P7:** [app/build.gradle.kts](../app/build.gradle.kts), StoreScreenshotsTest,
  docs/release-prep-1.0.3.md: ресурсы включены в unit tests, screenshot opt-in,
  текущие screenshot-материалы сохраняются, выпуск отложен.

В таблицах имена методов в обратных кавычках — точные имена текущих тестов.
Если строка решения не выделяет метод, KEEP относится ко всему классу с оговорками
из следующих разделов. KEEP не означает, что текущий набор исчерпывает все риски.

## Карта «контракт/риск → остающаяся защита»

| Контракт и production-источник | Тесты и решение |
|---|---|
| Формулы, Fisher/clamp, денежная точность, даты, Fidelity/имущество, нули, отрицательные суммы (P1) | **KEEP JVM** FinanceCalculatorTest: формулы, даты с today, 50% net worth, currency cancellation, дополнительные cash flow. **KEEP JVM** FinancialMetricEvaluatorTest: точные границы, Infinity debt, нулевые расходы, CFS/Fidelity/описания. Ожидания старого total/cap — DEFER ниже. |
| FIRE PV, временные расходы/deferred reduction, налог, поиск, статусы и траектория (P2) | **KEEP JVM** ProjectionEngineTest: аналитические примеры, wrappers, deficit, 300 seeded profiles против независимого перебора времени, предельные r, траектория. **KEEP JVM** CapitalGainsTaxTest: связность engine→metrics→export и временные расходы. Старые методические ожидания — DEFER. |
| Согласованность между слоями и property/invariant (P1/P2/P6) | **KEEP JVM** CapitalAndAuditConsistencyTest: 1000 seeded capitals и 100 seeded audit profiles × 6 языков, unavailable Fidelity; **KEEP Robolectric** FinancialConsistencyIntegrationTest: input bounds, профиль→audit/share, точные export lines, реальные цвета Input/Metrics, tax fields, сценарии и horizon. Это разные уровни проверки; не удалять класс как «интеграционный дубль». |
| Чистые диапазоны/шаги, JPY, отсутствие мёртвых шагов (P3) | **KEEP JVM** SimulatorScaleCalculatorTest: 90% cap, нулевые расходы, inward rounding, границы nominal. Наличие VM-тестов не заменяет эти дешёвые границы. |
| Координация сценариев, clamp, restore/reset, date/flush, base isolation (P3) | **KEEP Robolectric без Compose** MainViewModelRobolectricTest, ScenarioSimulationTest, LocalPreferencesAndViewModelRobolectricTest. Последний проверяет raw NaN/Infinity/malformed/preferences, игнорирование legacy include_property_fire и реальную запись/чтение. Точечные слияния ниже. |
| Налоги/статусы и безопасное текстовое представление FIRE (P6) | **KEEP JVM** FireFormatterTest: date locale, unavailable target, REACHED_NOW/sub-tenth/invalid/horizon, HALF_EVEN. **KEEP JVM** FireSimulationComparisonFormatterTest: округление колонок перед delta, все пары nonnumeric statuses, отрицательный ноль, units/plurals шести языков, NaN/Infinity, no-op. |
| Численные точки графика (P2/P4) | **KEEP JVM** FireTrajectoryChartTest: интерполяция дробного возраста, endpoints, пустая/одна точка; это не screenshot/layout-тест. |
| Аудит и экспорты, наличие/порядок предположений и disclaimer, доступность Fidelity (P6) | **KEEP JVM** AuditorAnalysisTest: границы savings/CFS, все группы, фактические суммы, target availability, RU/EN и шесть языков. Merge одного повтора ниже; будущая семантика экспорта — DEFER. |
| Локализация содержимого/ресурсов всех шести языков (P6) | **KEEP JVM** AppLanguageTest (включая be→RU, uk→EN), DecimalInputParsingTest (оба разделителя/intermediate/cap). **KEEP минимальный Robolectric** LocalizationFormattersTest (API 28: ICU/plurals, валюты, знаки, rounding/nonfinite), LocalizationReleaseTextTest (смысл строк, двоеточия, CFS/tax/assumptions/export/year units). ApprovedUiRegressionTest — разделение ниже. Не превращать в шесть full-screen renders. |
| Ввод: редактор и системная клавиатура — разные риски (P4/P6) | **KEEP Robolectric** NumberInputFieldRobolectricTest (пасты/набор, focus, локали, JPY, HALF_UP/HALF_EVEN, промежуточный текст, cap), InputKeyboardRobolectricTest (IME Next/Done, cursor, decimal flags, dismiss без перехвата controls), InputImeInsetsRobolectricTest (реальные WindowInsets, нет двойного nav inset, последнее поле над IME). Pure parser не заменяет их. |
| Input hints/даты/горизонт/кнопка и Metrics фильтры/formula/export (P4) | **KEEP Robolectric** InputDataScreenRobolectricTest, MetricsScreenRobolectricTest: независимые hints, ISO edit/localized date, сохранённый horizon при невалидном вводе, 48dp action, категории, collapse/reexpand, share chooser/ACTION_SEND/text/plain. SIMPLIFY матриц ниже; отсутствие metric score badges ждёт FA-08. |
| Audit icon fallback, CFS/zero cash flow, share action и disclosure (P4/P6) | **KEEP Robolectric** AuditScoreScreenRobolectricTest: иконки по статусу без анализа текста/удвоения, действия/расположение export, share intent. Старый breakdown — DEFER; повторные визуальные комбинации — SIMPLIFY. |
| Реальная навигация и привязка UI к VM (P3/P4) | **KEEP Robolectric** FinanceAppRobolectricTest: notice, ON_RESUME birthday, четыре controls, base hero/chart против Simulation, реальные slider/switch actions и base isolation. Мелкие маршруты допускают MERGE ниже. |
| State restoration на разных уровнях (P4) | **KEEP Robolectric** FireSubtabRecreationRobolectricTest (MainActivity, subtab + scenarios/reset + независимые disclosure), FireScrollStateRobolectricTest (две list positions и SavedInstanceState на экране), TabScrollStateRobolectricTest (неактивные основные вкладки через disposal и Activity recreation), UiDisclosureStateRobolectricTest (filter row offset, item keys, reinsert, hints, base preservation). Не считать эти четыре класса одним дублем. |
| FIRE screen wiring/status/reset (P4/P6) | **KEEP Robolectric** FireRetirementScreenRobolectricTest: статусы/0.05–0.051, base/simulation separation, subtitle factors, reset target/semantics, независимые cards. **KEEP Robolectric** FireSimulationStickySummaryRobolectricTest: единственный sticky panel/reset, pin bounds, непрозрачность inset/rounded corners и отсутствие bleed-through при scroll, action count, neutral reset text. Матрицы — SIMPLIFY. |
| Accessibility semantics, а не только читаемость картинки (P4/P6) | **KEEP Robolectric** FireAccessibilityRobolectricTest: chart description, sliders min/max/step и SetProgress, 14 Switch roles/clicks/localized labels. Локализованные semantics шести языков — самостоятельный контракт, не общий layout sweep. **KEEP** CollapsibleInfoCardRobolectricTest: 64dp compact geometry и 48dp target; конфигурации упростить ниже. |
| Цветовые значения и реальное применение темы (P5) | **KEEP JVM** StatusTextContrastTest: WCAG 4.5, alpha fills, graphical contrast, golden neutral, accent palette, thresholds. **KEEP Robolectric** UnifiedStatusColorsRobolectricTest: текст + пиксели progress/gauge/switch, Material error отдельно от financial negative; StatusTextColorUsageRobolectricTest: hero/status/delta, slider sign, badges/counters. Matrix профилей FinancialConsistencyIntegrationTest проверяет domain→screen, не WCAG. Один точный цветовой повтор ниже. |
| Типографика и компоновка (P5) | **KEEP/SIMPLIFY Robolectric** TypographyTest (sp-роли, lineHeight, системный font, масштабируемость); TypographyLayoutRobolectricTest (полный обход lazy pages + expanded metric explanations на пяти экранах). Конкретный новый бюджет ниже. |
| Запуск/Android lifecycle/resources (P4/P7) | **KEEP Robolectric** MainActivityRobolectricTest: запуск и onStop flush; LaunchThemeRobolectricTest: launch theme до Compose на четырёх API и системные bars после recreation в двух режимах. Не удалять API-resource-ветви под видом визуальной матрицы. |
| Выпуск материалов (P7) | **KEEP opt-in Robolectric/NATIVE** StoreScreenshotsTest.captureLocalizedStoreScreenshots: 6 локалей × 5 экранов, 30 PNG в fastlane; текущие результаты не удалять. **DELETE-кандидат instrumentation** ExampleInstrumentedTest.useAppContext — обоснование ниже. |

Смена вкладки проверяет disposal/composition и SaveableStateHolder; recreation —
Android SavedInstanceState/ViewModel wiring; новый manager/VM — чтение durable
preferences. Последнее не является реальным убийством/перезапуском процесса.
Отдельного теста настоящего process death в текущем наборе нет; не заявлять такое
покрытие и не заменять проверки хранения простым `scenario.recreate()`.

## Независимые от будущей методики кандидаты

DELETE — доказанный повтор/шаблон; MERGE — сначала перенести уникальные assertions;
SIMPLIFY — сохранить именованный риск на меньшем наборе конфигураций.
Риск в таблице — что нужно перепроверить при реализации TEST-C02, не разрешение
ослабить контракт. Все прочие assertions перечисленных классов остаются KEEP.

| Решение, точное место | Доказательство → остающаяся проверка; риск |
|---|---|
| **DELETE** ExampleInstrumentedTest.useAppContext | Единственный assert сравнивает сгенерированный BuildConfig.APPLICATION_ID с targetContext.packageName, без независимого expected identity. Поиск имени класса/метода и androidTest/connected-test invocation в репозитории не нашёл отдельного потребителя/сценария. P7 фиксирует applicationId; MainActivityRobolectricTest.`main activity launches without crash` сохраняет локальный smoke. Это не эквивалент device smoke: после удаления не останется instrumentation-тестов; проверку APK identity и фактический запуск при выпуске сохранить по AGENTS/release docs. Зависимости/runner в TEST-C02 не чистить автоматически. |
| **DELETE** MetricsScreenRobolectricTest.`when cashFlow is zero MetricsScreen displays income equals expenses subtitle` | Метод проверяет только наличие RU neutral subtitle при income=expenses=50000. `zero cash flow subtitle says income equals expenses in every language` того же класса проверяет то же условие плюс отсутствие negative subtitle (RU включён). P4 MetricsScreen выбирает subtitle по знаку cashFlow, сумма/дата не меняют эту ветвь. При сокращении языков сохранить RU assertion. Риск низкий: не удалить обе проверки. |
| **MERGE** MainViewModelRobolectricTest.`nominal return at 100 and inflation at 2_5 percent ensures all slider positions change metrics` → `every return slider step changes metrics at maximum nominal return` | Одинаковые input nominal=100/inflation=2.5, полный обход шагов, строго растущая realReturn. Получатель дополнительно проверяет exact delta и base isolation. Перенести `steps > 0`; его `maxValue == 0` сильнее `<= 0`. Не сокращать набор шагов/границы. Риск: Float/Double представление delta оставить проверенным на краях (P3). |
| **MERGE** AuditorAnalysisTest.testCashFlowZeroPlacedInNegativeGroupWithWarningIcon → `zero cash flow stays negative with a warning and explanation in every language` | Проверки negative/not neutral/⚠️ и пояснения совпадают; остающийся тест ещё исключает positive и использует фиксированную дату. Перенести уникальную RU проверку «доходы равны расходам» (ignoreCase). P6 generate ветвится по cashFlow=0. Риск: без переноса потеряется смысловое утверждение. |
| **MERGE** NumberInputFieldRobolectricTest.`empty and sign-only values parse as zero` и `parseDouble correctly parses across locales without corrupting grouped numbers` → DecimalInputParsingTest (отдельные методы для parseDouble) | Оба метода вызывают только Formatters.parseDouble, не создают UI; сейчас оплачивают Compose rule/Robolectric. Перенести все assertions без изменения в JVM-класс: grouped numbers и fallback separator не равны parseDecimalInput, поэтому не заменять их одним существующим ungrouped-тестом. Pure путь подтверждён P6 и существующим DecimalInputParsingTest. Риск: не перенести заодно UI focus/cursor/input tests — они остаются Robolectric. |
| **MERGE** FinanceAppRobolectricTest.`selecting Simulation survives switching to Input and back to FIRE` и `selecting Simulation survives multiple main tab switches` | Свести в один маршрут пустой симуляции Input→FIRE→Simulation→Metrics→Scores→Input→FIRE. Сохранить initial BASE selected, INPUT selected, content simulation exists/base absent, trajectory absent и выбор Simulation. Источники: тела обоих методов и P4 rememberSaveable selectedFireSubtab. Не заменять этим `selecting FIRE subtab stays selected after visiting other main tabs` (обратное направление), активный slider/scenario маршрут, MainActivity recreation или two-list restoration. Риск: комбинированный маршрут хуже локализует сбой, поэтому assertions ставить на каждом переходе. |
| **DELETE** StatusTextColorUsageRobolectricTest.`fidelity progress value uses the same readable text color as the metric` | Проверяет один RU/light percent-color. UnifiedStatusColorsRobolectricTest.`fidelity value percent and progress bar share exact status color across statuses and themes` покрывает тот же percent selector, все три статуса/обе темы и пиксель fill. P5 getReadableTextColor(getColor(status)) эквивалентен getTextColor(status). Дополнительного default-profile business-контракта у метода нет. Риск низкий; получатель и его percent assertion должны остаться. |
| **SIMPLIFY** TypographyLayoutRobolectricTest.`RU and DE text fits at 320 360 411dp with font scales 1 1_3 1_6 in both themes` | 3×3×2×2×5=540 экранных обходов внутри одного @Test. Заменить точными десятью обходами из таблицы ниже, сохранив все страницы, expanded formulas, >=12sp, отсутствие ellipsis/overflow и завершение scroll. P4/P5 и новый budget заменяют широту матрицы, не её assertions. Риск редких сочетаний осознанно принят владельцем; не требовать прежнего wrapping-count/геометрии 320dp. |
| **SIMPLIFY** TypographyTest.`font scaling keeps every role readable including small text at twice the scale` | Исключить 2.0; оставить дешёвую проверку Density/sp на 1.0/1.3 без UI-матрицы, с ростом small text и lineHeight > fontSize. `every role has a system font and explicit scalable size and line height` и `dense screens retain body medium size and use readable supporting text` — KEEP. Regex guard `screens and components use typography roles without local size overrides` — KEEP как явное правило Type.kt, но не доказательство читаемости: он хрупок к синтаксису/комментариям. Не удалять его без равноценного guard. |
| **SIMPLIFY** FireRetirementScreenRobolectricTest.russianHeroTitleFitsAt360dp / russianHeroTitleFitsAt411dp / assertRussianHeroTitleFits | Оставить RU/360/1.0/light + единственный targeted RU/360/1.3/light для hero title; 411 и 1.6 убрать. Обязательны: реальная ширина, полный текст, отсутствие ellipsis/overflow, допустимый перенос и видимый subtitle. «Обязательно >1 строки» при новом масштабе и Int.MAX_VALUE как способ реализации не являются самостоятельным продуктовым контрактом. TXT/PNG сейчас пишутся при каждом проходе helper, не читаются ни одним тестом/сборочным потребителем (поиск fire-hero-title/ru-$widthDp); это диагностика, её убрать из обычного успешного прогона, оставить при падении либо по opt-in. Bitmap.compress assert проверяет запись диагностического файла, не layout. Риск: не потерять сами TextLayoutResult assertions и последующую FIRE-UI-01 проверку размещения срока. |

## Точный бюджет визуальных прогонов для TEST-C02

Это реестр будущего сокращения, а не уже изменённые тесты. Стандарт везде:
360.dp, текущая штатная высота 800.dp, fontScale=1.0, light, RU.
Не создавать общий цикл «язык × тема × scale × ширина».

Остающиеся сценарии **TypographyLayoutRobolectricTest** (10 экранных обходов):

| Язык/тема | Экраны | Независимый риск |
|---|---|---|
| RU/light | INPUT, METRICS, SCORES, FIRE BASE, FIRE SIMULATION | Базовая читаемость всех действующих экранов, lazy pages и раскрытых объяснений |
| DE/light | METRICS, FIRE SIMULATION | Длинные названия/формулы и тесные comparison columns |
| EN/light | INPUT, SCORES | Язык по умолчанию: поля/шапка и аудит |
| RU/dark | FIRE SIMULATION | Применение темы sticky panel; pixel/contrast assertions остаются в специализированных тестах |

В этой матрице нет 411dp или увеличенного шрифта. Единственная увеличенная UI
проверка — hero title RU/360/1.3/light выше. Дешёвые проверки sp-ролей и контрастности
не являются дополнительными экранными layout-прогонами.

Дополнительные существующие матрицы также подпадают под глобальное правило:

| SIMPLIFY — точные методы/источник | Оставляемый контракт и сценарии; риск |
|---|---|
| FireSimulationStickySummaryRobolectricTest.`comparison matrix at 320dp`, `comparison matrix at 360dp`, `comparison matrix at 411dp` → assertComparisonMatrix | Единственный запуск 360; все текущие status/years cases на RU/light, targeted DE/light для длинных cells и RU/dark для цвета delta, scale 1.0. Сохранить строки, baseline/две колонки, кнопки/count, отсутствие overflow и formatter agreement. Не удалять случаи бизнес-статусов, убирать только пересечение визуальных параметров. Риск потерянных редких layouts принят budget. |
| FireSimulationStickySummaryRobolectricTest.`opaque sticky panel at 320dp`, `opaque sticky panel at 360dp`, `opaque sticky panel at 411dp` → assertStickyPanel; весь класс сейчас имеет default w320dp | Оставить RU/360/1.0 в light/dark: pin к topbar, nav bottom, opaque pixels/insets/corners, no bleed-through после двух scroll, один reset, callback/resetCount и отсутствие leverCalls. Перенести остальные функциональные методы класса на стандарт. Pixel capture здесь — assertion в памяти, не диагностический мусор. 411 не защищает отдельную ветвь P4, исключить. |
| FireRetirementScreenRobolectricTest.`info cards collapse independently in all languages themes and large font`; AuditScoreScreenRobolectricTest.одноимённый метод | Оставить по одному RU/light/360/1.0 запуску каждого экрана: независимое раскрытие двух карточек, full body, 48dp target, contentDescription expand/collapse. Шесть локализованных title/body/labels проверять без полного рендера в LocalizationReleaseTextTest/минимальном semantics-тесте; это перенос assertions, не их удаление. Риск: легко потерять доступность при сокращении циклов. |
| FireRetirementScreenRobolectricTest.`base hero and simulation status texts wrap without overflow across all six languages`; `retirement age row shows short unreachable label in both subtabs across all six languages and themes`; `retirement age row does not clip or overlap on 320dp screens and large font scale across all six languages` | RU/360/light, плюс DE/light для длинных status/age cells и RU/dark только цвет unreachable. Сохранить обе подвкладки, REACHED_NOW/UNREACHABLE/sub-tenth, reachable age, full text, gap/no overlap и короткий unavailable label. Не делать повторов этих статусов по всем темам/масштабам; шесть языков остаются в FireFormatterTest/FireSimulationComparisonFormatterTest. Уникальные label fit/order assertions третьего метода перенести в оставленный age-row метод до удаления 320-обёртки. |
| InputDataScreenRobolectricTest.`hint formulas preserve full text and style without value overlap at 320dp in all languages themes and font scales`; `horizon row displays formula with unified style, main result, and numeric substitution across languages and themes`; `horizon row has no clipping or overlap on narrow screens in all languages` | RU/360/light + DE/light только для formula/horizon; актуальные суммы, formula/source, hint toggle, порядок numeric substitution и no overlap сохранить. Theme style проверить RU/dark точечно на одной formula, без обхода всех языков. Убрать 320/scale1.6. Unique raw invalid/empty/horizon assertions в других методах KEEP; localized strings вынести в дешёвый P6-тест. |
| MetricsScreenRobolectricTest.`metric card formulas are absent when collapsed and wrap completely when expanded` | RU/360/light + DE/light на длинных formulas; оставить collapse/reexpand полного текста, bounds/info target/style. Удалить конфигурационный критерий «минимум 3 формулы обязаны переноситься при 320», сохранив отсутствие clipping. `all category filters sit in one horizontally scrollable row and filter cards` и `results export button is the only one at the bottom and keeps the original summary and share action`: перенести с 411 на стандарт, функциональные assertions KEEP. |
| UiDisclosureStateRobolectricTest (class @Config ru-w320dp-h800dp); InputKeyboardRobolectricTest и InputImeInsetsRobolectricTest (w400dp) | Стандарт 360, все методы KEEP: offsets/restore, item identity, IME и сохранность данных. Для IME сохранить фактические insets 300px и сравнения bounds, не подменять тест статической картинкой. Сами 400/320 не независимые риски. |
| CollapsibleInfoCardRobolectricTest.`collapsed card keeps compact vertical padding and full toggle target`; `large font does not clip the title` | Обе проверки на стандартном viewport, без Box 180dp/scale1.5; сохранить 64dp card/48dp target/click/body assertions в одном сценарии. Второй метод сейчас проверяет isDisplayed/target/body, не реальное отсутствие clipping, поэтому не выдавать его за доказательство layout. Слияние этих assertions допустимо после проверки текста; повышенный scale уже выделен hero title. |
| ScenarioTogglesPanelRobolectricTest.`scenario section headers omit 2_1 and 2_2 badges and align cleanly across all languages` | Geometry RU/light/360, targeted DE/light; сохранить отсутствие 2.1/2.2, выравнивание и active counters. Локализованное содержимое всех шести языков (`scenario descriptions match raised income payments and capped property sale in every language`) — KEEP/перенос в дешёвый тест без полной отрисовки, без потери raised/base income и capped sale. |
| FireRetirementScreenRobolectricTest.`FIRE birth date follows selected app language`; `slider subtitles preserve scenario titles in all six languages`; `base parameters live only in the FIRE subtab and show the base real return in every language`; `active change count and scenario info appear only in Simulation subtab across all languages`; `reset button has accessible touch target, decorative icon, and triggers reset across languages` | Функциональные wiring/base isolation/reset/semantics на RU/360/1.0; собрать все уникальные subtitle/date/count/labels шести языков в дешёвые проверки formatter/strings или минимального компонента. Не сводить локализацию к одной RU строке. Риск: UI может применить simulated вместо base; оставить реальные screen assertions. |

Содержательные локализационные/editor/semantics-тесты могут проверять шесть языков:
например, InputDataScreen invalid horizon, NumberInputField decimal parsing,
FireAccessibility labels. Они не требуют шести layout-обходов пяти экранов.
StatusTextContrastTest полностью KEEP; RU light/dark цветовые интеграции сохранять
как целевые проверки темы. Сокращение status-профилей FinancialConsistencyIntegrationTest
или общих цветов UnifiedStatusColorsRobolectricTest **DEFER**: точного эквивалента
для unavailable Fidelity, 50% net worth, Infinity debt и пиксельных проверок не доказано.

## DEFER: до фактической реализации соответствующего этапа

| Кандидат | Зависимость и обязательная замена |
|---|---|
| FinanceCalculatorTest.`total score weights CFS and caps low CFS`, `total score combinatorial status matches formatted string with specific rounding edges`, `green total score is allowed with neutral cfs score six`; CapitalAndAuditConsistencyTest.`calculated total remains green with neutral CFS at both ends of the neutral interval`; total/cap части FinancialMetricEvaluatorTest.testSavingsRateThresholdsAndScores и zero-expenses теста | FA-06/FA-10: старый агрегатор/cap пока production. После переключения заменить только методические ожидания, сохранить независимые регрессии округления 6.95→7.0, 3.45→3.5, float edge, raw status thresholds и формулы CFS. Не чистить комбинации как «слишком много»: это дешёвая логическая проверка. |
| MetricsScreenRobolectricTest.`MetricsScreen does not display score out of ten badges on metric cards`; FinancialConsistencyIntegrationTest profile/audit/share/export и AuditorAnalysisTest/LocalizationReleaseTextTest ожидания старых экспортов | FA-08/FA-09: будущие N/A/forecast/new assessment и разделение трёх экспортов ещё отсутствуют. Сохранить raw values, locale/currency/plural/disclaimer/assumptions и ACTION_SEND; обновлять только реально изменённую семантику. |
| CapitalAndAuditConsistencyTest.`FIRE start capital equals nonnegative shared Fidelity capital for 1000 seeded inputs`; FinanceCalculatorTest.testFireCapitalInvestableAssetsAndUnsecuredDebts | FIRE-M03/M04: заменить FIRE zero floor/Fidelity equality на signed B0/U и переходы знака по новой спецификации, отдельно сохранить Fidelity/property/debt границы. До реализации НЕ удалять 1000 seeded inputs и не менять ожидания. |
| ProjectionEngineTest.testNoFinancialAssetsKeepTaxZeroEvenWithoutLiquidAssets, testLiquidAssetsWithoutFinancialAssetsKeepZeroCapitalGainsTax; FinanceCalculatorTest.testZeroFinancialAssetsCalculation; F=0 часть CapitalGainsTaxTest.testCapitalGainsTaxCalculationsAndImpact; tax UI integration/assumptions P6 | Исходный аудит до FIRE-M02/M08: при F=0 налог обнулялся. План замены зависимости от текущего F/L сохранял проверки tax=0, r<=0, W=0, cap, invalid/horizon, temporary/deferred и связность engine→metrics→UI/export. Действующие проверки перечислены в TEST-C03. |
| ProjectionEngineTest.testRandomProfilesAgainstBruteForce, testDeficitBudgetMatchesBruteForce, testTrajectoryForDeficitAndBaseProfiles | FIRE-M03–M07: поиск первого допустимого узла и знаковая траектория. Сохранить независимый расчёт, стресс-монотонность и границы. Изменения тестов сценариев зафиксированы в разделе FIRE-M06. |
| FireRetirementScreenRobolectricTest hero/time размещение, отсутствие fire_hero_simulation_badge; FinanceAppRobolectricTest active scenario; sticky summary guards | FIRE-UI-01 после M09: текущее отсутствие старого бейджа/duplicate hero — KEEP уже сейчас. Не предполагать, что будущая горизонтальная строка срока реализована. Добавить RU/360/1.0/light bounds к внутреннему контейнеру; сохранить статусы/message layout, sticky и subtabs. Упрощение конфигураций независимо и допустимо раньше. |

## FA-07: карточки финансового аудита

- Четыре строки отдельной детализации, их заголовок и шкалы удалены с экрана.
  На RU/360 dp проверяются новый заголовок, сохранение общего индикатора и
  действия «Поделиться», отсутствие прежних тегов и шкал, порядок девяти
  карточек, баллы из доменной оценки, секция недоступности и границы текста.
- Проверки заголовка на шести языках используют новые строки. Проверки
  названия нормы сбережений, навигации и Android-ресурсов сохранены.
- Проверки цвета удалённых шкал перенесены на числовой балл в карточке.
  Сохранены проверки дуги общего индикатора, переключателя сценария, цвета
  его параметра и шкалы Fidelity. Проверки диапазона удалённых полос больше
  не применимы, совпадение каждого показанного балла проверяется по доменной модели.

## Инструменты, fixtures и стоимость пропуска

StoreScreenshotsTest — поддерживаемый инструмент выпуска, не завершённая разовая
миграция. Сохранить без изменения механизма opt-in и все существующие результаты:
`GENERATE_STORE_SCREENSHOTS=1 bash ./gradlew testDebugUnitTest --tests com.example.StoreScreenshotsTest --rerun-tasks`.
В TEST-C01 эта команда **не запускалась**. `createAndroidComposeRule<ComponentActivity>()`
создаётся в поле @Rule до входа в test method, `assumeTrue` находится первой строкой
метода: rule/Activity/Robolectric setup выполняется даже при skip; setContent,
ViewModel и генерация PNG — после assume, поэтому массовой генерации нет.
Время skipped test из baseline учитывает этот setup; оно не изолирует стоимость
отдельно rule. Оставить KEEP, если замер не доказывает существенных затрат.

Отдельных fixtures/helper-файлов или одноразовых migration/test tools в app/src/test
и app/src/androidTest не найдено. Вспомогательные private fun находятся в тестовых
классах; текстовый поиск по всем файлам не выявил private fun с единственным
упоминанием. Это эвристика, не доказательство отсутствия неиспользуемого кода.
JUnit @Test/@Before/@After/@Rule вызываются framework: отсутствие прямых callers
не основание удаления. `sampleProgressIndicatorFillPixel`, capturePanel и
assertOpaqueInsets реально питают assertions — KEEP. Диагностические файлы
TypographyLayout (TXT и 320/1.6 PNG) можно исключить вместе с obsolete конфигурациями;
сам inspect/scroll/expanded-formula guard сохранить. Не удалять production helpers,
зависимости, test runner или release-инструмент заодно с очисткой.

## Передача следующему этапу

1. **TEST-C02:** реализовать только независимые DELETE/MERGE/SIMPLIFY из реестра,
   сначала перенос уникальных assertions, затем удаление повторов. Применить
   глобальный budget к остальным функциональным UI-тестам без потери их контрактов.
   Не заявлять process-death coverage или прогноз экономии по сумме XML time.
2. **FA-01–FA-11:** новая спецификация→компоненты→агрегация→профили→summary→переключение→
   UI→методика/N/A→три экспорта→очистка→сквозная проверка. Использовать оставшийся
   эквивалентный тест вместо восстановления удалённых повторов. Новые финансовые
   границы pure JVM; всё содержание шести локалей сохранить.
3. **FIRE-M01–M09:** новая спецификация→налог→signed B0/динамика→границы→поиск→jobLoss→
   график→тексты→аудит. Пересмотреть DEFER только на реализованном коде. Затем
   **FIRE-UI-01** — размещение числового срока; не смешивать с текущей очисткой.
4. **TEST-C03:** после фактического завершения указанных этапов закрыть DEFER,
   обновить этот реестр точными удалениями/переносами и сопоставимым полным замером.
   Разделить эффект TEST-C02/03 и изменение числа тестов в FA/FIRE. Обычные gates
   AGENTS.md остаются прежними; gate TEST-C01 выполняет оркестратор.

В Git не включать XML, PNG, логи, init scripts и временные измерительные скрипты.
Никакие release APK, эмуляторы, screenshots opt-in или mutation testing для аудита
не запускались. Числа и поведение пользователя не изменены.


## TEST-C02: выполненная очистка до функциональных изменений

27.11.2026. Повторно проверены тела тестов и действующие P3–P7: ветвь нулевого
cash flow зависит от знака, не абсолютного дохода; nominal=100/inflation=2.5 и
обход шагов совпадают; выбранный FIRE subtab хранится в rememberSaveable;
Fidelity percent в обоих цветовых тестах выбирается одинаково, а остающийся
UnifiedStatusColors дополнительно проверяет все статусы, темы и пиксель полосы.
Формулы, налоги, старый агрегатор, сценарии, production UI и все DEFER сохранены.

### Применённые DELETE/MERGE

| Изменение | Остающаяся защита и перенос assertions |
|---|---|
| Удалён ExampleInstrumentedTest.kt | Единственный assert сравнивал BuildConfig.APPLICATION_ID с targetContext.packageName. Повторный поиск класса/метода и connected-test invocation не нашёл самостоятельного smoke-процесса. MainActivityRobolectricTest сохраняет запуск Activity; это не device smoke. Runner и зависимости сохранены, APK identity/device checks выпуска остаются обязательными. |
| Удалён RU-only `when cashFlow is zero MetricsScreen displays income equals expenses subtitle` | `zero cash flow subtitle says income equals expenses in every language` сохраняет RU и ещё пять языков, отсутствие negative subtitle. |
| Два теста максимальной доходности MainViewModel → `every return slider step changes metrics at maximum nominal return` | Перенесён `steps > 0`; сохранены maxValue=0, все положения обеих сеток (Double и Float UI), точная delta/realReturn, монотонность, неизменность base metrics/input. |
| Два zero-cash-flow теста AuditorAnalysis → `zero cash flow stays negative with a warning and explanation in every language` | Сохранены явный NEGATIVE, negative/not neutral/not positive, ⚠️, пояснения шести языков; перенесено RU «доходы равны расходам» ignoreCase. |
| Два parseDouble-only метода NumberInputField → DecimalInputParsingTest | Все 18 assertions перенесены дословно: пустые/sign-only строки, grouped numbers, оба разделителя, fallback и cap. UI input/focus/cursor/JPY тесты остаются Robolectric. |
| Два маршрута FinanceApp → `selecting Simulation survives short and multiple main tab switches` | Сохранён короткий Input→FIRE round trip и затем Metrics→Scores→Input→FIRE; проверки selection/content/base absence стоят на обоих возвратах. Trajectory отсутствует; обратный маршрут, active slider/scenario, recreation и scroll restoration не удалены. |
| Удалён `fidelity progress value uses the same readable text color as the metric` | `fidelity value percent and progress bar share exact status color across statuses and themes` сохраняет selector процента, NEGATIVE/NEUTRAL/POSITIVE, обе темы, цвет текста и пиксель fill. |
| CollapsibleInfoCard: два geometry/large-font метода → один стандартный geometry-тест | Сохранены card displayed, 64dp height, 48dp toggle, body absent/click/full body/displayed. Старый large-font метод не измерял clipping. Реальные длинные локализованные title/body/expand/collapse/independence перенесены в новый минимальный component semantics-тест шести языков. |
| FIRE: удалена 411dp hero-обёртка | Одна 360dp обёртка проверяет 1.0 и единственный целевой UI scale 1.3: реальную ширину, полный текст, line extents, отсутствие height overflow/ellipsis, soft wrap, видимый subtitle. Удалены лишь конфигурационные требования >1 строки на 1.6 и Int.MAX_VALUE как детали реализации. |
| FIRE age-row: два метода → `retirement age rows fit both subtabs with long labels and themed unreachable color` | Перенесены точный label, label height/width fit; добавлена проверка его ellipsis/line extents. Сохранены обе подвкладки, UNREACHABLE/короткий label, reachable age/REACHED_NOW, value fit/ellipsis, two-column gap и цвет unreachable. |
| Sticky summary: шесть width-обёрток → две 360dp | Сохранены comparison cases, pin/insets/corners/opaque pixels, два scroll/no bleed-through, reset callbacks, no lever calls и ровно одна панель/reset. |

Необязательные TXT/PNG hero title и typography удалены: повторный поиск нашёл
только writer в самих тестах, действующего consumer или документированной команды
для этих артефактов нет. Layout assertions остаются; сообщения при падении содержат
контекст/размеры/текст. CapturePanel/sampleProgressIndicatorFillPixel и pixel assertions
сохранены. StoreScreenshotsTest и opt-in команда не изменены, генерация не запускалась.
Не обнаружено production-инструмента, требующего отдельного решения об удалении.

### Фактический UI budget и число конфигураций

Ниже считается профиль параметров **на контракт/обход**, отдельно от числа @Test.
Статусы, значения, страницы lazy-list, повторные expand/collapse и действия не
считаются дополнительными визуальными конфигурациями и сохраняются внутри профиля.
У обеих FIRE подвкладок отдельно указаны экранные обходы общей typography-матрицы.

| Проверка | До | После | Остающиеся параметры/риск |
|---|---:|---:|---|
| TypographyLayout — экранные обходы | **180** | **8** | RU/light: INPUT, METRICS, SCORES, FIRE, SIMULATION; DE/light: METRICS; EN/light: INPUT, SCORES. Все lazy pages, раскрытые explanations, >=12sp, no overflow/ellipsis и завершение scroll сохранены. |
| Hero title | 4 | 2 | RU/360/light, scale 1.0/1.3; один проблемный компонент. |
| FIRE info cards | 12 | 1 | RU/360/1.0/light, независимость двух карточек и accessibility. |
| Audit info cards | 12 | 1 | То же; шесть локалей проверяются общим компонентом. |
| Audit breakdown | 24 | 1 | RU/360/1.0/light; четыре строки, current value, score/progress, gaps и полный heading сохранены. |
| FIRE status wrapping | 6 | 2 | RU и DE/light; REACHED_NOW, UNREACHABLE, sub-tenth и обе подвкладки. |
| FIRE age-row, два прежних метода | 12 + 12 | 3 | RU/light, DE/light, RU/dark, обе подвкладки и прежние состояния; geometry уникального старого метода перенесена. |
| Sticky comparison, все width-обёртки | 108 | 3 | RU/light, DE/light, RU/dark; **7 cases в каждом профиле: 756 → 21** проверок таблицы. |
| Sticky opaque, все width-обёртки | 108 | 2 | RU/light и RU/dark, реальные разные цвета пикселей. |
| Input hint formulas | 24 | 3 | RU/light, DE/light, RU/dark; обе подсказки, full formula/style/source/value и порядок. |
| Input horizon formula/style | 12 | 3 | RU/light, DE/light, RU/dark; dynamic birth date, нулевой/исчерпанный horizon сохранены. |
| Input horizon geometry | 6 | 2 | RU и DE/light; title/formula/value/substitution, fit и отсутствие overlap. |
| Metrics expanded formulas | 6 | 2 | RU и DE/light; все 9 карточек, collapsed/re-expanded, style/bounds/fit/ellipsis. Удалён только критерий «>=3 формулы обязаны переноситься при 320dp». |
| Scenario section geometry | 6 | 2 | RU и DE/light; отсутствие 2.1/2.2, alignment/counters. Содержимое четырёх headers всех шести языков перенесено в существующий component-localization тест описаний. |
| CollapsibleInfoCard geometry | 2 | 1 | RU/360/1.0; отдельно 6 языков в минимальной content/semantics проверке без visual matrix. |
| FIRE date, subtitles, base parameters, active count, reset, selector labels | По 6 | По 1 | Wiring/base isolation/колбэки/48dp/semantics на RU; тексты всех шести языков в LocalizedUiTextTest, даты в FireFormatterTest, числа/статусы/units в прежних formatter-тестах. |

Исправлена арифметическая описка таблицы TEST-C01: 3 widths × 3 scales × 2 locales ×
2 themes × 5 screens = **180**, не 540. Исходный код подтверждает 180.
Вместо десяти предложенных общих обходов оставлено восемь: дополнительные
DE/SIMULATION и RU/dark/SIMULATION уже защищены специализированными sticky tests.
Новых 411dp-прогонов не добавлено: отдельного незащищённого риска не найдено.

Проверены все UI-классы, включая остальные Robolectric tests и TypographyTest:
явные/неявные обычные viewport заменены на 360×800, в том числе IME/keyboard,
UiDisclosure, navigation/restoration, NumberInputField и цветовые интеграции.
UI width 320 и меньше, scale 1.5/1.6/2.0+ из обычных проверок исключены; единственный
повышенный UI scale — hero 1.3. Дешёвый Typography Density/sp остаётся 1.0/1.3.
LaunchTheme сохраняет все API 24/26/27/35 resource-ветви и обе системные темы.
Контрастность, status profiles и обе темы цветовых тестов сохранены, а не заменены
общим layout-тестом. Для цветового cross-tab теста перед нажатием selector добавлена
прокрутка: на 360dp после осмотра графика lazy-list уже не компонует selector.
Это адаптация навигации fixture, assertions и production UI не изменены.
FireScrollState прокручивает к следующей карточке графика: при 800dp parameters уже
помещаются без scroll. Положительная позиция, видимость parameters, обе независимые
позиции и точное сохранение после восстановления остаются. FireSubtabRecreation
явно использует EN/360/1.0: его прежние EN expected strings не изменены, это одна
конфигурация риска восстановления контента языка по умолчанию, без layout-матрицы.

Шесть языков сохраняют минимальные content/editor/accessibility проверки:
NumberInputField, Input invalid horizon, Metrics unavailable/zero cash flow,
Scenario descriptions и FireAccessibility — именованные самостоятельные риски,
не полная визуальная матрица. LocalizedUiTextTest фиксирует полные исходные labels,
состав/порядок scenario factors, suffixes и count(3) без Android/Compose. Production
собирает subtitles одинаковой ветвью для каждого AppStrings; RU screen assertions
сохраняют проверку сборки/принадлежности карточке, pure таблица — все исходные тексты.
Полный assumptions/disclaimer и expand/collapse labels проверяются на общем
CollapsibleInfoCard во всех языках; на двух реальных экранах остаётся wiring.

### Проверки и измерения TEST-C02

Финальный запуск: **27.11.2026, 12:07:31–12:09:56 UTC**, Temurin 21.0.13,
тот же wrapper 9.3.1, Linux, кешированные SDK/dependencies и прогретый daemon;
другие сборки параллельно не запускались. Команда:
`bash ./gradlew testDebugUnitTest --offline --console=plain --no-configuration-cache --init-script /tmp/test-c02-2loyzkku/force-test.gradle`.
Скрипт с теми же outputs.upToDateWhen/doNotCacheIf и System.nanoTime, что в C01,
применён только к :app:testDebugUnitTest; GENERATE_STORE_SCREENSHOTS удалён из
окружения. Ни clean, ни --rerun-tasks, ни постоянные изменения Gradle не применялись.
Компиляция изменённых тестов выполнена отдельно перед замером.

| Показатель | TEST-C01 | TEST-C02 |
|---|---:|---:|
| JVM @Test в исходниках | 330 | 320 |
| JUnit XML cases / classes | 333 / 43 | 323 / 44 |
| Выполнено успешно | 332 | 322 |
| Skipped | 1 | 1 — прежний opt-in StoreScreenshotsTest |
| Failures / errors | 0 / 0 | 0 / 0 |
| Wall time subprocess, time.monotonic | 212,961 с | **144,973 с** |
| Интервал задачи, System.nanoTime | 209,998 с | **143,239 с** |
| Gradle | 1 executed, 29 up-to-date | 1 executed, 29 up-to-date |
| Android instrumentation @Test (отдельно от JVM) | 1 | 0 |

Дополнительный класс — дешёвый LocalizedUiTextTest, а не новая UI-матрица.
Все 44 финальных XML имеют mtime внутри измеренного запуска; totals сверены по
XML, единственный skipped case — captureLocalizedStoreScreenshots. Свежие XML,
metadata/measure.json и логи сохранены в /tmp/test-c02-2loyzkku вне Git.
Для C01 использованы сохранённые /tmp/test-c01-d5n02gu4/summary.json, metadata.json
и gradle.log с указанным исходным временем. Найденные перед C02 XML с timestamp
24.11 — кешированные старые результаты; они **не использованы** как новый baseline.

В этой сопоставимой паре wall time сократился на **67,988 с (31,9%)**.
Это одиночные прогоны, не статистическая оценка ускорения. Время отдельных классов
ниже взято из XML, не суммируется для вычисления wall time; часть классов не ускорилась.

| Класс | XML time C01, с | XML time C02, с |
|---|---:|---:|
| TypographyLayoutRobolectricTest | 23,254 | 8,845 |
| FireSimulationStickySummaryRobolectricTest | 24,827 | 3,001 |
| FireRetirementScreenRobolectricTest | 18,690 | 5,375 |
| AuditScoreScreenRobolectricTest | 20,706 | 9,910 |
| InputDataScreenRobolectricTest | 15,534 | 14,585 |
| MetricsScreenRobolectricTest | 11,116 | 12,073 |
| UnifiedStatusColorsRobolectricTest | 24,760 | 23,340 |

Дополнительно действительно выполнены:

- `:app:compileDebugUnitTestKotlin :app:compileDebugAndroidTestKotlin --offline --console=plain`
  через bash ./gradlew — BUILD SUCCESSFUL; имя androidTest-задачи подтверждено Gradle,
  после удаления единственного instrumentation-файла она имеет **NO-SOURCE**.
  Это не запуск на устройстве; runner/dependencies не удалены.
- Узкий прогон десяти затронутых screen/layout/IME/color suites: 61 case, сначала
  один сбой fixture (selector после scroll на 360dp), затем исправлен подготовительный
  scroll без удаления assertions. Первый полный измеренный запуск: 323 cases,
  319 успешных / 3 failed / 1 skipped за 137,123 с; выявлены только вышеописанные
  предпосылки fixture о scroll и EN. Этот запуск не выдан за зелёный результат.
- После адаптации — FireScrollStateRobolectricTest, FireSubtabRecreationRobolectricTest,
  ScenarioTogglesPanelRobolectricTest: **5/5 успешно**, BUILD SUCCESSFUL за 48 с
  вместе с компиляцией. MainViewModelRobolectricTest: **18/18 успешно**, 41 с вместе
  с компиляцией; обе сетки slider positions сохранены. Затем весь финальный набор
  запущен заново без фильтров и прошёл, как показано в таблице.
- `git diff --check` и статическая сверка области diff, включая untracked файлы:
  только app tests и этот реестр. Исходники финансовых формул/налогов, persistence,
  scenario math, contrast и StoreScreenshots tests дополнительно сравнены побайтово
  с началом задачи и не изменены. Обычных qualifiers/Box width <=320 и массовых
  scale 1.3/1.6 либо scale >=2 не осталось.

Сам gate оставлен оркестратору согласно заданию; orchestrator и его тесты/логи
не изменялись и не запускались. Device instrumentation, эмуляторы, opt-in store
screenshots, release build, commit/push и изменения Git-истории не выполнялись.
Поддержка устройств/языков и пользовательские числа не изменены. Остаточный риск —
осознанно сокращённая широта визуальных сочетаний; функциональные assertions,
численные границы, локализация и семантика сохранены перечисленными проверками.


### Переключение оценки в FA-06

- Синтетические проверки весов `25/15/15/45` и ограничения по КФС заменены проверками четырёх групп, нормализации и ограничения по отрицательному капиталу в `FinancialAssessmentAggregationTest`. `FinancialAssessmentProfilesTest` проверяет независимые числа FA-04 непосредственно через `FinanceCalculator`. Старые итоги каждого профиля сохранены в [отчёте FA-04](financial-assessment-validation.md).
- Комбинаторная проверка согласованности отображения и статуса перенесена в тест агрегатора и покрывает все 11⁴ комбинаций целых баллов групп. Проверки цвета и отображения на границах 3.45 → 3.5, 6.95 → 7.0 и точном 3.5 сохранены. Для последней границы используется набор 0/2/6/6, сумма которого в `Double` даёт 3.4999999999999996.
- В отдельной фикстуре `FinanceCalculatorTest` итог изменился с 6.7 до 6.8 за счёт денежного потока, чистого капитала и Fidelity в новых группах. В `CapitalAndAuditConsistencyTest` прежние 8.2 при КФС 2.0, 3.0 и 4.99 стали соответственно 8.3, 8.4 и 8.7, поскольку Fidelity различает эти объёмы капитала. Синтетический пример с умеренными компонентами 8/9/8/6 давал 7.3, те же баллы групп дают 7.6 после новых весов и HALF_UP. При нулевых расходах прежние баллы КФС 10, 2 и 0 заменены на недоступность. Проверки исходных значений КФС, запаса месяцев и их raw-статусов сохранены.

### FIRE-M06. Потеря работы

- Мгновенное уменьшение чистого капитала на 1 200 000 ₽ в основной фикстуре и на
  1 440 000 ₽ при повышении зарплаты заменено нулевым изменением на старте.
  Покрыты границы резерва, исходный долг и восстановление потока на втором году.
  В наборе из 14 сценариев разница в 1 728 000 теперь проверяется на первом году.
- Проверка совместного влияния наследства, продажи и крупной траты сохраняет
  прежние суммы. Разница чистого капитала в 86 400 $ из-за потери работы исключена
  из стартовых ожиданий. Первый год при нулевой доходности проверяется по расходам.
- В стандартном профиле США потеря дохода в 72 000 $ учитывается в первом году.
  Срок при потере работы меняется с 26,84 на 26,72 года, вместе с крупной тратой
  с 28,12 на 28,08 года. Знаковый остаток −31 720,14 $ после обоих стрессов
  проверяется в движке. График отображает его как ноль до FIRE-M07.

## TEST-C03. Финальная очистка

В журнале очереди FA-01–FA-11, FIRE-M01–M09 и FIRE-UI-01 имеют успешные gate.
FIRE-M09 отмечен как ручная задача с успешным gate. Кандидаты из исторического
раздела DEFER повторно сверены с кодом после FIRE-UI-01 и обеими методиками.

| Кандидат | Состояние после сверки и остающаяся защита |
|---|---|
| Четыре компонента, старый cap по КФС, полосы детализации | FA-06 заменил старый агрегатор, FA-07 убрал отдельный блок и его положительные layout-ожидания, FA-10 удалил девять устаревших строк во всех локалях. `FinancialAssessmentCalculatorTest` и `FinancialAssessmentProfilesTest` проверяют девять шкал, порядок, веса, пороги и недоступность. `FinancialAssessmentAggregationTest` защищает нормализацию, покрытие, cap по отрицательному капиталу, отсутствие cap только из-за низкого КФС, округление 3,45 → 3,5 и 6,95 → 7,0, точную границу 3,5 и 11⁴ комбинаций. `AuditScoreScreenRobolectricTest` проверяет отсутствие удалённых полос и отдельного блока, а также текущие карточки. Шкала Fidelity и цветовые проверки используются в текущем UI. |
| Нулевые знаменатели, постоянные статусы исходных метрик, экспорты | `FinancialMetricEvaluatorTest`, `FinanceCalculatorTest` и `FinancialConsistencyIntegrationTest` сохраняют сырой КФС, запас месяцев, пороги и цвета, в том числе нулевой поток и долг без активов. После EXP-03 `FinancialMetricEvaluatorTest` и `FinancialAssessmentCalculatorTest` защищают новый зелёный порог 70% и соседние значения всех границ шкалы. `CapitalAndAuditConsistencyTest` проверяет совпадение зелёного статуса с порогом долга 30% в EUR и JPY, включая точность на крупных суммах. `LocalizationReleaseTextTest` проверяет новые формулировки в шести локалях и трёх экспортах. `MetricsScreenRobolectricTest` сохраняет сумму резерва, N/A и отсутствие оценочных бейджей на экране метрик. `FinancialAssessmentExportTest` и `AuditorAnalysisTest` сохраняют формат и состав трёх базовых отчётов на шести языках, денежную точность, суммы ниже половины иены и неверную дату рождения. Интеграция с реальным share intent и базовыми данными под активной симуляцией остаётся в `AuditScoreScreenRobolectricTest`. |
| FIRE, обрезанный до неотрицательного Fidelity, и игнорирование долга | FIRE-M03 и M09 заменили прежнее равенство проверками знаковой позиции на 1000 профилей, отдельного вычета стрессового долга и учёта оставшегося имущества после продажи. `CapitalAndAuditConsistencyTest` и `FinanceCalculatorTest` защищают отдельную формулу Fidelity, покрытый и непокрытый долг, контрольные сроки и переходы достижимости. |
| Налог независимо от состава текущих активов | FIRE-M02 заменил старые ожидания. `CapitalGainsTaxTest` проверяет независимость цели и налога от структуры активов при фиксированном сроке, временные расходы и путь от движка до экспорта. При нулевых финансовых и положительных ликвидных активах ставка 20% даёт положительную эффективную ставку и повышает цель относительно ставки 0% в тот же момент модели (EXP-02). `ProjectionEngineTest` защищает нулевой налог при отсутствии прироста или расходов, ставки, ограничения и согласованность расчётов. `FinanceCalculatorTest` и `FinancialConsistencyIntegrationTest` сохраняют граничные случаи исчерпания активов и поля налога. Тексты и допущения FIRE-M08 покрыты `LocalizationReleaseTextTest`, `AppLanguageTest` и экспортными тестами. |
| Старые ожидания потери работы и обрезанная траектория | FIRE-M04–M07 уже заменили ожидания. `ProjectionEngineTest` и `FireSignDynamicsTest` защищают переходы знака, границы доходности, первую допустимую сотую до конца горизонта с независимым перебором и согласованность траектории. `ScenarioSimulationTest` сохраняет монотонность стрессов, первый год без дохода, восстановление потока, совместную крупную трату и долг, все 14 сценариев, восстановление и изоляцию базы. `FireTrajectoryChartTest` и `FireAccessibilityRobolectricTest` защищают интерполяцию и доступное представление отрицательных значений. |
| Старый бейдж, hero и навигация FIRE | Отсутствие старого бейджа и второй итоговой карточки по-прежнему проверяют `FinanceAppRobolectricTest`, `FireRetirementScreenRobolectricTest` и `FireSimulationStickySummaryRobolectricTest`. Сохранены проверки вариантов со сценариями, ползунками и их комбинацией. FIRE-UI-01 проверяет границы и вертикальное выравнивание числового срока в RU/360 dp/1,0/light. Отдельные проверки защищают статусные сообщения, обе подвкладки, восстановление прокрутки, sticky summary, единственный сброс, непрозрачность, темы и семантику. |

### Удаления и переносы

- Удалён `ScenarioSimulationTest.testFormatCheckboxesBadge` и две проверки
  дробного счётчика чекбоксов из `LocalizationFormattersTest`. Поиск вызовов
  `formatSimulationBadge`, `formatCheckboxesCount` и `checkboxPluralForms` в
  коде приложения нашёл только цепочку форматирования снятого бейджа.
  Тесты отсутствия бейджа и проверки категорий множественного числа остались.
  Действующий счётчик `fireSimChangesCount` проверяется для сценариев и их
  комбинации с ползунками на FIRE и на шести языках в `LocalizedUiTextTest`.
  Проверки активных единиц, дробных сроков и плюралов
  остаются в `LocalizationFormattersTest` и FIRE formatter-тестах.
- В сценарий `AuditScoreScreenRobolectricTest` с активной симуляцией и всеми
  тремя экспортами перенесены две отдельные проверки того же аудита на
  стандартной конфигурации. Сохранены отсутствие старой иконки, единственная
  кнопка заключения, текст, принадлежность карточке, действие, минимум 48 dp
  и исходные проверки её положения относительно всех строк и низа карточки.
  Отсутствие общего экспорта подтверждается и после прокрутки до дисклеймера.
  Отдельный тест Metrics сохранён для геометрии последней кнопки списка.
- В `FinancialAssessmentProfilesTest` один и тот же расчёт на 16 профилях
  теперь выполняется одним проходом. Сохранены порядок компонентов и групп,
  диапазон каждого балла и все ожидаемые значения контрольных профилей.
- Проверка точной русской формулировки недостижимого FIRE перенесена из
  `AuditorAnalysisTest.testExportSummaryUsesUnreachableFireText` в
  проверку доступности цели в том же классе. Она сохраняет исходный сценарий
  с подменённым статусом при числовом сроке достижимой проекции и проверяет
  всю строку. `FinancialAssessmentExportTest` отдельно проверяет реальные
  статусы расчёта в двух числовых отчётах на всех языках.
- Удалены четыре неиспользуемых импорта в `FinanceCalculatorTest` и
  `UnifiedStatusColorsRobolectricTest`. Проверки цветов и пикселей Fidelity,
  gauge и сценариев сохранены. Поиск ссылок и настроек запуска не выявил
  оставшихся test-only fixtures или отдельных инструментов для удаления.

Новые Robolectric-тесты FA и FIRE сверены с бюджетом. Базовый обход всех
пяти экранных состояний остаётся RU/360 × 800 dp/1,0/light. DE и EN используются
в целевых проверках, RU/dark защищает цвета и непрозрачность. Повышенный
масштаб 1,3 используется для отдельной проверки заголовка hero. Ширина
подсказок ввода в компонентном тесте составляет 300 dp с учётом отступов
стандартного viewport 360 dp. Проверки шести языков покрывают содержание,
экспорты и семантику. В полных прогонах интерфейса сохранены отдельные риски
плашки при недоступности, изоляции базового балла и экспорта при симуляции,
навигации и восстановления. Цветовые тесты и проверки исходных статусов
оставлены на своих уровнях, как предусмотрено соответствующим DEFER.

### Число тестов по этапам

Подсчитаны аннотации `@Test` в app/src/test в снимках Git и в рабочем дереве.
JUnit XML отдельно учитывает повторные исполнения тестов на нескольких SDK.

| Снимок | Методы JVM/Robolectric | Изменение к предыдущему снимку |
|---|---:|---:|
| TEST-C01, `902434a` | 330 | — |
| TEST-C02, `52d6474` | 320 | −10, первая очистка |
| FA-11, `4cb166d` | 411 | +91, финансовая оценка |
| FIRE-M09, `798d161` | 454 | +43, модель FIRE |
| FIRE-UI-01, `73792ae` | 455 | +1, компоновка hero |
| TEST-C03, рабочее дерево | 450 | −5, финальная очистка |

TEST-C02 отдельно убрал один instrumentation smoke-тест. Разница в количестве
методов между TEST-C02 и TEST-C03 включает +135 в FA/FIRE/FIRE-UI и −5 в финальной
очистке. Из пяти методов TEST-C03 один покрывал снятый бейдж, четыре объединены
с остающимися проверками. Классов в TEST-C03 до и после изменений 50.

### Проверки и замеры TEST-C03

Оба полных прогона выполнены 30.11.2026 на Linux, Temurin 21.0.13 и wrapper
9.3.1, с кешированными зависимостями и SDK, без параллельной сборки Gradle.
У обоих одинаковая команда без фильтра тестов:

```bash
bash ./gradlew testDebugUnitTest --offline --console=plain --no-configuration-cache \
  --init-script /tmp/test-c03-uGfDpFOr/force-test.gradle
```

Временный init script принудительно выполнял только `:app:testDebugUnitTest`
и измерял её интервал через `System.nanoTime`. Время всего процесса измерялось
через `time.monotonic`. Скомпилированные зависимости были актуальны до замеров.
`GENERATE_STORE_SCREENSHOTS` исключён из окружения обоих запусков.

Целевой прогон восьми изменённых или связанных классов прошёл 104/104. После
уточнения проверки подменённого статуса FIRE отдельно повторены
`AuditorAnalysisTest` и `FinancialAssessmentExportTest`, 24/24. Прерванный
промежуточный полный запуск исключён из замеров, он использовал предыдущий
вариант проверки экспорта.

| Показатель | До TEST-C03 | После TEST-C03 |
|---|---:|---:|
| Интервал прогона, UTC | 15:42:44–15:46:29 | 15:51:25–15:54:34 |
| JUnit XML, случаи / классы | 458 / 50 | 453 / 50 |
| Успешно | 457 | 452 |
| Штатно пропущено | 1 | 1 |
| Падения / ошибки | 0 / 0 | 0 / 0 |
| Время всего процесса, с | 225,814 | 189,669 |
| Интервал тестовой задачи, с | 221,893 | 187,529 |
| Время `AuditScoreScreenRobolectricTest` по XML, с | 16,022 | 10,658 |
| Gradle, выполнено / актуально | 1 / 29 | 1 / 29 |

В этой паре полных запусков разница составила 36,144 с (16,0%) по времени
всего процесса. Это сравнение двух единичных замеров. Сумма времени классов
из XML не используется для подсчёта общего времени.

Все 50 XML в каждом замере созданы во время соответствующего запуска. Сверка
имён случаев показала ровно пять описанных удалений методов и наличие теста
FIRE-UI-01 в обоих отчётах. Единственный штатный пропуск в обоих прогонах —
`StoreScreenshotsTest.captureLocalizedStoreScreenshots`. XML, HTML, логи и замеры
сохранены вне репозитория в `/tmp/test-c03-uGfDpFOr/before` и
`/tmp/test-c03-uGfDpFOr/after-final`. Отчёт последнего полного запуска также
доступен в `app/build/reports/tests/testDebugUnitTest/index.html`.

`git diff --check` и сверка области изменений пройдены. Изменения ограничены
тестами приложения и этим реестром. Эмулятор, выпуск APK и генерация скриншотов
в эту проверку не входили. Gate запускает оркестратор.

### Сокращение допущений FIRE в экспорте

Проверки наличия полного текста в трёх отчётах заменены проверкой отсутствия
подробных абзацев в `FinancialAssessmentExportTest` на всех шести языках.
На прежнем коде она падает на формуле B0. Проверки кратких допущений и
дисклеймера в отчётах сохранены. Полный текст для экранов по-прежнему проверяет
`LocalizationReleaseTextTest`, включая формулы и налоговые пояснения.

### EXP-04. Денежный поток

`CapitalAndAuditConsistencyTest` по-прежнему проверяет статус и группу аудита для каждого показателя на 100 профилях во всех шести языках. Для денежного потока проверяется точная иконка по знаку суммы, включая ✅ в нейтральной группе. `AuditorAnalysisTest` проверяет весь текст о профиците, его место в экспорте и отсутствие бюджетного риска или сильной стороны в кратком выводе при норме 3%.

Уменьшение балла потока на один пункт снижает балл группы бюджета на 0,2 и неокруглённый итог на 0,05 при доступности всех групп. В таблице приведены ожидания, изменившиеся из-за новой шкалы.

| Фикстура | Балл потока | Балл группы бюджета | Неокруглённый итог | Округлённый итог |
|---|---:|---:|---:|---:|
| Демо, 20% | 8 → 7 | 7,2 → 7 | 6,75 → 6,70 | 6,8 → 6,7 |
| `average45` и варианты доходности | 9 → 8 | 8,2 → 8 | 8,65 → 8,60 | 8,7 → 8,6 |
| `invalidBirthDate45` | 9 → 8 | 8,2 → 8 | 8,85 → 8,80 | 8,9 → 8,8 |
| `mortgage40` | 9 → 8 | 8,2 → 8 | 7,05 → 7,00 | 7,1 → 7,0 |
| `mortgage40_liquidOnlyReserve` | 9 → 8 | 8,2 → 8 | 6,30 → 6,25 | 6,3 → 6,3 |
| `property50` | 8 → 5 | 5,6 → 5 | 5,15 → 5,00 | 5,2 → 5,0 |
| `highIncome40` | 8 → 5 | 5,6 → 5 | 4,60 → 4,45 | 4,6 → 4,5 |
| `noAssets30` | 8 → 6 | 6,4 → 6 | 3,35 → 3,25 | 3,4 → 3,3 |
| `negativeNetWorth40` | 9 → 8 | 8,2 → 8 | 3,05 → 3,00 | 3,1 → 3,0 |
| `debtsWithoutAssets40` | 9 → 8 | 8,2 → 8 | 2,05 → 2,00 | 2,1 → 2,0 |

### EXP-05. Состав демо-резерва

На демо-данных первого запуска резерв снижается с 55 000 $ до 15 000 $, запас — с 11,458333… до 3,125 месяца. Оба показателя группы резерва переходят в нейтральную категорию, их баллы снижаются с 9 до 7. При полном покрытии неокруглённый итог снижается на 0,50 и в контрольном примере для возраста 38 лет составляет 6,20. Округлённый итог меняется с 6,7 до 6,2.

`FinanceCalculatorTest` сравнивает оба режима и проверяет равенство остальных метрик, компонентов оценки и траектории FIRE. `AuditorAnalysisTest` проверяет нейтральные тексты о резерве во всех шести языках. Проверки экранов в RU подтверждают сумму, запас месяцев, источник резерва и баллы карточек. В прежних проверках суммирования активов, КФС и доступности при дробных расходах в иенах включение финансовых активов задано явно, исходные ожидания сохранены.

Тесты хранилища и `MainViewModel` различают чистые настройки, явно сохранённые значения и старое хранилище без ключа. Они проверяют отсутствие перезаписи пользовательских данных при чтении старых настроек, однократное уведомление при установке и сохранение режима после смены валюты и языка, пересчёта и сброса симуляции.

### EXP-10. Контроль действующих тестов — 06.12.2026

Обычный прогон JVM/Robolectric после генерации снимков выполнил 470 тестов успешно. Единственный пропуск — `StoreScreenshotsTest`, требующий opt-in. Контрольные суммы и время изменения всех 30 PNG совпали до и после обычного прогона.

- `FinancialAssessmentAggregationTest` подтвердил недоступность итога при 70% и доступность при 75%. `FinanceAppRobolectricTest`, `FinancialAssessmentExportTest` и `FinancialAssessmentSummaryGeneratorTest` подтвердили нейтральную плашку и скрытую шкалу, раскрытие причины в числовых отчётах и отсутствие сильных сторон и рисков в кратком заключении при недоступном итоге.
- `FireFormatterTest` подтвердил срок до десятых без лишнего нуля и целевой капитал в целых денежных единицах. `AuditScoreScreenRobolectricTest` подтвердил выравнивание заголовка методики и работу раскрытия. Выравнивание также проверено на RU PNG. Расчёт с фиксированной датой `2026-11-02` приведён в [сверке релиза](release-prep-1.0.3.md#exp-10-финальная-сверка--06122026).
