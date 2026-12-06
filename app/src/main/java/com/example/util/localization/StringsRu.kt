package com.example.util.localization

import com.example.util.Formatters

val StringsRu: AppStrings = object : AppStrings {
    override val language: AppLanguage = AppLanguage.RU

    override val appName: String = "Финансы и FIRE"
    override val tabInputTitle: String = "Данные для расчетов"
    override val tabInputShort: String = "Данные"
    override val tabMetricsTitle: String = "Расчет показателей"
    override val tabMetricsShort: String = "Показатели"
    override val tabScoresTitle: String = "Набранные баллы (итоги, суммирование результатов)"
    override val tabScoresShort: String = "Анализ"
    override val tabFireTitle: String = "Финансовая свобода, пенсия, FIRE"
    override val tabFireShort: String = "FIRE"
    override val quickScorePrefix: String = "Итог"

    override val sampleDataNoticeMessage: String = "При первом запуске указаны примерные значения — проверьте и замените их своими"
    override val sampleDataNoticeConfirm: String = "Понятно"

    override val block1Title: String = "1. Доходы и Расходы"
    override val block1Subtitle: String = "Ежемесячный приток и отток денежных средств"
    override val monthlyIncomeLabel: String = "Доходы (в месяц)"
    override val monthlyExpensesLabel: String = "Расходы (в месяц)"
    override val incomeBreakdownName: String = "Доходы"
    override val incomeHintCollapsed: String = "Что входит в «Доходы»? (подсказка)"
    override val incomeHintExpanded: String = "Скрыть структуру показателя «Доходы»"
    override val expensesBreakdownName: String = "Расходы"
    override val expensesHintCollapsed: String = "Что входит в «Расходы»? (подсказка)"
    override val expensesHintExpanded: String = "Скрыть структуру показателя «Расходы»"
    override val breakdownInstruction: String = "Посчитайте и сложите ваши статьи из списка ниже самостоятельно, а полученную итоговую сумму укажите в поле выше."
    override val breakdownInstructionIcon: String = "💡 "
    override val breakdownCategoryTitleFormat: (title: String) -> String = { title -> "• $title" }
    override val breakdownCategoryItemFormat: (item: String) -> String = { item -> "    – $item" }
    override val incomeCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Заработная плата",
            items = listOf(
                "Основная работа (оклад, премия, бонусы)",
                "Вторая работа, совместительство"
            )
        ),
        BreakdownCategory(
            title = "Доход от бизнеса и самозанятости",
            items = listOf(
                "Прибыль от собственного бизнеса / ИП",
                "Фриланс, подработки, консалтинг, разовые услуги"
            )
        ),
        BreakdownCategory(
            title = "Пассивный и инвестиционный доход",
            items = listOf(
                "Проценты по банковским вкладам и накопительным счетам",
                "Дивиденды по акциям и купоны по облигациям",
                "Доход от сдачи недвижимости или транспорта в аренду",
                "Роялти, авторские права"
            )
        ),
        BreakdownCategory(
            title = "Социальные и прочие выплаты",
            items = listOf(
                "Пенсии, государственные пособия, субсидии",
                "Алименты, регулярная помощь родственников",
                "Налоговые вычеты, кэшбэк"
            )
        )
    )
    override val expensesCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Базовые обязательные расходы",
            items = listOf(
                "Продукты питания и бытовая химия",
                "Аренда жилья или ипотечные платежи",
                "Коммунальные услуги (ЖКХ, электричество, вода)",
                "Связь, интернет, мобильные подписки"
            )
        ),
        BreakdownCategory(
            title = "Транспорт и логистика",
            items = listOf(
                "Общественный транспорт, проездные",
                "Топливо, парковка, мойка",
                "ТО, автостраховка (ОСАГО/КАСКО), ремонт",
                "Такси, каршеринг"
            )
        ),
        BreakdownCategory(
            title = "Здоровье и личные нужды",
            items = listOf(
                "Медикаменты, врачи, стоматология, ДМС",
                "Одежда, обувь, средства ухода",
                "Спорт, фитнес-абонементы, секции"
            )
        ),
        BreakdownCategory(
            title = "Досуг, образование и семья",
            items = listOf(
                "Кафе, рестораны, доставка еды",
                "Развлечения, кино, путешествия, хобби",
                "Обучение, курсы, книги, кружки детей",
                "Подарки, благотворительность, непредвиденные траты"
            )
        ),
        BreakdownCategory(
            title = "Обслуживание долгов",
            items = listOf(
                "Ежемесячные платежи по потребительским кредитам и кредитным картам"
            )
        )
    )
    override val cashFlowTitle: String = "Денежный поток:"
    override val cashFlowFormula: String = "(Доходы - Расходы)"
    override val savingsRateTitle: String = "Норма сбережений:"
    override val savingsRateFormula: String = "(Денежный поток / Доходы) * 100%"

    override val block2Title: String = "2. Активы (Σ)"
    override val block2Subtitle: String = "Ликвидные, финансовые и имущественные накопления"
    override val liquidAssetsLabel: String = "Ликвидные (наличные, вклады до востребования)"
    override val financialAssetsLabel: String = "Финансовые (акции, облигации, фонды, брокерские счета)"
    override val propertyAssetsLabel: String = "Имущественные (недвижимость, автомобили, ценности)"
    override val assetsBreakdownName: String = "Активы"
    override val assetsHintCollapsed: String = "Что входит в «Активы»? (подсказка)"
    override val assetsHintExpanded: String = "Скрыть структуру показателя «Активы»"
    override val assetsCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Ликвидные активы",
            items = listOf(
                "Наличные деньги в любой валюте",
                "Остатки на текущих и дебетовых картах",
                "Накопительные счета и вклады до востребования",
                "Краткосрочные депозиты (до 1-3 месяцев)"
            )
        ),
        BreakdownCategory(
            title = "Финансовые (инвестиционные) активы",
            items = listOf(
                "Акции, ETF, паевые инвестиционные фонды (ПИФ)",
                "Облигации (ОФЗ, корпоративные, еврооблигации)",
                "Средства на брокерских счетах и ИИС",
                "Срочные долгосрочные банковские вклады",
                "Драгоценные металлы (ОМС, слитки, монеты)",
                "Криптовалюты и цифровые активы",
                "Пенсионные накопления в НПФ"
            )
        ),
        BreakdownCategory(
            title = "Имущественные (материальные) активы",
            items = listOf(
                "Жилая недвижимость (квартира, дом, дача)",
                "Коммерческая недвижимость, земельные участки, гаражи",
                "Транспортные средства (автомобиль, мотоцикл и др.)",
                "Оборудование, антиквариат, ювелирные ценности",
                "Доля в реальном бизнесе (оценочная стоимость)"
            )
        )
    )
    override val totalAssetsTitle: String = "Активы (Σ):"
    override val totalAssetsFormula: String = "(Ликвидные + Финансовые + Имущественные)"
    override val toggleEmergencyFundTitle: String = "Включать финансовые активы в подушку"
    override val toggleEmergencyFundSubOn: String = "Подушка = Ликвидные + Финансовые"
    override val toggleEmergencyFundSubOff: String = "Подушка = Только Ликвидные"

    override val block3Title: String = "3. Пассивы"
    override val block3Subtitle: String = "Обязательства, кредиты, долги и ипотека"
    override val liabilitiesLabel: String = "Пассивы (все долги и обязательства)"
    override val liabilitiesBreakdownName: String = "Пассивы"
    override val liabilitiesHintCollapsed: String = "Что входит в «Пассивы»? (подсказка)"
    override val liabilitiesHintExpanded: String = "Скрыть структуру показателя «Пассивы»"
    override val liabilitiesCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Залоговые и долгосрочные обязательства",
            items = listOf(
                "Остаток основного долга по ипотеке (квартира, дом)",
                "Автокредит (остаток задолженности)",
                "Кредиты под залог имущества"
            )
        ),
        BreakdownCategory(
            title = "Потребительские и краткосрочные кредиты",
            items = listOf(
                "Потребительские кредиты наличными",
                "Задолженность по кредитным картам и картам рассрочки",
                "Рассрочки, BNPL-сервисы, займы в МФО"
            )
        ),
        BreakdownCategory(
            title = "Личные и частные долги",
            items = listOf(
                "Долги перед родственниками, друзьями или коллегами",
                "Частные займы под расписку"
            )
        ),
        BreakdownCategory(
            title = "Прочие финансовые обязательства",
            items = listOf(
                "Задолженность по налогам, штрафам, судебным искам",
                "Долги по коммунальным платежам (ЖКХ)"
            )
        )
    )
    override val netWorthTitle: String = "Чистый капитал:"
    override val netWorthFormula: String = "(Активы - Пассивы)"

    override val block4Title: String = "4. Инвестиции, Инфляция & Налоги"
    override val block4Subtitle: String = "Параметры доходности, инфляции и налога на прирост капитала"
    override val nominalReturnLabel: String = "Номинальная доходность %"
    override val inflationLabel: String = "Инфляция %"
    override val capitalGainsTaxLabel: String = "Налог на прирост капитала (%)"
    override val capitalGainsTaxBreakdownName: String = "Налог на прирост капитала"
    override val capitalGainsTaxHintCollapsed: String = "Как устроен налог на прирост капитала и расчет? (подсказка)"
    override val capitalGainsTaxHintExpanded: String = "Скрыть информацию о налоге на прирост капитала"
    override val capitalGainsTaxInstruction: String = "Введите ставку налога на прирост капитала. Модель оценит эффективную ставку на вывод средств после FIRE."
    override val capitalGainsTaxFormula: String = "Эффективная ставка e = clamp(введённая ставка × g, 0%, 50%)\nЦелевой капитал = V / (1 − e)"
    private val fireTaxExplanation: List<String> = listOf(
        "Налог на прирост капитала учитывается упрощённо, даже если сейчас нет финансовых активов. Налоговая себестоимость активов не учитывается.",
        "W — сумма оставшихся пенсионных расходов, V — их приведённая стоимость до налога. Обе величины учитывают временные расходы и отложенное снижение расходов.",
        "Доля расходов за счёт инвестдохода g = clamp(1 − V/W, 0%, 95%) (при W > 0, иначе 0)",
        "Эффективная ставка равна нулю при нулевых расходах, неверном возрасте, исчерпанном горизонте или реальной доходности не выше 0,01%. Если FIRE недостижим, экспорт результатов показывает 0%, поскольку точки выхода для оценки ставки нет."
    )
    override val capitalGainsTaxCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = capitalGainsTaxBreakdownName,
            items = fireTaxExplanation
        )
    )
    override val investmentsBreakdownName: String = "Инвестиции & Инфляция"
    override val investmentsHintCollapsed: String = "Что учитывать в «Инвестициях и инфляции»? (подсказка)"
    override val investmentsHintExpanded: String = "Скрыть подсказку по инвестициям и инфляции"
    override val investmentsCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Номинальная доходность капитала (% годовых)",
            items = listOf(
                "Средневзвешенная доходность всего вашего инвестиционного портфеля",
                "Проценты по банковским вкладам и накопительным счетам",
                "Купоны по облигациям и ожидаемые дивиденды по акциям",
                "Ориентир для развитых стран (США, ЕС и др.): 6–9% в твердой валюте",
                "Ориентир для развивающихся рынков: 10–16% в национальной валюте"
            )
        ),
        BreakdownCategory(
            title = "Ожидаемая среднегодовая инфляция (% годовых)",
            items = listOf(
                "Официальные ориентиры центральных банков и финансовых регуляторов",
                "Личная потребительская инфляция по вашей структуре регулярных трат",
                "Историческая средняя инфляция за последние 5–10 лет",
                "Ориентир для развитых стран: 2–3% в год (исторически 2–4%)",
                "Ориентир для развивающихся рынков: в среднем 5–9% в год"
            )
        ),
        BreakdownCategory(
            title = "Реальная доходность капитала (формула Фишера)",
            items = listOf(
                "Формула: ((1 + Номинальная доходность) / (1 + Инфляция) - 1) * 100%",
                "Очищенный от инфляции прирост реальной покупательной способности",
                "Типовой ориентир реальной доходности: 3–5% для развитых стран и 3–6% для развивающихся рынков",
                "Положительное значение (> 0%) приумножает богатство и защищает от обесценивания"
            )
        )
    )
    override val realReturnTitle: String = "Реальная доходность капитала:"
    override val realReturnFormula: String = "(1 + Номинальная доходность) / (1 + Инфляция) - 1"

    override val block5Title: String = "5. Возраст & Горизонт FIRE"
    override val block5Subtitle: String = "Параметры для расчета выхода на пенсию"
    override val birthDateLabel: String = "Дата рождения (ГГГГ-ММ-ДД)"
    override val invalidBirthDateError: String = "Укажите корректную дату рождения"
    override val lifeExpectancyLabel: String = "Дожитие (лет)"
    override val lifeExpectancyError: String = "Продолжительность жизни должна быть больше текущего возраста и не больше 120 лет"
    override val lifeExpectancyUsedValueFormat: (years: Int) -> String = { years -> "В расчётах: $years ${plural(years, yearPluralForms)}" }
    override val fireHorizonBreakdownName: String = "Возраст & Горизонт FIRE"
    override val fireHorizonHintCollapsed: String = "Как определить возраст и горизонт дожития? (подсказка)"
    override val fireHorizonHintExpanded: String = "Скрыть подсказку по возрасту и горизонту"
    override val fireHorizonInstruction: String = "Укажите дату рождения и ожидаемый возраст дожития, опираясь на ориентиры и рекомендации из списка ниже."
    override val fireHorizonCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Дата рождения и текущий возраст",
            items = listOf(
                "Используется для расчета нормативного капитала по возрасту (Fidelity)",
                "Определяет оставшееся время для накопления капитала сложным процентом",
                "Влияет на баланс риска: доля защитных и доходных активов в портфеле"
            )
        ),
        BreakdownCategory(
            title = "Ожидаемый возраст дожития (лет)",
            items = listOf(
                "Возраст, до которого финансовая модель рассчитывает обеспечение расходов",
                "Статистический ориентир: для мужчин 75–85 лет, для женщин 80–90 лет",
                "Для консервативного и надежного расчета рекомендуется указывать 85–95 лет",
                "Более высокий возраст дожития удлиняет период, на который планируются расходы."
            )
        ),
        BreakdownCategory(
            title = "Горизонт планирования (лет)",
            items = listOf(
                "Разница: Возраст дожития минус Текущий возраст",
                "Период, в течение которого накопления должны поддерживать уровень жизни",
                "Ключевой параметр математической модели достижения пенсионной свободы FIRE"
            )
        )
    )
    override val horizonTitle: String = "Горизонт дожития:"
    override val horizonFormula: String = "(Возраст дожития - Текущий возраст)"
    override val horizonValueFormat: (horizon: Int, age: Int) -> String = { horizon, _ -> "$horizon ${plural(horizon, yearPluralForms)}" }

    override val calculateButtonText: String = "Посмотреть показатели"
    override val exportButtonText: String = "Экспорт результатов"
    override val exportChooserTitle: String = "Экспорт результатов"

    override val metricsHeaderTitle: String = "Расчет показателей"
    override val metricsHeaderSubtitle: String = "Все ключевые метрики с формулами и оценкой"
    override val categoryAll: String = "Все"
    override val categoryCashFlow: String = "Денежный поток"
    override val categoryCapitalRisks: String = "Капитал и риски"
    override val categoryBenchmarks: String = "Бенчмарки"
    override val metricCardInfo: String = "Инфо"
    override val metricCardHide: String = "Скрыть"
    override val metricCardFormulaPrefix: String = "Формула: "
    override val metricCardExpand: String = "Развернуть"
    override val metricCardCollapse: String = "Свернуть"

    override val metricCashFlowTitle: String = "Денежный поток"
    override val metricCashFlowFormula: String = "(Доходы - Расходы)"
    override val metricCashFlowDesc: String = "Cash Flow. Движение денег (приток и отток) за период.\n\n• Положительное значение (> 0): Вы зарабатываете больше, чем тратите.\n• Нулевое или отрицательное значение (≤ 0): доходы равны расходам или расходы превышают доходы."
    override val metricCashFlowPositiveSub: String = "Положительный приток денег"
    override val metricCashFlowNeutralSub: String = "Доходы равны расходам"
    override val metricCashFlowNegativeSub: String = "Дефицит бюджета"

    override val metricSavingsRateTitle: String = "Норма сбережений"
    override val metricSavingsRateFormula: String = "(Денежный поток / Доходы) * 100%"
    override val metricSavingsRateDesc: (String, String) -> String = { neutral, positive -> "Рекомендуется стремиться к норме сбережений более ${positive}% от общего дохода.\n\n• Меньше или равно ${neutral}% — негативный; от ${neutral}% (не включая) до ${positive}% — нейтральный; более ${positive}% — позитивный." }
    override val metricSavingsRateSub: (String, String) -> String = { neutral, positive -> "Меньше или равно ${neutral}% — негативный; от ${neutral}% (не включая) до ${positive}% — нейтральный; более ${positive}% — позитивный." }

    override val metricEmergencyFundTitle: String = "Подушка безопасности"
    override val metricEmergencyFundFormula: String = "(Ликвидные активы)"
    override val metricEmergencyFundDesc: String = "Личная финансовая «подушка безопасности» или запас денег, созданный для покрытия непредвиденных расходов (болезни, потеря работы и т.п.) и обеспечения финансовой стабильности в экстренных ситуациях, чтобы не влезать в долги."
    override val metricEmergencyFundSubLiquidPlusFin: String = "Ликвидные + финансовые"
    override val metricEmergencyFundSubOnlyLiquid: String = "Только ликвидные"

    override val metricSafetyMonthsTitle: String = "Запас месячных расходов"
    override val metricSafetyMonthsFormula: String = "(Подушка безопасности / Ежемесячные расходы)"
    override val metricSafetyMonthsDesc: (String, String, String) -> String = { neutral, positive, excellent -> "Количество месяцев, которые вы можете прожить на средства из \"подушки безопасности\".\n\n• Минимальный уровень: ${neutral}-${positive} месяцев основных расходов (аренда/ипотека, еда, транспорт, коммунальные услуги, связь). Это «спокойное» существование при нулевых доходах.\n• Идеальный уровень: Может включать больше, например, до ${excellent} месяцев, для более уверенного прохождения длительных кризисов, особенно при нестабильной работе или наличии иждивенцев." }
    override val metricSafetyMonthsSub: (String, String, String) -> String = { neutral, positive, excellent -> "Норма: ${neutral}-${positive} мес, Идеал: ${excellent}+ мес" }
    override val monthsSuffix: String = "мес."

    override val metricDebtRatioTitle: String = "Коэффициент задолженности"
    override val metricDebtRatioFormula: String = "(Пассивы / Активы)"
    override val metricDebtRatioDesc: (String, String, String, String) -> String = { zero, positive, neutral, critical -> "Показывает, какая доля активов финансируется за счет долгов (обязательств), отражая степень финансового риска и зависимости от кредиторов.\n\n• $zero - $positive: Хорошая финансовая устойчивость, большая часть активов финансируется собственными средствами\n• $positive - $neutral: Идеальный баланс для большинства, сбалансированное кредитное плечо\n• Больше $neutral: Высокий риск, сильная зависимость от долгов\n• Больше $critical: Долгов больше, чем активов; очень высокий риск" }
    override val metricDebtRatioLowSub: String = "Низкий риск (отлично)"
    override val metricDebtRatioHighSub: String = "Высокий риск долгов"

    override val metricNetWorthTitle: String = "Чистый капитал"
    override val metricNetWorthFormula: String = "(Активы - Пассивы)"
    override val metricNetWorthDesc: String = "Общая стоимость активов за вычетом всех обязательств. Это те средства, что останутся у собственника после продажи всех активов и погашения всех долгов."
    override val metricNetWorthSubPrefix: String = "Активы: "
    override val metricNetWorthNegativeSub: String = "Отрицательный баланс (дефицит!)"
    override val metricNetWorthAssetsFormat: (prefix: String, amount: String) -> String = { prefix, amount -> "$prefix$amount" }
    override val metricNetWorthNegativeAssetsFormat: (prefix: String, amount: String, negative: String) -> String = { prefix, amount, negative -> "$prefix$amount ($negative)" }

    override val metricFidelityTitle: String = "Бенчмарк: целевые показатели по Fidelity"
    override val metricFidelityFormula: String = "Годовой доход * Множитель"
    override val metricFidelityDesc: String = "Приведены контрольные точки Fidelity: 30 лет — 1x, 40 — 3x, 50 — 6x, 60 — 8x, 67 — 10x. Между точками приложение применяет линейную интерполяцию, до 25 лет используется множитель 0.5x (упрощение приложения). Сравнение ведётся с ликвидными и финансовыми активами за вычетом долгов, не покрытых недвижимостью; сама недвижимость в расчёт не входит.\n\nПример: если вам 40 лет и ваш годовой доход — 100 000, целевая сумма составляет 300 000.\n\nПримечание: Данное приложение не связано с компанией Fidelity Investments и использует исключительно открытые исследовательские ориентиры и общедоступную финансовую методологию."
    override val metricFidelitySubFormat: (age: Int, mult: String) -> String = { age, mult -> "Возраст: $age ${plural(age, yearPluralForms)} | Множитель: ${mult}x" }
    override val metricFidelityProgress: String = "Прогресс к ориентиру Fidelity:"
    override val metricFidelityCapitalFormat: (capital: String) -> String = { capital -> "Учитываемый капитал: $capital" }
    override val fidelityProgressRatioFormat: (String, String) -> String = { capital, target -> "($capital из $target)" }

    override val metricCfsTitle: String = "Коэффициент финансовой свободы"
    override val metricCfsFormula: String = "(Чистый капитал, включая недвижимость / Годовые расходы)"
    override val metricCfsDesc: (String, String, String, String, String, String) -> String = { debt, buffer, neutral, positive, stability, independence -> "Чистый капитал = все активы, включая недвижимость, минус все долги. Показатель не означает готовности жить на доход от капитала — её оценивает вкладка FIRE, где недвижимость не учитывается.\n\nПоказывает, сколько годовых расходов покрывают ваши чистые активы (чистый капитал).\n\n• КФС < $debt — Вы в долгах\n• КФС >= $debt и < $buffer — У вас есть минимальная «подушка безопасности»\n• КФС >= $buffer и < $neutral — Вы начали формировать свой финансовый капитал\n• КФС >= $neutral и < $positive — Вы можете начать заниматься долгосрочными инвестициями\n• КФС >= $positive и < $stability — Доходы от капитала могут приносить вам существенную прибавку. Инфляция все более значительно влияет на капитал\n• КФС >= $stability и < $independence — Крепкая финансовая стабильность. На что вы тратите свой невосполнимый капитал времени?\n• КФС >= $independence — Вы достигли финансовой независимости" }

    override val metricRealReturnTitle: String = "Реальная доходность капитала, %"
    override val metricRealReturnFormula: String = "(1 + Номинальная доходность) / (1 + Инфляция) - 1"
    override val metricRealReturnDesc: String = "Фактический прирост ваших сбережений после того, как из начисленной прибыли вычли уровень инфляции. Показывает, на сколько увеличилась ваша реальная покупательная способность."
    override val metricRealReturnSubFormat: (nom: String, infl: String) -> String = { nom, infl -> "Номинал: $nom | Инфляция: $infl" }
    override val metricUnavailableValue: String = "—"

    override val scoreUnavailable: String = "Оценка недоступна"
    override val scoresHeaderTitle: String = "Финансовая оценка"
    override val scoresShareReportChooser: String = "Поделиться отчетом"
    override val scoresGaugeOutOf: (max: Int) -> String = { max -> "из $max" }
    override val scoresTotalResult: (score: String) -> String = { score -> "Итоговый результат: $score из 10" }
    override val scoreOutOfTen: (score: Int) -> String = { score -> "$score из 10" }
    override val scoreSlashOutOfTen: (score: String) -> String = { score -> "$score / 10" }
    override val savingsRateScoreComment: (rate: Double, sr: String, positiveThreshold: String) -> String = { rate, sr, positiveThreshold ->
        when {
            rate > com.example.domain.FinancialMetricEvaluator.SAVINGS_RATE_POSITIVE_THRESHOLD -> "Ориентир более ${positiveThreshold}%. У вас отличное значение ($sr)."
            rate > com.example.domain.FinancialMetricEvaluator.SAVINGS_RATE_NEUTRAL_THRESHOLD -> "Ориентир более ${positiveThreshold}%. При значении до ${positiveThreshold}% включительно у вас нейтральный показатель ($sr)."
            else -> "Ориентир более ${positiveThreshold}%. Нулевое или отрицательное значение ($sr) — негативный показатель: доходы равны расходам или расходы превышают их."
        }
    }
    override val safetyMonthsScoreComment: (months: Double, monthsText: String, neutral: String, positive: String, excellent: String) -> String = { months, monthsText, neutral, positive, excellent ->
        when {
            months >= com.example.domain.FinancialMetricEvaluator.SAFETY_MONTHS_TIER_EXCELLENT -> "Минимум ${neutral}-${positive} месяцев, идеал ${excellent}+ мес. Отличный результат: запас превышает ${excellent} месяцев ($monthsText)."
            months >= com.example.domain.FinancialMetricEvaluator.SAFETY_MONTHS_POSITIVE_THRESHOLD -> "Минимум ${neutral}-${positive} месяцев, идеал ${excellent}+ мес. Хороший запас ($monthsText), норматив в ${positive} месяцев достигнут."
            months >= com.example.domain.FinancialMetricEvaluator.SAFETY_MONTHS_NEUTRAL_THRESHOLD -> "Минимум ${neutral}-${positive} месяцев, идеал ${excellent}+ мес. Базовый запас ($monthsText), рекомендуется увеличить до ${positive}-${excellent} месяцев."
            else -> "Минимум ${neutral}-${positive} месяцев, идеал ${excellent}+ мес. У вас недостаточный запас ($monthsText), высокий финансовый риск."
        }
    }
    override val debtComment1: (String, String) -> String = { positive, neutral -> "$positive - $neutral: Сбалансированное кредитное плечо, умеренная нагрузка." }

    override val auditorOpinionTitle: String = "Аудиторское заключение"
    override val auditorOpinionSubtitle: (count: Int) -> String = { count -> "Показатели аудита: $count" }
    override val auditAssessmentCoverage: (coverage: Int) -> String = { coverage -> "Неполная оценка · учтено $coverage% исходных весов. Недоступные показатели указаны ниже." }
    override val auditInsufficientAssessmentCoverage: (coverage: Int, minimum: Int) -> String = { coverage, minimum -> "Покрытие: $coverage%. Минимально необходимое — $minimum%." }
    override val assessmentMethodologyTitle: String = "Методика расчёта"
    override val assessmentMethodologyIndicatorLabel: String = "Показатель"
    override val assessmentMethodologyWeightLabel: String = "Вес"
    override val assessmentGroupBudget: String = "Бюджет"
    override val assessmentGroupReserve: String = "Резерв"
    override val assessmentGroupDebt: String = "Долги"
    override val assessmentGroupCapital: String = "Капитал"
    override val metricUnavailableWithoutExpenses: String = "Недоступно при нулевых расходах"
    override val metricEmergencyFundNotAssessed: String = "Достаточность резерва не оценена при нулевых расходах."
    override val assessmentMethodologyBody: (cap: String, minimumCoverage: Int) -> String = { cap, minimumCoverage ->
        """
        Баллы показателей — целые от 0 до 10. Итог округляется до одного десятичного знака. Некоторые показатели связаны между собой: например, резерв и запас месяцев, показатели долга и капитала.

        Недоступные показатели исключаются из взвешенного среднего внутри группы, её вес сохраняется. Если недоступна вся группа, итог пересчитывается по весам оставшихся групп. Покрытие — доля исходных весов доступных показателей. Итог доступен при покрытии от $minimumCoverage% включительно. Сравнение полной и неполной оценок условно.

        При отрицательном чистом капитале или долгах без активов итог ограничен сверху $cap.

        Fidelity — общий ориентир по возрасту и доходу. Оценка учитывает дефицит бюджета даже при плановом расходовании накоплений.

        Это авторская оценочная методика. Она не гарантирует благосостояния. Прогноз FIRE рассчитывается отдельно.
        """.trimIndent()
    }

    override val auditUnavailableSection: (count: Int) -> String = { count -> "Без оценки: $count" }
    override val auditNoScore: String = "Нет оценки"
    override val auditForecastOnly: String = "Параметр прогноза · не входит в итог"
    override val auditUnavailableBudget: String = "Доходы и расходы равны нулю."
    override val auditUnavailableExpenses: String = "Ежемесячные расходы равны нулю."
    override val auditUnavailableAge: String = "Для возрастного ориентира нужна корректная дата рождения."
    override val auditUnavailableIncome: String = "Возрастной ориентир недоступен при нулевом доходе."
    override val auditUnavailableData: String = "Исходных данных для оценки недостаточно."
    override val shareAuditorOpinionChooser: String = "Поделиться аудиторским заключением"
    override val exportAuditorOpinionButtonText: String = "Экспорт заключения"
    override val positiveBadgeText: (count: Int) -> String = { count -> "🟢 $count позит." }
    override val neutralBadgeText: (count: Int) -> String = { count -> "🟡 $count нейтр." }
    override val negativeBadgeText: (count: Int) -> String = { count -> "🔴 $count негатив." }
    override val positiveSectionTitle: (count: Int) -> String = { count -> "Позитивные показатели ($count)" }
    override val neutralSectionTitle: (count: Int) -> String = { count -> "Нейтральные показатели ($count)" }
    override val negativeSectionTitle: (count: Int) -> String = { count -> "Негативные показатели ($count)" }
    override val positiveEmptyText: String = "Позитивных показателей пока не выявлено. Рекомендуется оптимизировать доходы и расходы."
    override val neutralEmptyText: String = "Нейтральных показателей нет — все метрики в позитивной или негативной зоне."
    override val negativeEmptyText: String = "🎉 Критических и негативных факторов не выявлено — все показатели в безопасной зоне!"

    override val fireHeroTitle: String = "Финансовая свобода, FIRE"
    override val fireHeroSubtitle: String = "Расчет срока до выхода на пенсию"
    override val fireSubtabBase: String = "FIRE"
    override val fireSubtabSimulation: String = "Симуляция"
    override val fireTimeToRetire: String = "До пенсии осталось:"
    override val fireYearsSuffix: String = " года"
    override val fireHeroAssumption: String = "FIRE учитывает доступный капитал за вычетом непокрытых долгов."
    override val fireRetirementAgeLabel: String = "Возраст выхода на пенсию:"
    override val fireRetirementAgeValue: (age: String) -> String = { age -> "$age ${plural(Formatters.parseDouble(age, language), yearPluralForms)}" }
    override val fireTargetCapitalLabel: String = "Требуемый целевой капитал:"
    override val fireParamsTitle: String = "Параметры возраста и горизонта"
    override val fireBirthDateLabel: String = "Дата рождения:"
    override val fireCurrentAgeLabel: String = "Текущий возраст:"
    override val fireCurrentAgeValue: (age: Int) -> String = { age -> "$age ${plural(age, yearPluralForms)}" }
    override val fireLifeExpectancyLabel: String = "Возраст дожития:"
    override val fireLifeExpectancyValue: (exp: Int) -> String = { exp -> "$exp ${plural(exp, yearPluralForms)}" }
    override val fireHorizonLabel: String = "(Возраст дожития - Текущий возраст):"
    override val fireHorizonValue: (h: Int) -> String = { h -> "$h ${plural(h, yearPluralForms)}" }
    override val fireRealReturnLabel: String = "Реальная доходность капитала:"
    override val fireTrajectoryTitle: String = "Траектория накопления капитала"
    override val fireTrajectorySubtitle: String = "Значения ниже нуля показывают дефицит средств."
    override val fireChartBaseForecast: String = "Базовый прогноз капитала."
    override val fireChartAxes: (String, String, String, String) -> String = { minAge, maxAge, minCapital, maxCapital -> "Горизонтальная ось: возраст в годах от $minAge до $maxAge. Вертикальная ось: капитал от $minCapital до $maxCapital." }
    override val fireChartDataPoint: (String, String, String) -> String = { age, accumulated, required -> "Возраст (в годах): $age. Чистый доступный капитал: $accumulated; необходимый капитал: $required." }
    override val fireSliderAccessibility: (String, String, String, String, String) -> String = { value, adjustment, min, max, step -> "Текущее значение: $value. Поправка: $adjustment. Диапазон поправки: от $min до $max. Шаг: $step." }
    override val fireSliderReductionAccessibility: String = "Положительная поправка уменьшает ежемесячные расходы, отрицательная — увеличивает."
    override val firePercentagePoints: (String) -> String = { value -> "$value п. п." }
    override val fireChartAccumulated: String = "Чистый доступный капитал"
    override val fireChartRequired: String = "Необходимый капитал"
    override val fireChartYearsSuffix: String = " лет"
    override val fireChartFirePoint: (age: String) -> String = { age -> "FIRE: $age лет" }
    override val fireSimTimeLabel: String = "Срок FIRE"
    override val fireSimAgeLabel: String = "Возраст FIRE"
    override val fireSimDeltaLabel: String = "Изменение срока"
    override val fireSimNoChanges: String = "Без изменений"
    override val fireSimChangesCount: (count: Int) -> String = { count -> "Изменений: $count" }
    override val fireSimSummaryTitle: String = "Результат симуляции"
    override val fireSimEarlier: (diff: String, target: String, age: String) -> String = { diff, target, age -> "⚡ Пенсия наступит на $diff года раньше (через $target лет, в возрасте $age лет)!" }
    override val fireSimLater: (diff: String, target: String, age: String) -> String = { diff, target, age -> "⏳ Срок до пенсии увеличится на $diff года (через $target лет, в возрасте $age лет)." }
    override val fireSimSame: (target: String) -> String = { target -> "Срок выхода на пенсию остается прежним (через $target лет)." }
    override val fireSimWithoutBase: (target: String, age: String) -> String = { target, age -> "Пенсия достижима через $target лет (в возрасте $age лет)." }
    override val fireUnreachableText: String = "Недостижимо при текущих параметрах"
    override val fireUnreachableShortText: String = "Недостижимо"
    override val fireUnreachableSimulationText: String = "Недостижимо при параметрах симуляции"
    override val fireReachedBaseText: String = "Цель FIRE достигнута"
    override val fireReachedSimulationText: String = "Цель FIRE достигнута в сценарии"
    override val fireLessThanTenthYearText: String = "Менее 0,1 года"
    override val fireHorizonExhaustedText: String = "Горизонт планирования исчерпан"
    override val fireSimCashFlowRow: String = "Денежный поток (сбережения):"
    override val fireSimExpensesRow: String = "Ежемесячные расходы:"
    override val fireSimNetWorthRow: String = "Чистый капитал:"
    override val fireSimPropertyRow: String = "Прирост имущества (по окончании выплат):"
    override val fireSimSliderTitle: String = "Симулятор «Что если?»"
    override val fireSimReset: String = "Сбросить"
    override val fireSimFineTuning: String = "Тонкая настройка шкал (ползунки):"
    override val fireSliderSavings: String = "Ежемесячные сбережения:"
    override val fireSliderExpenses: String = "Ежемесячные расходы:"
    override val fireSliderReturn: String = "Реальная доходность капитала:"
    override val fireSliderBaseSuffix: String = " к базовым"
    override val fireSliderBaseReturnSuffix: String = "% к базовой"
    override val fireSliderFrom: (v: String) -> String = { v -> "от $v" }
    override val fireSliderStep: (v: String) -> String = { v -> "шаг $v" }
    override val fireSliderTo: (v: String) -> String = { v -> "до +${v.trim().trimStart('+')}" }
    override val fireSliderInc: String = "рост"
    override val fireSliderDec: String = "сниж."

    override val scenarioHeaderTitle: String = "Панель сценариев (стресс-тесты)"
    override val scenarioHeaderSubtitle: String = "Результат влияния разных ползунков и чекбоксов суммируется (накапливается и рассчитывается совместно). Итоговый результат отражается в числах и на графике:"
    override val scenarioTotalBadge: (count: Int) -> String = { count -> "Всего: $count" }
    override val scenarioPositiveTitle: String = "Позитивные события"
    override val scenarioPositiveActive: (count: Int) -> String = { count -> "Активно: $count" }
    override val scenarioPositiveSubtitle: String = "События, ускоряющие накопление капитала и выход на пенсию:"
    override val scenarioNegativeTitle: String = "Негативные события"
    override val scenarioNegativeActive: (count: Int) -> String = { count -> "Активно: $count" }
    override val scenarioNegativeSubtitle: String = "Стресс-тесты, непредвиденные расходы и кризисные ситуации:"
    override val scenarioParamsPrefix: String = "Параметры: "

    override val scenarioSalaryIncreaseTitle: String = "Повышение зарплаты"
    override val scenarioSalaryIncreaseParam: (String) -> String = { percent -> "доход +${percent}% ежемесячно, постоянно" }
    override val scenarioSalaryIncreaseDesc: (amt: String) -> String = { amt -> "Увеличение дохода: +$amt/мес." }

    override val scenarioMarketGrowthTitle: (String) -> String = { percent -> "Рост рынка на ${percent}%" }
    override val scenarioMarketGrowthParam: (String) -> String = { percent -> "ETF +${percent}%" }
    override val scenarioMarketGrowthDesc: (amt: String) -> String = { amt -> "Прирост финансового портфеля: +$amt" }

    override val scenarioExpenseOptTitle: String = "Оптимизация расходов"
    override val scenarioExpenseOptParam: (String) -> String = { percent -> "−${percent}% к ежемесячным расходам, постоянно" }
    override val scenarioExpenseOptDesc: (amt: String) -> String = { amt -> "Постоянная экономия: -$amt/мес." }

    override val scenarioRelocationTitle: String = "Переезд в регион с более низкой стоимостью жизни"
    override val scenarioRelocationParam: (String) -> String = { percent -> "−${percent}% к ежемесячным расходам, постоянно" }
    override val scenarioRelocationDesc: (amt: String) -> String = { amt -> "Снижение стоимости жизни: -$amt/мес." }

    override val scenarioInheritanceTitle: String = "Наследство или крупный подарок"
    override val scenarioInheritanceParam: (String) -> String = { percent -> "разовое поступление ${percent}% мес. дохода" }
    override val scenarioInheritanceDesc: (amt: String) -> String = { amt -> "Приток капитала: +$amt (в ликвидные активы)" }

    override val scenarioPropertySaleTitle: String = "Продажа имущества (авто, участок, недвижимость)"
    override val scenarioPropertySaleParam: (String) -> String = { percent -> "разовое поступление до ${percent}% мес. дохода" }
    override val scenarioPropertySaleDesc: (amt: String) -> String = { amt -> "Выручка от продажи: +$amt (в ликвидные активы)" }

    override val scenarioChildrenSelfSufficientTitle: String = "Дети станут самостоятельными"
    override val scenarioChildrenSelfSufficientParam: (String, String) -> String = { percent, years -> "расходы −${percent}% через $years лет (расходы на детей уже в ваших расходах)" }
    override val scenarioChildrenSelfSufficientDesc: (amt: String, years: String) -> String = { amt, years -> "Снижение семейных расходов: -$amt/мес. (через $years лет)" }

    override val scenarioJobLossTitle: String = "Потеря работы"
    override val scenarioJobLossParam: (String) -> String = { months -> "В первые $months месяцев до FIRE доход отсутствует, затем восстанавливается" }
    override val scenarioJobLossDesc: (String) -> String = { amount -> "Возможная потеря дохода за весь период: $amount" }

    override val scenarioMarketCrashTitle: (String) -> String = { percent -> "Обвал рынка на ${percent}%" }
    override val scenarioMarketCrashParam: (String) -> String = { percent -> "ETF −${percent}%" }
    override val scenarioMarketCrashDesc: (percent: String, amt: String) -> String = { percent, amt -> "Просадка финансового портфеля на ${percent}% ($amt)" }

    override val scenarioMortgageTitle: String = "Ипотека на квартиру"
    override val scenarioMortgageParam: (String, String) -> String = { percent, years -> "${percent}% дохода на $years лет" }
    override val scenarioMortgageDesc: (pay: String, years: String) -> String = { pay, years -> "Платеж: $pay/мес. ($years лет)" }

    override val scenarioCarLoanTitle: String = "Автомобиль в кредит"
    override val scenarioCarLoanParam: (String, String) -> String = { percent, years -> "${percent}% дохода на $years лет" }
    override val scenarioCarLoanDesc: (pay: String, years: String) -> String = { pay, years -> "Платеж: $pay/мес. ($years лет)" }

    override val scenarioLargeExpenseTitle: String = "Крупная разовая трата"
    override val scenarioLargeExpenseParam: (String) -> String = { percent -> "разовая трата в размере ${percent}% исходного месячного дохода" }
    override val scenarioLargeExpenseDesc: (amt: String) -> String = { amt -> "Трата $amt списывается сразу. Непокрытый остаток становится долгом." }

    override val scenarioInflationTitle: String = "Рост расходов"
    override val scenarioInflationParam: (String) -> String = { percent -> "+${percent}% к ежемесячным расходам" }
    override val scenarioInflationDesc: (amt: String) -> String = { amt -> "Расходы растут: +$amt/мес." }

    override val scenarioChildTitle: String = "Рождение ребенка"
    override val scenarioChildParam: (String, String) -> String = { percent, years -> "+${percent}% к расходам на $years лет" }
    override val scenarioChildDesc: (amt: String, years: String) -> String = { amt, years -> "Расходы на ребенка: +$amt/мес. (период $years лет)" }

    override val disclaimerTitle: String = "Отказ от ответственности"
    override val disclaimerText: String = "Важно: Проект является персональной разработкой и предоставляется исключительно в ознакомительных целях «как есть». Автор не несет ответственности за возможные сбои, потерю данных или иной ущерб, возникший в ходе использования данного ПО. Все расчеты, формулы, метрики и симуляции носят исключительно информационно-ознакомительный характер и не являются индивидуальной финансовой, инвестиционной или налоговой рекомендацией. Вы используете этот инструмент на свой собственный страх и риск."
    override val assumptionsDisclaimerTitle: String = "Дисклеймер"
    override val assumptionsDisclaimerBody: (returnRate: String, inflation: String) -> String = { returnRate, inflation -> fireAssumptionsBody(returnRate, inflation) }
    override val fireAssumptionsTitle: String = "Допущения модели"
    override val fireAssumptionsSummary: (returnRate: String, inflation: String) -> String = { returnRate, inflation ->
        "Модель предполагает постоянную номинальную доходность $returnRate и инфляцию $inflation. Прочие налоги, последовательность рыночных подъёмов и падений и инфляция доходов не учитываются."
    }
    override val fireAssumptionsBody: (returnRate: String, inflation: String) -> String = { returnRate, inflation ->
        listOf(
            fireAssumptionsSummary(returnRate, inflation),
            "B0 = L + F − max(0, D0 − P) − U\n" +
                "L и F — ликвидные и финансовые активы после сценарных изменений, P — оставшаяся стоимость имущества, D0 — исходные долги, U — новый непокрытый долг по сценарию. Само имущество не инвестируется. Платежи по исходным долгам в пределах P условно включены в указанные расходы. Рост долга в этих пределах при прежних расходах может не повлиять на FIRE. Исходный долг сверх P и весь U уменьшают начальную позицию.",
            "Начальная позиция может быть отрицательной. На графике значения ниже нуля означают дефицит. На него не начисляется инвестиционная доходность, его реальная ставка принята равной 0%. Будущие накопления сначала погашают дефицит. Положительный доступный капитал и дальнейшие накопления считаются инвестируемыми, даже если финансовых активов сейчас нет. Модель не оценивает кредитоспособность, фактические проценты или сроки кредитов. Достижение FIRE не гарантирует погашение реальных кредитов, в особенности той части, которая считается покрытой P.",
            fireTaxExplanation.joinToString("\n") + "\n" + capitalGainsTaxFormula,
            "При потере работы указанный месячный доход с учётом сценарной прибавки пропадает с начала симуляции на 12 месяцев или до FIRE, если он наступит раньше. Расходы продолжаются. Если 12 месяцев заканчиваются до FIRE, доход восстанавливается. Крупная разовая трата равна пяти исходным месячным доходам и списывается сразу, сначала из ликвидных, затем из финансовых активов. Непокрытый остаток образует U.",
            "Горизонт равен разнице между ожидаемым возрастом дожития и текущим возрастом. Модель ищет первую точку, где позиция неотрицательна и покрывает цель, с шагом 0,01 года от текущего момента, исключая конец горизонта. Срок отображается до 0,1 года. Если подходящей точки нет, FIRE недостижим. Пересечение между узлами может остаться незамеченным.",
            "Это ориентир, а не прогноз и не гарантия."
        ).joinToString("\n\n")
    }


    // Pluralization
    override val moneyFormat: String = "%2${'$'}s %1${'$'}s"
    override val countFormat: String = "%1${'$'}s\u00A0%2${'$'}s"
    override val checkboxPluralForms = PluralForms(one = "чекбокс", few = "чекбокса", many = "чекбоксов", other = "чекбокса")
    override val yearPluralForms = PluralForms(one = "год", few = "года", many = "лет", other = "года")
    override val monthPluralForms = PluralForms(one = "месяц", few = "месяца", many = "месяцев", other = "месяца")
    override val pointPluralForms = PluralForms(one = "пункт", few = "пункта", many = "пунктов", other = "пункта")
    override val simulationBadgeSlidersSuffix: String = "ползунки"
    override val simulationBadgeOnlySliders: String = "Ползунки"

    // Score & Safety Months formats
    override val safetyMonthsValueFormat: String = "%1${'$'}s мес."
    override val shareScoreReportTitle: String = "📊 Финансовый отчет и аудит капитала:"

    // CFS Stage descriptions
    override val cfsStageDebt: (String) -> String = { debt -> "КФС < $debt — Вы в долгах" }
    override val cfsStageBuffer: (String, String) -> String = { debt, buffer -> "КФС >= $debt и < $buffer — У вас есть минимальная «подушка безопасности»" }
    override val cfsStageCapital: (String, String) -> String = { buffer, neutral -> "КФС >= $buffer и < $neutral — Вы начали формировать свой финансовый капитал" }
    override val cfsStageInvesting: (String, String) -> String = { neutral, positive -> "КФС >= $neutral и < $positive — Вы можете начать заниматься долгосрочными инвестициями" }
    override val cfsStageReturns: (String, String) -> String = { positive, stability -> "КФС >= $positive и < $stability — Доходы от капитала могут приносить вам существенную прибавку. Инфляция все более значительно влияет на капитал" }
    override val cfsStageStability: (String, String) -> String = { stability, independence -> "КФС >= $stability и < $independence — Крепкая финансовая стабильность. На что вы тратите свой невосполнимый капитал времени?" }
    override val cfsStageIndependence: (String) -> String = { independence -> "КФС >= $independence — чистый капитал, включая недвижимость, превышает $independence годовых расходов" }

    // Auditor Opinion Share Text
    override val auditShareHeaderTitle: String = "📋 АУДИТОРСКОЕ ЗАКЛЮЧЕНИЕ ПО ВСЕМ ПОКАЗАТЕЛЯМ"
    override val auditShareTotalCountLine: String = "Всего показателей проанализировано: %1${'$'}d"
    override val auditSharePositiveHeader: String = "🟢 ПОЗИТИВНЫЕ ПОКАЗАТЕЛИ (%1${'$'}d):"
    override val auditSharePositiveEmpty: String = "• Нет позитивных показателей"
    override val auditShareNeutralHeader: String = "🟡 НЕЙТРАЛЬНЫЕ ПОКАЗАТЕЛИ (%1${'$'}d):"
    override val auditShareNeutralEmpty: String = "• Нет нейтральных показателей"
    override val auditShareNegativeHeader: String = "🔴 НЕГАТИВНЫЕ ПОКАЗАТЕЛИ (%1${'$'}d):"
    override val auditShareNegativeEmpty: String = "• Критических и негативных факторов не выявлено 🎉"
    override val auditShareGeneratedBy: String = "💡 Сформировано в приложении «Финансы и FIRE»"
    override val auditShareDisclaimer: String = "⚠️ Важно: Проект является персональной разработкой и предоставляется исключительно в ознакомительных целях «как есть». Автор не несет ответственности за возможные сбои, потерю данных или иной ущерб, возникший в ходе использования данного ПО. Все расчеты, формулы, метрики и симуляции носят исключительно информационно-ознакомительный характер и не являются индивидуальной финансовой, инвестиционной или налоговой рекомендацией. Вы используете этот инструмент на свой собственный страх и риск."

    // Auditor Indicators
    override val auditCashFlowTitle: String = "Денежный поток"
    override val auditCashFlowPositive: String = "✅ Денежный поток (Cash Flow: +%1${'$'}s/мес.): Профицит бюджета. Ваши доходы превышают расходы, формируя регулярный инвестиционный ресурс для приумножения капитала."
    override val auditCashFlowNeutral: String = "⚠️ Денежный поток (Cash Flow: 0 %1${'$'}s/мес.): Нулевой баланс бюджета (доходы равны расходам). Свободного ресурса для накоплений нет, поэтому показатель негативный."
    override val auditCashFlowNegative: String = "🚨 Денежный поток (Cash Flow: %1${'$'}s/мес.): Расходы превышают доходы. При плановом расходовании накоплений дефицит покрывается из резерва, уменьшая его."

    override val auditSavingsRateTitle: String = "Норма сбережений"
    override val auditSavingsRatePositive: (String, String) -> String = { value, threshold -> "✅ Способность к накоплению (Норма сбережений: $value): Высокий уровень сбережений (более ${threshold}%). При сохранении такой нормы сбережения могут регулярно пополнять активы." }
    override val auditSavingsRateNeutral: (String, String, String) -> String = { value, neutral, positive -> "ℹ️ Способность к накоплению (Норма сбережений: $value): Нейтральная зона (более $neutral и до ${positive}%). Формирование капитала идет умеренными темпами; рекомендуется оптимизировать расходы для выхода в зону >${positive}%." }
    override val auditSavingsRateNegative: String = "🚨 Способность к накоплению (Норма сбережений: %1${'$'}s): Нулевой или отрицательный денежный поток: из текущих доходов капитал не пополняется."

    override val auditEmergencyFundTitle: String = "Подушка безопасности"
    override val auditEmergencyFundPositive: String = "✅ Подушка безопасности (Объем резерва: %1${'$'}s): Подушка покрывает целевой запас месячных расходов и может помочь при непредвиденных тратах."
    override val auditEmergencyFundNeutral: (String, String) -> String = { value, months -> "ℹ️ Подушка безопасности (Объем резерва: $value): Сформирован базовый минимальный резерв. Рекомендуется постепенно довести его до комфортных $months месяцев расходов." }
    override val auditEmergencyFundNegative: String = "⚠️ Подушка безопасности (Объем резерва: %1${'$'}s): Критически низкий объем резерва. При непредвиденных тратах высок риск кассового разрыва и необходимости брать кредиты."

    override val auditSafetyMonthsTitle: String = "Запас месячных расходов"
    override val auditSafetyMonthsHigh: (String, String) -> String = { value, _ -> "✅ Запас прочности (Подушка безопасности: $value мес.): Полностью сформирована с большим запасом. Резерв помогает покрывать расходы при потере дохода. Избыточную ликвидность сверх годового резерва целесообразно направить в доходные инвестиционные инструменты." }
    override val auditSafetyMonthsTarget: (String, String) -> String = { value, months -> "✅ Запас прочности (Подушка безопасности: $value мес.): Целевой резерв в $months месяцев расходов достигнут. Он помогает покрывать непредвиденные траты." }
    override val auditSafetyMonthsNeutral: (String, String) -> String = { value, months -> "ℹ️ Запас прочности (Подушка безопасности: $value мес.): Сформирован минимальный базовый резерв, однако рекомендуется постепенно нарастить его до комфортных $months месяцев расходов для защиты от непредвиденных кризисов." }
    override val auditSafetyMonthsNegative: (String, String, String) -> String = { value, neutral, positive -> "⚠️ Запас прочности (Подушка безопасности: $value мес.): Критически недостаточный резерв (менее $neutral месяцев). Любой кассовый разрыв или непредвиденные траты создадут угрозу долговой ямы. Приоритетная задача — экстренно довести ликвидный резерв минимум до $positive месяцев расходов." }

    override val auditDebtRatioTitle: String = "Коэффициент задолженности"
    override val auditDebtRatioZero: String = "✅ Долговая нагрузка (Коэффициент задолженности: 0,00): Долги и кредиты отсутствуют."
    override val auditDebtRatioConservative: String = "✅ Долговая нагрузка (Коэффициент задолженности: %1${'$'}s, долг %2${'$'}s от активов): Низкая доля обязательств относительно стоимости всех активов."
    override val auditDebtRatioModerate: String = "ℹ️ Долговая нагрузка (Коэффициент задолженности: %1${'$'}s, долг %2${'$'}s от активов): Умеренный уровень заемного финансирования. Долговая нагрузка контролируема, но требует внимания при планировании крупных покупок и регулярных платежей."
    override val auditDebtRatioHigh: String = "⚠️ Внимание: Высокая закредитованность (Коэффициент задолженности: %1${'$'}s, долг %2${'$'}s от активов)! Значительная зависимость от внешних кредиторов. Рекомендуется рефинансировать займы, сократить долги и воздержаться от новых обязательств."
    override val auditDebtRatioCritical: String = "🚨 КРИТИЧЕСКИЙ РИСК: Дефицит капитала (Коэффициент задолженности: %1${'$'}s, долги превышают активы на %2${'$'}s)! Объем финансовых обязательств превышает стоимость всего вашего имущества. Необходима экстренная реструктуризация долгов и финансовое оздоровление."

    override val auditNetWorthTitle: String = "Чистый капитал"
    override val auditNetWorthStrong: String = "✅ Чистый капитал (Собственные средства: %1${'$'}s): Положительный чистый баланс. Ваши совокупные активы уверенно превышают финансовые обязательства, формируя прочный финансовый фундамент."
    override val auditNetWorthBalanced: String = "ℹ️ Чистый капитал (Собственные средства: %1${'$'}s): Чистый капитал неотрицателен, но обязательства составляют более %2${'$'}s%% активов."
    override val auditNetWorthNoAssets: String = "ℹ️ Чистый капитал (%1${'$'}s): Активы и обязательства отсутствуют."
    override val auditNetWorthNegative: String = "🚨 Чистый капитал (Отрицательный баланс: %1${'$'}s): Отрицательный чистый капитал (техническая неплатежеспособность). Обязательства превышают стоимость всего имеющегося имущества."

    override val auditFidelityTitle: String = "Бенчмарк Fidelity"
    override val auditFidelityPositive: String = "✅ Возрастной ориентир капитала (Бенчмарк Fidelity: %1${'$'}s от цели): Капитал достиг возрастного ориентира %2${'$'}s. Отличный задел для долгосрочного благосостояния."
    override val auditFidelityNeutral: String = "ℹ️ Возрастной ориентир капитала (Бенчмарк Fidelity: %1${'$'}s от цели): Капитал соответствует рекомендуемым возрастным ориентирам накоплений %2${'$'}s."
    override val auditFidelityNegativeInsolvent: String = "🚨 Возрастной ориентир капитала (Бенчмарк Fidelity): Ликвидный и финансовый капитал за вычетом долгов отрицателен (%1${'$'}s). Наличие долговой нагрузки отдаляет достижение пенсионного норматива %2${'$'}s."
    override val auditFidelityNegativeLagging: String = "⚠️ Возрастной ориентир капитала (Бенчмарк Fidelity: %1${'$'}s от цели): Отставание от рекомендуемой возрастной планки капитала %2${'$'}s. Желательно ускорить темп капитализации."

    override val auditCfsTitle: String = "Коэффициент финансовой свободы"
    override val auditCfsIndependence: (String, String) -> String = { cfs, independence -> "🎉 Финансовая свобода (КФС: $cfs): Чистый капитал, включая недвижимость, превышает $independence годовых расходов." }
    override val auditCfsStability: (String, String, String) -> String = { cfs, stability, independence -> "✅ Финансовая свобода (КФС: $cfs): Чистый капитал, включая недвижимость, превышает $stability годовых расходов; до рубежа $independence годовых расходов остаётся следующий этап." }
    override val auditCfsGrowth: (String, String) -> String = { cfs, stability -> "✅ Финансовая свобода (КФС: $cfs): Чистый капитал, включая недвижимость, покрывает несколько годовых расходов. Следующая стратегическая цель — рубеж КФС > $stability." }
    override val auditCfsInitial: String = "ℹ️ Финансовая свобода (КФС: %1${'$'}s): Начальный этап формирования инвестиционного капитала (%2${'$'}s). Основной упор на дисциплинированные регулярные сбережения."
    override val auditCfsNegative: String = "🚨 Финансовая свобода (КФС: %1${'$'}s): Отрицательный показатель (%2${'$'}s). Долги превышают стоимость всех активов, включая недвижимость; чистый капитал отрицателен."
    override val auditCfsBuffer: (String, String) -> String = { cfs, buffer -> "📈 Финансовая свобода (КФС: $cfs): Чистый капитал, включая недвижимость, пока покрывает не более $buffer годовых расходов." }
    override val auditCfsPathToIndependence: String = "Вы на пути к независимости, но пока далеко от цели."
    override val auditCfsCloseToIndependence: (percent: Int) -> String = { percent -> "Капитал составляет около $percent% от ориентира КФС. Чистый капитал включает недвижимость; готовность жить на доход от капитала показывает вкладка FIRE." }
    override val auditCfsFinanciallyIndependent: (threshold: String) -> String = { threshold -> "Достигнут уровень КФС не менее $threshold. Чистый капитал включает недвижимость. Готовность жить на доход от капитала оценивает вкладка FIRE." }

    override val auditRealReturnTitle: String = "Реальная доходность капитала"
    override val auditRealReturnPositive: String = "✅ Реальная доходность капитала (+%1${'$'}s): При введённых допущениях доходность выше инфляции (%2${'$'}s против %3${'$'}s). Покупательная способность капитала в прогнозе растёт."
    override val auditRealReturnNeutral: String = "ℹ️ Реальная доходность капитала (%1${'$'}s): При введённых допущениях доходность компенсирует инфляцию. Покупательная способность капитала в прогнозе сохраняется."
    override val auditRealReturnNegative: String = "⚠️ Реальная доходность капитала (%1${'$'}s): При введённых допущениях инфляция (%2${'$'}s) выше доходности (%3${'$'}s). Покупательная способность капитала в прогнозе снижается."

    // Export Summary
    override val exportHeaderTitle: String = "📊 ФИНАНСОВЫЙ ОТЧЕТ — ФИНАНСЫ И FIRE"
    override val exportSection1Title: String = "1. Исходные данные:"
    override val exportIncomeLine: String = "• Доход: %1${'$'}s/мес."
    override val exportExpensesLine: String = "• Расходы: %1${'$'}s/мес."
    override val exportLiquidAssetsLine: String = "• Ликвидные активы: %1${'$'}s"
    override val exportFinancialAssetsLine: String = "• Финансовые активы: %1${'$'}s"
    override val exportPropertyAssetsLine: String = "• Недвижимость / имущество: %1${'$'}s"
    override val exportLiabilitiesLine: String = "• Пассивы (долги): %1${'$'}s"
    override val exportAgeHorizonLine: (age: Int, lifeExpectancy: Int, horizon: Int) -> String = { age, lifeExpectancy, horizon -> "• Возраст: $age ${plural(age, yearPluralForms)} (дожитие: $lifeExpectancy ${plural(lifeExpectancy, yearPluralForms)}, горизонт: $horizon ${plural(horizon, yearPluralForms)})" }
    override val exportAgeHorizonUnavailableLine: (Int) -> String = { lifeExpectancy ->
        "• Возраст: $metricUnavailableValue (дожитие: $lifeExpectancy ${plural(lifeExpectancy, yearPluralForms)}, горизонт: $metricUnavailableValue)"
    }
    override val exportReturnsInflationLine: String = "• Номинальная доходность: %1${'$'}s | Инфляция: %2${'$'}s"
    override val exportTaxLine: String = "• Введённая ставка налога на прирост капитала: %1${'$'}s"

    override val exportSection2Title: String = "2. Рассчитанные показатели:"
    override val exportCashFlowLine: String = "• Денежный поток: %1${'$'}s/мес."
    override val exportSavingsRateLine: String = "• Норма сбережений: %1${'$'}s"
    override val exportEmergencyFundLine: String = "• Подушка безопасности: %1${'$'}s (%2${'$'}s)"
    override val exportDebtRatioLine: String = "• Коэффициент задолженности: %1${'$'}s"
    override val exportDebtWithoutAssets: String = "Долги при отсутствии активов"
    override val exportNetWorthLine: String = "• Чистый капитал: %1${'$'}s"
    override val exportRealReturnLine: String = "• Реальная доходность: %1${'$'}s"
    override val exportEffectiveTaxLine: String = "• Оценка эффективной ставки налога при выводе средств в FIRE: %1${'$'}s"

    override val exportSection3Title: String = "3. Набранные баллы:"
    override val exportScoreTotalLine: String = "• Итоговая оценка: %1${'$'}s"

    override val exportSection4Title: String = "4. Финансовая свобода, FIRE:"
    override val exportCfsLine: String = "• КФС: %1${'$'}s (%2${'$'}s)"
    override val exportFireTargetCapitalLine: String = "• Капитал для FIRE: %1${'$'}s"
    override val exportFireTimeToRetirementLine: String = "• Срок до пенсии FIRE: %1${'$'}s"
    override val exportFidelityLine: String = "• Бенчмарк Fidelity: %1${'$'}s (%2${'$'}sx годового дохода) — %3${'$'}s от цели"

    // Financial Assessment Summary (FA-05)
    override val assessmentSummaryStatusAttention: String = "Финансовое состояние требует внимания."
    override val assessmentSummaryStatusModerate: String = "Умеренная финансовая устойчивость."
    override val assessmentSummaryStatusGood: String = "Хорошее финансовое состояние."
    override val assessmentSummaryStatusExcellent: String = "Отличная финансовая устойчивость по оценённым показателям."
    override val assessmentSummaryStatusUnavailable: String = "Недостаточно данных для комплексной оценки."
    override val assessmentSummaryStrengthsOne: (String) -> String = { first -> "Сильная сторона: $first." }
    override val assessmentSummaryStrengthsTwo: (String, String) -> String = { first, second -> "Сильные стороны: $first; $second." }
    override val assessmentSummaryRisksOne: (String) -> String = { first -> "Риск: $first." }
    override val assessmentSummaryRisksTwo: (String, String) -> String = { first, second -> "Риски: $first; $second." }
    override val assessmentSummaryNoCriticalDeviations: String = "Среди оценённых показателей критические отклонения не выявлены."
    override val assessmentSummaryNoteIncomplete: String = "Оценка неполная: часть показателей недоступна."
    override val assessmentSummaryNotePlannedDrawdown: String = "Если накопления расходуются планово, дефицит не обязательно означает проблему."

    override val assessmentSummaryStrengthCashFlow: String = "текущий бюджет формирует положительный денежный поток"
    override val assessmentSummaryStrengthSavingsRate: String = "норма сбережений находится на высоком уровне"
    override val assessmentSummaryStrengthEmergencyFund: String = "резервный фонд достаточен для покрытия непредвиденных расходов"
    override val assessmentSummaryStrengthSafetyMonths: String = "резервного фонда достаточно для покрытия расходов"
    override val assessmentSummaryStrengthDebtRatioNoDebt: String = "задолженность отсутствует"
    override val assessmentSummaryStrengthDebtRatioLow: String = "долговая нагрузка низкая относительно активов"
    override val assessmentSummaryStrengthNetWorth: (String) -> String = { share -> "чистый капитал составляет не менее ${share}% активов" }
    override val assessmentSummaryStrengthFidelity: String = "ликвидный и финансовый капитал достигает возрастного ориентира"
    override val assessmentSummaryStrengthCfs: String = "чистый капитал, включая имущество, покрывает несколько лет расходов"

    override val assessmentSummaryRiskNegativeNetWorth: String = "обязательства превышают активы, чистый капитал отрицательный"
    override val assessmentSummaryRiskBudgetDeficit: String = "расходы превышают указанный доход"
    override val assessmentSummaryRiskBudgetNoSurplus: String = "текущий бюджет не создаёт излишка"
    override val assessmentSummaryRiskEmergencyFund: String = "резервный фонд недостаточен для покрытия расходов"
    override val assessmentSummaryRiskSafetyMonths: String = "запас месяцев расходов недостаточен"
    override val assessmentSummaryRiskDebtRatio: String = "долговая нагрузка высокая относительно активов"
    override val assessmentSummaryRiskFidelity: String = "ликвидный и финансовый капитал ниже возрастного ориентира"
    override val assessmentSummaryRiskCfs: String = "накопленного капитала недостаточно относительно расходов"
}
