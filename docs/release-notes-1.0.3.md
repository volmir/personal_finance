# Personal Finance & FIRE Audit 1.0.3

Draft for future manual publication. The final release build and the manual device check are pending. Version: `1.0.3`, versionCode: `4`. Changes since `v1.0.2`.

## English

This update improves navigation, data entry and the presentation of financial results.

- Keyboard navigation supports moving between fields and completing entry. Lower input fields remain accessible while the keyboard is open; decimal input handling is improved.
- Scroll positions, audit filters and expanded hints are retained when switching tabs. FIRE and Simulation keep separate scroll positions.
- Metrics and Analysis are more compact and readable. Formulas, model assumptions and the disclaimer expand on tap; the assets and real-return formulas are available in the input hints.
- A pinned simulation panel compares time to FIRE and retirement age with the base calculation, shows the time change and counts active adjustments. Reset remains available in the panel.
- FIRE durations and projected ages use tenths of a year without unnecessary trailing zeros. Small positive durations that round to zero have a separate label. Dates use the interface language.
- Improved chart and slider accessibility descriptions, typography, button states and launch appearance in the dark theme.
- Corrected scenario wording and translations in all six languages. The score export includes a brief assessment, and exported reports use the localized app name and a model-assumptions icon.

This version groups eight weighted indicators into budget, reserve, debt and capital, and shows real return separately. The FIRE projection accounts for the investable starting position and any uncovered deficit, then searches for the first feasible retirement point in 0.01-year steps. Simulation adjustments apply only to the FIRE projection. The audit and exports use the saved base inputs.

### Changes after expert review

- The FIRE tax estimate applies to the share of future retirement expenses financed by gains, regardless of how current assets are split between liquid and financial assets (EXP-02).
- Net worth turns green at 70% of positive total assets, matching the debt ratio threshold of 30%. Positive net worth scores 6 to 10, with steps at 55%, 70%, 85% and 95%. Zero scores 5 and negative net worth scores 0 (EXP-03).
- Positive cash flow uses the savings rate scale. A surplus is neutral through a savings rate of 20% and positive above 20%. Zero and negative cash flow remain negative (EXP-04).
- The emergency reserve uses liquid assets by default on new installations. Existing users retain their reserve setting (EXP-05).
- FIRE target capital and amounts on the capital trajectory are rounded HALF_UP to whole currency units for display. The target in the export uses the same format (EXP-06).
- The total score requires at least 75% coverage. Scores with coverage below 100% are marked partial. When insufficient coverage makes the total unavailable, the Analysis screen and numeric exports show the actual and required coverage (EXP-11).
- The methodology heading aligns with the brief conclusion on the Analysis screen (EXP-12).
- Removed two duplicate demo-data aliases, split the Input and FIRE screens into smaller composables and updated Compose BOM to `2024.09.01` (EXP-01, EXP-07–EXP-09).

The app continues to work fully offline, without an account, ads, analytics or internet permission. Android 7.0 (API 24) or later is required.

## Русский

Обновление улучшает навигацию, ввод данных и представление финансовых результатов.

- С клавиатуры можно переходить к следующему полю и завершать ввод. Нижние поля доступны при открытой клавиатуре; улучшен ввод дробных сумм.
- При переходах между вкладками сохраняются прокрутка, фильтры аудита и открытые подсказки. У FIRE и «Симуляции» отдельные позиции прокрутки.
- Показатели и «Анализ» стали компактнее и удобнее для чтения. Формулы, допущения модели и отказ от ответственности раскрываются по нажатию; формулы активов и реальной доходности перенесены в подсказки ввода.
- Закреплённая панель симуляции сравнивает срок и возраст FIRE с базовым расчётом, показывает изменение срока и число активных поправок. Кнопка сброса остаётся в этой панели.
- Сроки и предполагаемый возраст FIRE показаны до десятых года без лишних нулей. Малый положительный срок, округляемый до нуля, имеет отдельную подпись. Даты отображаются на языке интерфейса.
- Улучшены описания графика и ползунков для средств доступности, типографика, состояния кнопок и запуск в тёмной теме.
- Исправлены формулировки сценариев и переводы на шести языках. В экспорт оценки добавлена краткая характеристика; в отчётах используются локализованное название приложения и пиктограмма допущений модели.

Восемь взвешенных показателей теперь объединены в четыре группы: бюджет, резерв, долг и капитал. Реальная доходность показана отдельно. Прогноз FIRE учитывает инвестируемую стартовую позицию и непокрытый дефицит. Первая достижимая точка ищется с шагом 0,01 года. Поправки симуляции применяются только к прогнозу FIRE. Аудит и экспорт используют сохранённые базовые данные.

### Изменения после экспертного заключения

- Налог в модели FIRE оценивается по доле будущих пенсионных расходов, финансируемой приростом капитала, независимо от состава текущих активов (EXP-02).
- Чистый капитал становится зелёным при доле от 70% положительных активов, что соответствует долгу не выше 30%. Положительный капитал получает от 6 до 10 баллов со ступенями на 55%, 70%, 85% и 95%; нулевой — 5, отрицательный — 0 (EXP-03).
- Положительный денежный поток оценивается по шкале нормы сбережений. До 20% включительно статус профицита нейтральный, выше 20% — положительный. Нулевой и отрицательный поток сохраняют отрицательный статус (EXP-04).
- На новых установках подушка по умолчанию состоит из ликвидных активов. На существующих установках сохраняется прежний режим (EXP-05).
- Целевой капитал FIRE на экране и в экспорте, а также суммы на графике округляются HALF_UP до целых денежных единиц. Точность расчёта сохранена (EXP-06).
- Общий балл требует покрытия от 75% включительно. При доступном балле и покрытии ниже 100% оценка отмечается как неполная. Если итог недоступен из-за недостаточного покрытия, экран «Анализ» и числовые экспорты показывают фактический процент и требуемый минимум (EXP-11).
- Заголовок «Методика расчёта» выровнен по левому краю краткого заключения (EXP-12).
- Удалены два дублирующих псевдонима демо-данных. Экраны «Данные» и FIRE разбиты на небольшие composable-функции. Compose BOM обновлена до `2024.09.01` (EXP-01, EXP-07–EXP-09).

Приложение работает полностью офлайн, без учётной записи, рекламы, аналитики и разрешения на интернет. Требуется Android 7.0 (API 24) или новее.

## Publication assets

Expected signed-release files, to be prepared from the final release commit with the existing release key:

- `PersonalFinance-v1.0.3.apk`
- `SHA256SUMS.txt`, calculated from that signed APK
- `SIGNING_CERTIFICATE.txt`, extracted from that signed APK

Store metadata is in `fastlane/metadata/android/<locale>/`: draft notes in `changelogs/4.txt`, titles, short and full descriptions, and screenshots in `images/phoneScreenshots/`. Locales: `en-US`, `ru-RU`, `de-DE`, `fr-FR`, `it-IT`, `es-ES`.

No tag or release is created as part of preparation. The owner intentionally removed the GitHub Actions workflow; publication is manual. Verification results and remaining publication steps are recorded in [the preparation checklist](release-prep-1.0.3.md).
