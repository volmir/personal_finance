package com.example.util.localization

val StringsEs: AppStrings = object : AppStrings {
    override val language: AppLanguage = AppLanguage.ES

    override val appName: String = "Finanzas y FIRE"
    override val tabInputTitle: String = "Datos & Parámetros"
    override val tabInputShort: String = "Datos"
    override val tabMetricsTitle: String = "Métricas Calculadas"
    override val tabMetricsShort: String = "Métricas"
    override val tabScoresTitle: String = "Puntuación & Auditoría Financiera"
    override val tabScoresShort: String = "Análisis"
    override val tabFireTitle: String = "Independencia Financiera, Jubilación, FIRE"
    override val tabFireShort: String = "FIRE"
    override val quickScorePrefix: String = "Puntuación"

    override val sampleDataNoticeMessage: String = "En el primer inicio se muestran valores de ejemplo — revísalos y sustitúyelos por los tuyos"
    override val sampleDataNoticeConfirm: String = "Entendido"

    override val block1Title: String = "1. Ingresos & Gastos"
    override val block1Subtitle: String = "Flujos de caja mensuales de entrada y salida"
    override val monthlyIncomeLabel: String = "Ingresos (mensuales)"
    override val monthlyExpensesLabel: String = "Gastos (mensuales)"
    override val incomeBreakdownName: String = "Ingresos"
    override val incomeHintCollapsed: String = "¿Qué incluye la sección \"Ingresos\"? (ayuda)"
    override val incomeHintExpanded: String = "Ocultar desglose de \"Ingresos\""
    override val expensesBreakdownName: String = "Gastos"
    override val expensesHintCollapsed: String = "¿Qué incluye la sección \"Gastos\"? (ayuda)"
    override val expensesHintExpanded: String = "Ocultar desglose de \"Gastos\""
    override val breakdownInstruction: String = "Calcula y suma tus partidas de la lista a continuación e introduce el total resultante en el campo superior."
    override val breakdownInstructionIcon: String = "💡 "
    override val breakdownCategoryTitleFormat: (title: String) -> String = { title -> "• $title" }
    override val breakdownCategoryItemFormat: (item: String) -> String = { item -> "    – $item" }
    override val incomeCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Empleo & Salario",
            items = listOf(
                "Empleo principal (sueldo base, primas, horas extras)",
                "Segundo empleo, colaboraciones, trabajo a tiempo parcial"
            )
        ),
        BreakdownCategory(
            title = "Negocios & Actividad autónoma",
            items = listOf(
                "Beneficio neto de actividad por cuenta propia / empresa",
                "Freelance, consultoría, encargos puntuales"
            )
        ),
        BreakdownCategory(
            title = "Ingresos pasivos & Rendimientos",
            items = listOf(
                "Intereses de depósitos bancarios y cuentas remuneradas",
                "Dividendos de acciones y cupones de bonos",
                "Ingresos por alquiler de inmuebles o vehículos",
                "Royalties, derechos de autor y patentes"
            )
        ),
        BreakdownCategory(
            title = "Prestaciones sociales & Otros ingresos",
            items = listOf(
                "Pensiones, ayudas estatales, subsidios",
                "Pensiones alimenticias, apoyo familiar recurrente",
                "Devoluciones de impuestos, reembolsos (cashback)"
            )
        )
    )
    override val expensesCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Gastos básicos de subsistencia",
            items = listOf(
                "Alimentación y artículos para el hogar",
                "Alquiler o cuota hipotecaria de la vivienda habitual",
                "Suministros del hogar (electricidad, gas, agua, calefacción)",
                "Comunicaciones, internet, telefonía móvil"
            )
        ),
        BreakdownCategory(
            title = "Transporte & Movilidad",
            items = listOf(
                "Transporte público, abonos de cercanías",
                "Combustible, aparcamiento, peajes, lavado",
                "Mantenimiento del coche, seguro del automóvil, revisiones",
                "Taxis, vehículos de transporte con conductor (VTC), carsharing"
            )
        ),
        BreakdownCategory(
            title = "Salud & Cuidado personal",
            items = listOf(
                "Medicamentos, consultas médicas, dentista, seguro de salud",
                "Ropa, calzado, higiene y aseo personal",
                "Deporte, cuota de gimnasio, actividades deportivas"
            )
        ),
        BreakdownCategory(
            title = "Ocio, Familia & Educación",
            items = listOf(
                "Restaurantes, cafeterías, comida a domicilio",
                "Ocio, cine, viajes, vacaciones, aficiones",
                "Formación, cursos, libros, actividades para los hijos",
                "Regalos, donaciones, imprevistos"
            )
        ),
        BreakdownCategory(
            title = "Servicio de la deuda",
            items = listOf(
                "Cuotas mensuales de préstamos personales y tarjetas de crédito"
            )
        )
    )
    override val cashFlowTitle: String = "Flujo de caja (Cash Flow):"
    override val cashFlowFormula: String = "(Ingresos - Gastos)"
    override val savingsRateTitle: String = "Tasa de ahorro:"
    override val savingsRateFormula: String = "(Cash Flow / Ingresos) * 100%"

    override val block2Title: String = "2. Patrimonio (Σ)"
    override val block2Subtitle: String = "Patrimonio líquido, financiero e inmobiliario"
    override val liquidAssetsLabel: String = "Líquido (efectivo, cuentas corrientes, depósitos a la vista)"
    override val financialAssetsLabel: String = "Financiero (acciones, bonos, ETF, fondos, cuenta de valores)"
    override val propertyAssetsLabel: String = "Inmobiliario / Físico (inmuebles, vehículos, bienes de valor)"
    override val assetsBreakdownName: String = "Patrimonio"
    override val assetsHintCollapsed: String = "¿Qué incluye el \"Patrimonio\"? (ayuda)"
    override val assetsHintExpanded: String = "Ocultar desglose de \"Patrimonio\""
    override val assetsCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Activos líquidos",
            items = listOf(
                "Efectivo disponible en cualquier moneda",
                "Saldos en cuentas corrientes y de débito",
                "Cuentas de ahorro de alta remuneración y fondos monetarios",
                "Depósitos a corto plazo (hasta 1–3 meses)"
            )
        ),
        BreakdownCategory(
            title = "Activos financieros (inversiones)",
            items = listOf(
                "Acciones cotizadas, ETF, fondos de inversión",
                "Bonos y deuda pública (letras, obligaciones del Estado)",
                "Cuentas de valores y planes de inversión",
                "Depósitos a plazo fijo de larga duración",
                "Metales preciosos (lingotes, monedas de inversión)",
                "Criptomonedas y activos digitales",
                "Planes de pensiones y seguros de ahorro"
            )
        ),
        BreakdownCategory(
            title = "Bienes físicos (patrimonio material)",
            items = listOf(
                "Inmuebles residenciales (vivienda habitual, segundas residencias, parcelas)",
                "Locales comerciales, plazas de garaje, trasteros",
                "Vehículos (coches, motos, embarcaciones)",
                "Maquinaria, equipamiento, antigüedades, joyas",
                "Participaciones en empresas operativas no cotizadas"
            )
        )
    )
    override val totalAssetsTitle: String = "Patrimonio total (Σ):"
    override val totalAssetsFormula: String = "(Líquido + Financiero + Inmobiliario)"
    override val toggleEmergencyFundTitle: String = "Incluir activos financieros en el fondo de emergencia"
    override val toggleEmergencyFundSubOn: String = "Fondo = Líquido + Financiero"
    override val toggleEmergencyFundSubOff: String = "Fondo = Solo líquido"

    override val block3Title: String = "3. Pasivo & Deudas"
    override val block3Subtitle: String = "Hipotecas, préstamos, tarjetas y obligaciones"
    override val liabilitiesLabel: String = "Pasivo (todas las deudas y obligaciones)"
    override val liabilitiesBreakdownName: String = "Pasivo"
    override val liabilitiesHintCollapsed: String = "¿Qué incluye el \"Pasivo\"? (ayuda)"
    override val liabilitiesHintExpanded: String = "Ocultar desglose de \"Pasivo\""
    override val liabilitiesCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Deudas garantizadas & a largo plazo",
            items = listOf(
                "Capital pendiente de la hipoteca de la vivienda",
                "Financiación del vehículo (saldo restante)",
                "Préstamos con garantía hipotecaria o préstamos para reformas"
            )
        ),
        BreakdownCategory(
            title = "Préstamos personales & a corto plazo",
            items = listOf(
                "Préstamos personales al consumo",
                "Saldos pendientes en tarjetas de crédito y líneas de crédito",
                "Financiaciones en cuotas (BNPL), microcréditos"
            )
        ),
        BreakdownCategory(
            title = "Deudas privadas",
            items = listOf(
                "Cantidades adeudadas a familiares, parientes o amigos",
                "Pagarés y contratos privados de préstamo"
            )
        ),
        BreakdownCategory(
            title = "Otras obligaciones financieras",
            items = listOf(
                "Deudas tributarias, sanciones, reclamaciones judiciales",
                "Recibos o gastos de comunidad pendientes"
            )
        )
    )
    override val netWorthTitle: String = "Patrimonio neto:"
    override val netWorthFormula: String = "(Activos - Pasivo)"

    override val block4Title: String = "4. Inversiones, Inflación & Impuestos"
    override val block4Subtitle: String = "Parámetros de rentabilidad, poder adquisitivo e impuestos sobre plusvalías"
    override val nominalReturnLabel: String = "Rentabilidad nominal %"
    override val inflationLabel: String = "Inflación %"
    override val capitalGainsTaxLabel: String = "Impuesto sobre plusvalías (%)"
    override val capitalGainsTaxBreakdownName: String = "Impuesto sobre plusvalías"
    override val capitalGainsTaxHintCollapsed: String = "¿Cómo se calcula el impuesto sobre plusvalías? (ayuda)"
    override val capitalGainsTaxHintExpanded: String = "Ocultar detalles de fiscalidad de plusvalías"
    override val capitalGainsTaxInstruction: String = "Introduce el tipo impositivo sobre las plusvalías. El modelo estima el tipo efectivo sobre las retiradas en la jubilación."
    override val capitalGainsTaxFormula: String = "Tipo efectivo e = clamp(tipo introducido × g, 0%, 50%)\nCapital objetivo = V / (1 − e)"
    private val fireTaxExplanation: List<String> = listOf(
        "El impuesto sobre las plusvalías se estima de forma simplificada, incluso sin activos financieros en la actualidad. Se omite el coste fiscal de adquisición.",
        "W es la suma de los gastos de jubilación pendientes y V su valor actual antes de impuestos. Ambos incluyen gastos temporales y reducciones de gastos diferidas.",
        "Proporción financiada con plusvalías g = clamp(1 − V/W, 0%, 95%) (si W > 0, de lo contrario 0)",
        "El tipo efectivo es cero si los gastos son nulos, la edad no es válida, el horizonte se agota o la rentabilidad real no supera el 0,01%. Si FIRE es inalcanzable, la exportación completa de resultados indica 0% porque falta el momento de jubilación para estimar el tipo."
    )
    override val capitalGainsTaxCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = capitalGainsTaxBreakdownName,
            items = fireTaxExplanation
        )
    )
    override val investmentsBreakdownName: String = "Inversiones & Inflación"
    override val investmentsHintCollapsed: String = "¿Qué considerar en \"Inversiones & Inflación\"? (ayuda)"
    override val investmentsHintExpanded: String = "Ocultar ayuda de inversiones e inflación"
    override val investmentsCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Rentabilidad nominal anual (% anual)",
            items = listOf(
                "Rendimiento medio ponderado esperado de tu cartera global de inversión",
                "Intereses devengados por depósitos bancarios y cuentas remuneradas",
                "Cupones de bonos y dividendos estimados de acciones",
                "Referencia en mercados desarrollados: 6–9% anual",
                "Referencia en mercados emergentes: 10–16% anual en divisa local"
            )
        ),
        BreakdownCategory(
            title = "Inflación anual esperada (% anual)",
            items = listOf(
                "Objetivos oficiales de los bancos centrales y previsiones macroeconómicas",
                "Inflación personal calculada sobre tu propia cesta de consumo",
                "Promedio histórico registrado en los últimos 5–10 años",
                "Referencia en economías avanzadas: en torno al 2–3% anual",
                "Referencia en mercados emergentes: habitualmente 5–9% anual"
            )
        ),
        BreakdownCategory(
            title = "Rentabilidad real del capital (Ecuación de Fisher)",
            items = listOf(
                "Fórmula: ((1 + Rentabilidad nominal) / (1 + Inflación) - 1) * 100%",
                "Crecimiento neto del poder adquisitivo descontando el efecto de la inflación",
                "Rendimiento real típico: 3–5% anual para economías avanzadas",
                "Una tasa positiva (> 0%) protege el patrimonio de la devaluación y genera riqueza real"
            )
        )
    )
    override val realReturnTitle: String = "Rentabilidad real del capital:"
    override val realReturnFormula: String = "(1 + Rentabilidad nominal) / (1 + Inflación) - 1"

    override val block5Title: String = "5. Edad & Horizonte de planificación"
    override val block5Subtitle: String = "Parámetros para la planificación de la jubilación"
    override val birthDateLabel: String = "Fecha de nacimiento (AAAA-MM-DD)"
    override val invalidBirthDateError: String = "Introduce una fecha de nacimiento válida"
    override val lifeExpectancyLabel: String = "Esperanza de vida (años)"
    override val lifeExpectancyError: String = "La esperanza de vida debe ser mayor que tu edad actual y no superar los 120 años"
    override val lifeExpectancyUsedValueFormat: (years: Int) -> String = { years -> "Cálculo: $years ${plural(years, yearPluralForms)}" }
    override val fireHorizonBreakdownName: String = "Edad & Horizonte FIRE"
    override val fireHorizonHintCollapsed: String = "¿Cómo definir la edad y la esperanza de vida? (ayuda)"
    override val fireHorizonHintExpanded: String = "Ocultar ayuda sobre edad y horizonte"
    override val fireHorizonInstruction: String = "Introduce tu fecha de nacimiento y la esperanza de vida estimada basándote en las referencias y recomendaciones a continuación."
    override val fireHorizonCategories: List<BreakdownCategory> = listOf(
        BreakdownCategory(
            title = "Fecha de nacimiento y edad actual",
            items = listOf(
                "Sirve para calcular los hitos de capital acumulado por edad (Fidelity)",
                "Define el plazo temporal restante para el efecto del interés compuesto",
                "Orienta la asignación idónea de activos entre crecimiento y preservación"
            )
        ),
        BreakdownCategory(
            title = "Esperanza de vida objetivo (Años)",
            items = listOf(
                "La edad máxima contemplada por tu modelo financiero de jubilación",
                "Valores demográficos de referencia: 80–84 para hombres, 85–89 para mujeres",
                "Por prudencia y seguridad financiera, se recomienda fijar 85–95 años",
                "Una edad objetivo mayor alarga el periodo para el que se planifican los gastos."
            )
        ),
        BreakdownCategory(
            title = "Horizonte de planificación (Años)",
            items = listOf(
                "Fórmula: Esperanza de vida menos Edad actual",
                "El periodo completo durante el cual tu patrimonio debe sostener tus gastos",
                "Parámetro matemático esencial para calcular el capital FIRE objetivo"
            )
        )
    )
    override val horizonTitle: String = "Horizonte de planificación:"
    override val horizonFormula: String = "(Esperanza de vida - Edad actual)"
    override val horizonValueFormat: (horizon: Int, age: Int) -> String = { horizon, _ -> "$horizon ${plural(horizon, yearPluralForms)}" }

    override val calculateButtonText: String = "Ver métricas"
    override val exportButtonText: String = "Exportar resultados"
    override val exportChooserTitle: String = "Exportar resultados"

    override val metricsHeaderTitle: String = "Métricas Calculadas"
    override val metricsHeaderSubtitle: String = "Indicadores financieros clave con fórmulas & valoración"
    override val categoryAll: String = "Todas"
    override val categoryCashFlow: String = "Flujo de caja"
    override val categoryCapitalRisks: String = "Patrimonio & Riesgos"
    override val categoryBenchmarks: String = "Referencias"
    override val metricCardInfo: String = "Info"
    override val metricCardHide: String = "Ocultar"
    override val metricCardFormulaPrefix: String = "Fórmula: "
    override val metricCardExpand: String = "Desplegar"
    override val metricCardCollapse: String = "Plegar"

    override val metricCashFlowTitle: String = "Flujo de caja (Cash Flow)"
    override val metricCashFlowFormula: String = "(Ingresos - Gastos)"
    override val metricCashFlowDesc: String = "Cash Flow. Saldo neto de entradas y salidas de dinero por periodo.\n\n• Valor positivo (> 0): Ganas más de lo que gastas.\n• Cero o negativo (≤ 0): Los ingresos apenas cubren o son inferiores a los gastos."
    override val metricCashFlowPositiveSub: String = "Superávit presupuestario positivo"
    override val metricCashFlowNeutralSub: String = "Ingresos iguales a los gastos"
    override val metricCashFlowNegativeSub: String = "Déficit presupuestario"

    override val metricSavingsRateTitle: String = "Tasa de ahorro"
    override val metricSavingsRateFormula: String = "(Cash Flow / Ingresos) * 100%"
    override val metricSavingsRateDesc: (String, String) -> String = { neutral, positive -> "Se recomienda aspirar a una tasa de ahorro superior al ${positive}% de los ingresos del hogar.\n\n• Menor o igual a ${neutral}%: Negativo; de ${neutral}% a ${positive}%: Neutro; superior a ${positive}%: Positivo." }
    override val metricSavingsRateSub: (String, String) -> String = { neutral, positive -> "Menor o igual a ${neutral}%: Negativo; de ${neutral}% a ${positive}%: Neutro; superior a ${positive}%: Positivo." }

    override val metricEmergencyFundTitle: String = "Fondo de emergencia"
    override val metricEmergencyFundFormula: String = "(Activos líquidos)"
    override val metricEmergencyFundDesc: String = "Colchón de seguridad para afrontar imprevistos (enfermedad, desempleo, averías urgentes) sin recurrir a endeudamiento costoso."
    override val metricEmergencyFundSubLiquidPlusFin: String = "Líquido + Financiero"
    override val metricEmergencyFundSubOnlyLiquid: String = "Solo líquido"

    override val metricSafetyMonthsTitle: String = "Colchón de seguridad (Meses)"
    override val metricSafetyMonthsFormula: String = "(Fondo de emergencia / Gastos mensuales)"
    override val metricSafetyMonthsDesc: (String, String, String) -> String = { neutral, positive, excellent -> "Número de meses de gastos corrientes que puedes cubrir recurriendo únicamente a tu fondo de emergencia.\n\n• Objetivo mínimo: ${neutral}–${positive} meses de gastos básicos (vivienda, comida, suministros). Protege en periodos de cambio.\n• Objetivo ideal: Hasta ${excellent} meses para la máxima solvencia, en especial para autónomos o familias." }
    override val metricSafetyMonthsSub: (String, String, String) -> String = { neutral, positive, excellent -> "Norma: ${neutral}–${positive} m, Ideal: ${excellent}+ m" }
    override val monthsSuffix: String = "meses"

    override val metricDebtRatioTitle: String = "Ratio de endeudamiento (Debt-to-Asset)"
    override val metricDebtRatioFormula: String = "(Pasivo / Activos)"
    override val metricDebtRatioDesc: (String, String, String, String) -> String = { zero, positive, neutral, critical -> "Mide la proporción del patrimonio financiada con deuda, reflejando el nivel de riesgo financiero.\n\n• ${zero} – ${positive}: Excelente solvencia, patrimonio financiado casi en su totalidad con fondos propios\n• ${positive} – ${neutral}: Nivel de endeudamiento equilibrado para un hogar\n• Superior a ${neutral}: Riesgo elevado, gran dependencia de acreedores\n• Superior a ${critical}: Las deudas superan el valor del patrimonio (riesgo de insolvencia)" }
    override val metricDebtRatioLowSub: String = "Riesgo bajo (excelente)"
    override val metricDebtRatioHighSub: String = "Riesgo de deuda elevado"

    override val metricNetWorthTitle: String = "Patrimonio neto"
    override val metricNetWorthFormula: String = "(Activos - Pasivo)"
    override val metricNetWorthDesc: String = "Valor total de los bienes menos el total de las deudas. Representa lo que realmente te pertenece una vez canceladas todas las obligaciones."
    override val metricNetWorthSubPrefix: String = "Patrimonio total: "
    override val metricNetWorthNegativeSub: String = "Patrimonio neto negativo (¡déficit!)"
    override val metricNetWorthAssetsFormat: (prefix: String, amount: String) -> String = { prefix, amount -> "$prefix$amount" }
    override val metricNetWorthNegativeAssetsFormat: (prefix: String, amount: String, negative: String) -> String = { prefix, amount, negative -> "$prefix$amount ($negative)" }

    override val metricFidelityTitle: String = "Referencia: Hitos de capital Fidelity"
    override val metricFidelityFormula: String = "Ingresos anuales * Multiplicador"
    override val metricFidelityDesc: String = "Hitos Fidelity: a los 30 años — 1x, 40 — 3x, 50 — 6x, 60 — 8x y 67 — 10x los ingresos anuales. La app interpola linealmente y aplica 0,5x antes de los 25 años. Se contabilizan los activos líquidos y financieros deduciendo las deudas no cubiertas por inmuebles; los bienes inmobiliarios quedan excluidos.\n\nEjemplo: a los 40 años con 100.000 de ingresos anuales, el objetivo es 300.000.\n\nNota: Esta aplicación no tiene vinculación con Fidelity Investments y emplea estos hitos con fines puramente divulgativos."
    override val metricFidelitySubFormat: (age: Int, mult: String) -> String = { age, mult -> "Edad: $age años | Multiplicador: ${mult}x" }
    override val metricFidelityProgress: String = "Progreso hacia el objetivo Fidelity:"
    override val metricFidelityCapitalFormat: (capital: String) -> String = { capital -> "Capital considerado: $capital" }
    override val fidelityProgressRatioFormat: (String, String) -> String = { capital, target -> "($capital de $target)" }

    override val metricCfsTitle: String = "Tasa de libertad financiera (CFS)"
    override val metricCfsFormula: String = "(Patrimonio neto incluidos inmuebles / Gastos anuales)"
    override val metricCfsDesc: (String, String, String, String, String, String) -> String = { debt, buffer, neutral, positive, stability, independence -> "Patrimonio neto = todos los activos, incluidos inmuebles, menos todas las deudas. Esta métrica no significa que puedas vivir de las rentas; la pestaña FIRE analiza esa viabilidad excluyendo los inmuebles.\n\nMide cuántos años de gastos corrientes están cubiertos por tu patrimonio neto.\n\n• CFS < ${debt} — Estás en deuda neta\n• CFS >= $debt y < $buffer — Colchón de emergencia mínimo\n• CFS >= $buffer y < $neutral — Etapa inicial de acumulación de capital\n• CFS >= $neutral y < $positive — Etapa de inversión a largo plazo\n• CFS >= $positive y < $stability — Los rendimientos generan ingresos tangibles\n• CFS >= ${stability} y < ${independence} — Firme estabilidad financiera\n• CFS >= ${independence} — Independencia financiera completa alcanzada" }

    override val metricRealReturnTitle: String = "Rentabilidad real del capital, %"
    override val metricRealReturnFormula: String = "(1 + Rentabilidad nominal) / (1 + Inflación) - 1"
    override val metricRealReturnDesc: String = "Crecimiento real del poder adquisitivo tras deducir la inflación del rendimiento nominal. Refleja la creación efectiva de riqueza."
    override val metricRealReturnSubFormat: (nom: String, infl: String) -> String = { nom, infl -> "Nominal: $nom | Inflación: $infl" }
    override val metricUnavailableValue: String = "—"

    override val scoreUnavailable: String = "Puntuación no disponible"
    override val scoresHeaderTitle: String = "Evaluación financiera"
    override val scoresShareReportChooser: String = "Compartir informe"
    override val scoresGaugeOutOf: (max: Int) -> String = { max -> "de $max" }
    override val scoresTotalResult: (score: String) -> String = { score -> "Resultado global: $score de 10" }
    override val scoreOutOfTen: (score: Int) -> String = { score -> "$score de 10" }
    override val scoreSlashOutOfTen: (score: String) -> String = { score -> "$score / 10" }
    override val savingsRateScoreComment: (rate: Double, sr: String, positiveThreshold: String) -> String = { rate, sr, positiveThreshold ->
        when {
            rate > com.example.domain.FinancialMetricEvaluator.SAVINGS_RATE_POSITIVE_THRESHOLD -> "Referencia superior al ${positiveThreshold}%. Mantienes una tasa excelente ($sr)."
            rate > com.example.domain.FinancialMetricEvaluator.SAVINGS_RATE_NEUTRAL_THRESHOLD -> "Referencia superior al ${positiveThreshold}%. Hasta ${positiveThreshold}% inclusive, el valor es neutro ($sr)."
            else -> "Referencia superior al ${positiveThreshold}%. Un valor nulo o negativo ($sr) es desfavorable: los gastos igualan o superan a los ingresos."
        }
    }
    override val safetyMonthsScoreComment: (months: Double, monthsText: String, neutral: String, positive: String, excellent: String) -> String = { months, monthsText, neutral, positive, excellent ->
        when {
            months >= com.example.domain.FinancialMetricEvaluator.SAFETY_MONTHS_TIER_EXCELLENT -> "Mínimo ${neutral}–${positive} meses, ideal ${excellent}+ meses. Resultado excelente: el colchón supera ${excellent} meses ($monthsText)."
            months >= com.example.domain.FinancialMetricEvaluator.SAFETY_MONTHS_POSITIVE_THRESHOLD -> "Mínimo ${neutral}–${positive} meses, ideal ${excellent}+ meses. Buen colchón ($monthsText), objetivo de ${positive} meses alcanzado."
            months >= com.example.domain.FinancialMetricEvaluator.SAFETY_MONTHS_NEUTRAL_THRESHOLD -> "Mínimo ${neutral}–${positive} meses, ideal ${excellent}+ meses. Colchón básico ($monthsText), se recomienda ampliar a ${positive}–${excellent} meses."
            else -> "Mínimo ${neutral}–${positive} meses, ideal ${excellent}+ meses. Colchón insuficiente ($monthsText), riesgo financiero elevado."
        }
    }
    override val debtComment1: (String, String) -> String = { positive, neutral -> "$positive – $neutral: Endeudamiento equilibrado, compromisos financieros controlados." }

    override val auditorOpinionTitle: String = "Dictamen del Auditor"
    override val auditorOpinionSubtitle: (count: Int) -> String = { count -> "Indicadores de la auditoría: $count" }
    override val auditAssessmentCoverage: (coverage: Int) -> String = { coverage -> "Evaluación incompleta · se ha tenido en cuenta el $coverage % de los pesos originales. Los indicadores no disponibles se muestran abajo." }
    override val auditInsufficientAssessmentCoverage: (coverage: Int, minimum: Int) -> String = { coverage, minimum -> "Cobertura: $coverage %. Mínimo necesario: $minimum %." }
    override val assessmentMethodologyTitle: String = "Método de cálculo"
    override val assessmentMethodologyIndicatorLabel: String = "Indicador"
    override val assessmentMethodologyWeightLabel: String = "Peso"
    override val assessmentGroupBudget: String = "Presupuesto"
    override val assessmentGroupReserve: String = "Reserva"
    override val assessmentGroupDebt: String = "Deudas"
    override val assessmentGroupCapital: String = "Patrimonio"
    override val metricUnavailableWithoutExpenses: String = "No disponible si los gastos son cero"
    override val metricEmergencyFundNotAssessed: String = "Si los gastos son cero, no se puede evaluar si la reserva es suficiente."
    override val assessmentMethodologyBody: (cap: String, minimumCoverage: Int) -> String = { cap, minimumCoverage ->
        """
        Los indicadores reciben puntuaciones enteras de 0 a 10. La puntuación global se redondea a un decimal. Algunos indicadores están correlacionados, como la reserva y los meses de gastos cubiertos, o los indicadores de deuda y patrimonio.

        La media ponderada de cada grupo excluye los indicadores no disponibles y el grupo conserva su peso. Si falta un grupo entero, se recalcula la puntuación con los pesos de los grupos restantes. La cobertura es la proporción de los pesos originales de los indicadores disponibles. La puntuación global requiere una cobertura de al menos el $minimumCoverage %. Las puntuaciones completas y parciales solo son comparables de forma orientativa.

        Con patrimonio neto negativo o deudas sin activos, la puntuación global se limita a $cap.

        Fidelity es una referencia general basada en la edad y los ingresos. El déficit presupuestario afecta a la puntuación aunque se haya previsto recurrir a los ahorros.

        Este método de evaluación es obra del autor. No garantiza el bienestar financiero. La proyección FIRE se calcula por separado.
        """.trimIndent()
    }

    override val auditUnavailableSection: (count: Int) -> String = { count -> "Indicadores sin puntuación: $count" }
    override val auditNoScore: String = "Sin puntuación"
    override val auditForecastOnly: String = "Supuesto de la proyección · excluido del total"
    override val auditUnavailableBudget: String = "Los ingresos y los gastos son cero."
    override val auditUnavailableExpenses: String = "Los gastos mensuales son cero."
    override val auditUnavailableAge: String = "La referencia por edad requiere una fecha de nacimiento válida."
    override val auditUnavailableIncome: String = "La referencia por edad no está disponible si los ingresos son cero."
    override val auditUnavailableData: String = "Los datos son insuficientes para asignar una puntuación."
    override val shareAuditorOpinionChooser: String = "Compartir dictamen del auditor"
    override val exportAuditorOpinionButtonText: String = "Exportar dictamen"
    override val positiveBadgeText: (count: Int) -> String = { count -> "🟢 $count positivos" }
    override val neutralBadgeText: (count: Int) -> String = { count -> "🟡 $count neutros" }
    override val negativeBadgeText: (count: Int) -> String = { count -> "🔴 $count negativos" }
    override val positiveSectionTitle: (count: Int) -> String = { count -> "Indicadores positivos ($count)" }
    override val neutralSectionTitle: (count: Int) -> String = { count -> "Indicadores neutros ($count)" }
    override val negativeSectionTitle: (count: Int) -> String = { count -> "Indicadores negativos ($count)" }
    override val positiveEmptyText: String = "No se identificaron factores positivos por ahora. Se recomienda optimizar ingresos y gastos."
    override val neutralEmptyText: String = "No hay indicadores neutros — todas las métricas están en zona positiva o crítica."
    override val negativeEmptyText: String = "🎉 ¡No se detectaron factores de riesgo críticos — todos los indicadores están en zona segura!"

    override val fireHeroTitle: String = "Independencia Financiera, FIRE"
    override val fireHeroSubtitle: String = "Horizonte de jubilación y proyección de capital"
    override val fireSubtabBase: String = "FIRE"
    override val fireSubtabSimulation: String = "Simulación"
    override val fireTimeToRetire: String = "Tiempo hasta la jubilación:"
    override val fireYearsSuffix: String = " años"
    override val fireHeroAssumption: String = "El cálculo FIRE usa el capital disponible después de descontar las deudas no cubiertas."
    override val fireRetirementAgeLabel: String = "Edad de jubilación:"
    override val fireRetirementAgeValue: (age: String) -> String = { age -> "$age años" }
    override val fireTargetCapitalLabel: String = "Capital objetivo necesario:"
    override val fireParamsTitle: String = "Parámetros de Edad & Horizonte"
    override val fireBirthDateLabel: String = "Fecha de nacimiento:"
    override val fireCurrentAgeLabel: String = "Edad actual:"
    override val fireCurrentAgeValue: (age: Int) -> String = { age -> "$age años" }
    override val fireLifeExpectancyLabel: String = "Esperanza de vida:"
    override val fireLifeExpectancyValue: (exp: Int) -> String = { exp -> "$exp años" }
    override val fireHorizonLabel: String = "(Esperanza de vida - Edad actual):"
    override val fireHorizonValue: (h: Int) -> String = { h -> "$h años" }
    override val fireRealReturnLabel: String = "Rentabilidad real del capital:"
    override val fireTrajectoryTitle: String = "Trayectoria de acumulación de capital"
    override val fireTrajectorySubtitle: String = "Los valores por debajo de cero indican un déficit de financiación."
    override val fireChartBaseForecast: String = "Proyección base del capital."
    override val fireChartAxes: (String, String, String, String) -> String = { minAge, maxAge, minCapital, maxCapital -> "Eje horizontal: edad de $minAge a $maxAge años. Eje vertical: capital de $minCapital a $maxCapital." }
    override val fireChartDataPoint: (String, String, String) -> String = { age, accumulated, required -> "Edad: $age años. Capital neto disponible: $accumulated; capital necesario: $required." }
    override val fireSliderAccessibility: (String, String, String, String, String) -> String = { value, adjustment, min, max, step -> "Valor actual: $value. Ajuste: $adjustment. Rango de ajuste: de $min a $max. Paso: $step." }
    override val fireSliderReductionAccessibility: String = "Un ajuste positivo reduce los gastos mensuales; uno negativo los aumenta."
    override val firePercentagePoints: (String) -> String = { value -> "$value puntos porcentuales" }
    override val fireChartAccumulated: String = "Capital neto disponible"
    override val fireChartRequired: String = "Capital necesario"
    override val fireChartYearsSuffix: String = " a."
    override val fireChartFirePoint: (age: String) -> String = { age -> "FIRE: $age a." }
    override val fireSimTimeLabel: String = "Plazo FIRE"
    override val fireSimAgeLabel: String = "Edad FIRE"
    override val fireSimDeltaLabel: String = "Cambio del plazo"
    override val fireSimNoChanges: String = "Sin cambios"
    override val fireSimChangesCount: (count: Int) -> String = { count -> "Cambios: $count" }
    override val fireSimSummaryTitle: String = "Resultado de la simulación"
    override val fireSimEarlier: (diff: String, target: String, age: String) -> String = { diff, target, age -> "⚡ ¡Jubilación alcanzada $diff años antes (en $target años, a la edad de $age años)!" }
    override val fireSimLater: (diff: String, target: String, age: String) -> String = { diff, target, age -> "⏳ Plazo para la jubilación aumentado en $diff años (en $target años, a la edad de $age años)." }
    override val fireSimSame: (target: String) -> String = { target -> "El horizonte de jubilación permanece sin cambios (en $target años)." }
    override val fireSimWithoutBase: (target: String, age: String) -> String = { target, age -> "Jubilación alcanzable en $target años (a la edad de $age años)." }
    override val fireUnreachableText: String = "Inalcanzable con los parámetros actuales"
    override val fireUnreachableShortText: String = "Inalcanzable"
    override val fireUnreachableSimulationText: String = "Inalcanzable con los parámetros de simulación"
    override val fireReachedBaseText: String = "Objetivo FIRE alcanzado"
    override val fireReachedSimulationText: String = "Objetivo FIRE alcanzado en el escenario"
    override val fireLessThanTenthYearText: String = "Menos de 0,1 años"
    override val fireHorizonExhaustedText: String = "Horizonte de planificación agotado"
    override val fireSimCashFlowRow: String = "Flujo de caja (ahorro):"
    override val fireSimExpensesRow: String = "Gastos mensuales:"
    override val fireSimNetWorthRow: String = "Patrimonio neto:"
    override val fireSimPropertyRow: String = "Aumento de valor físico (al liquidar préstamo):"
    override val fireSimSliderTitle: String = "Simulador \"¿Qué pasaría si...?\""
    override val fireSimReset: String = "Restablecer"
    override val fireSimFineTuning: String = "Ajuste fino (deslizadores):"
    override val fireSliderSavings: String = "Ahorro mensual:"
    override val fireSliderExpenses: String = "Gastos mensuales:"
    override val fireSliderReturn: String = "Rentabilidad real del capital:"
    override val fireSliderBaseSuffix: String = " sobre la base"
    override val fireSliderBaseReturnSuffix: String = "% sobre la base"
    override val fireSliderFrom: (v: String) -> String = { v -> "desde $v" }
    override val fireSliderStep: (v: String) -> String = { v -> "paso $v" }
    override val fireSliderTo: (v: String) -> String = { v -> "hasta +${v.trim().trimStart('+')}" }
    override val fireSliderInc: String = "aumento"
    override val fireSliderDec: String = "reducc."

    override val scenarioHeaderTitle: String = "Panel de Escenarios (Pruebas de estrés)"
    override val scenarioHeaderSubtitle: String = "El efecto conjunto de deslizadores y opciones se acumula y calcula conjuntamente, reflejándose en las cifras y en el gráfico:"
    override val scenarioTotalBadge: (count: Int) -> String = { count -> "Total: $count" }
    override val scenarioPositiveTitle: String = "Eventos favorables"
    override val scenarioPositiveActive: (count: Int) -> String = { count -> "Activos: $count" }
    override val scenarioPositiveSubtitle: String = "Acontecimientos que aceleran la acumulación de capital y la jubilación:"
    override val scenarioNegativeTitle: String = "Eventos desfavorables"
    override val scenarioNegativeActive: (count: Int) -> String = { count -> "Activos: $count" }
    override val scenarioNegativeSubtitle: String = "Pruebas de estrés, imprevistos y situaciones de crisis:"
    override val scenarioParamsPrefix: String = "Parámetros: "

    override val scenarioSalaryIncreaseTitle: String = "Aumento salarial"
    override val scenarioSalaryIncreaseParam: (String) -> String = { percent -> "ingresos +${percent}% al mes, permanente" }
    override val scenarioSalaryIncreaseDesc: (amt: String) -> String = { amt -> "Subida de ingresos: +$amt/mes" }

    override val scenarioMarketGrowthTitle: (String) -> String = { percent -> "Crecimiento del mercado +${percent}%" }
    override val scenarioMarketGrowthParam: (String) -> String = { percent -> "ETF +${percent}%" }
    override val scenarioMarketGrowthDesc: (amt: String) -> String = { amt -> "Revalorización de cartera: +$amt" }

    override val scenarioExpenseOptTitle: String = "Optimización de gastos"
    override val scenarioExpenseOptParam: (String) -> String = { percent -> "−${percent}% en gastos mensuales, permanente" }
    override val scenarioExpenseOptDesc: (amt: String) -> String = { amt -> "Ahorro recurrente: -$amt/mes" }

    override val scenarioRelocationTitle: String = "Mudanza a una región más económica"
    override val scenarioRelocationParam: (String) -> String = { percent -> "−${percent}% en gastos mensuales, permanente" }
    override val scenarioRelocationDesc: (amt: String) -> String = { amt -> "Reducción del coste de vida: -$amt/mes" }

    override val scenarioInheritanceTitle: String = "Herencia o donación monetaria"
    override val scenarioInheritanceParam: (String) -> String = { percent -> "aportación puntual del ${percent}% del ingreso mensual" }
    override val scenarioInheritanceDesc: (amt: String) -> String = { amt -> "Entrada de capital: +$amt (en activos líquidos)" }

    override val scenarioPropertySaleTitle: String = "Venta de bienes (coche, inmueble)"
    override val scenarioPropertySaleParam: (String) -> String = { percent -> "ingreso puntual de hasta el ${percent}% del ingreso mensual" }
    override val scenarioPropertySaleDesc: (amt: String) -> String = { amt -> "Ingreso por venta: +$amt (en activos líquidos)" }

    override val scenarioChildrenSelfSufficientTitle: String = "Independencia económica de los hijos"
    override val scenarioChildrenSelfSufficientParam: (String, String) -> String = { percent, years -> "gastos −${percent}% en $years años (gastos de hijos ya incluidos)" }
    override val scenarioChildrenSelfSufficientDesc: (amt: String, years: String) -> String = { amt, years -> "Reducción de gastos: -$amt/mes (en $years años)" }

    override val scenarioJobLossTitle: String = "Pérdida de empleo"
    override val scenarioJobLossParam: (String) -> String = { months -> "Ingresos suspendidos los primeros $months meses antes de FIRE y luego restablecidos" }
    override val scenarioJobLossDesc: (String) -> String = { amount -> "Posible pérdida de ingresos en todo el periodo: $amount" }

    override val scenarioMarketCrashTitle: (String) -> String = { percent -> "Desplome de mercado −${percent}%" }
    override val scenarioMarketCrashParam: (String) -> String = { percent -> "ETF −${percent}%" }
    override val scenarioMarketCrashDesc: (percent: String, amt: String) -> String = { percent, amt -> "Caída de cartera de ${percent}% ($amt)" }

    override val scenarioMortgageTitle: String = "Hipoteca de vivienda"
    override val scenarioMortgageParam: (String, String) -> String = { percent, years -> "${percent}% de ingresos durante $years años" }
    override val scenarioMortgageDesc: (pay: String, years: String) -> String = { pay, years -> "Cuota: $pay/mes ($years años)" }

    override val scenarioCarLoanTitle: String = "Préstamo para coche"
    override val scenarioCarLoanParam: (String, String) -> String = { percent, years -> "${percent}% de ingresos durante $years años" }
    override val scenarioCarLoanDesc: (pay: String, years: String) -> String = { pay, years -> "Cuota: $pay/mes ($years años)" }

    override val scenarioLargeExpenseTitle: String = "Gasto extraordinario elevado"
    override val scenarioLargeExpenseParam: (String) -> String = { percent -> "gasto único del ${percent}% del ingreso mensual de base" }
    override val scenarioLargeExpenseDesc: (amt: String) -> String = { amt -> "Gasto inmediato de $amt. La parte no cubierta se convierte en deuda." }

    override val scenarioInflationTitle: String = "Subida de costes"
    override val scenarioInflationParam: (String) -> String = { percent -> "+${percent}% en gastos mensuales" }
    override val scenarioInflationDesc: (amt: String) -> String = { amt -> "Mayor coste mensual: +$amt/mes" }

    override val scenarioChildTitle: String = "Nacimiento de un hijo"
    override val scenarioChildParam: (String, String) -> String = { percent, years -> "+${percent}% en gastos durante $years años" }
    override val scenarioChildDesc: (amt: String, years: String) -> String = { amt, years -> "Gastos de crianza: +$amt/mes (durante $years años)" }

    override val disclaimerTitle: String = "Descargo de responsabilidad"
    override val disclaimerText: String = "Importante: Este proyecto es un desarrollo personal facilitado a título informativo «tal cual». El autor no se hace responsable de posibles fallos de funcionamiento, pérdidas de datos u otros perjuicios derivados del uso de este software. Todos los cálculos, fórmulas, métricas y simulaciones tienen una finalidad exclusivamente informativa y no constituyen asesoramiento financiero, de inversión ni fiscal personalizado. El uso se realiza bajo tu propia responsabilidad."
    override val assumptionsDisclaimerTitle: String = "Descargo de responsabilidad"
    override val assumptionsDisclaimerBody: (returnRate: String, inflation: String) -> String = { returnRate, inflation -> fireAssumptionsBody(returnRate, inflation) }
    override val fireAssumptionsTitle: String = "Supuestos del modelo"
    override val fireAssumptionsSummary: (returnRate: String, inflation: String) -> String = { returnRate, inflation ->
        "El modelo supone una rentabilidad nominal constante del $returnRate y una inflación del $inflation. Excluye otros impuestos, la secuencia de rentabilidades del mercado y la inflación de los ingresos."
    }
    override val fireAssumptionsBody: (returnRate: String, inflation: String) -> String = { returnRate, inflation ->
        listOf(
            fireAssumptionsSummary(returnRate, inflation),
            "B0 = L + F − max(0, D0 − P) − U\n" +
                "L y F son los activos líquidos y financieros tras aplicar los escenarios, P es el valor restante de los bienes materiales, D0 son las deudas iniciales y U es la nueva deuda del escenario sin cubrir. Los bienes materiales no generan rentabilidad de inversión. Se supone que los pagos de las deudas iniciales hasta P ya están incluidos en los gastos indicados. Un aumento de la deuda dentro de ese límite puede dejar FIRE igual si los gastos se mantienen. La deuda inicial que supera P y toda U reducen la posición de partida.",
            "La posición de partida puede ser negativa. En el gráfico, los valores por debajo de cero indican un déficit. El déficit no genera rentabilidad de inversión y tiene un interés real del 0% en el modelo. El ahorro futuro cubre primero el déficit. El capital disponible positivo y el ahorro posterior se consideran invertidos, aunque hoy no haya activos financieros. El modelo no evalúa la solvencia, los intereses reales de los contratos ni el plazo de los préstamos. Alcanzar FIRE no garantiza el pago de los préstamos reales, especialmente de la parte que se considera cubierta por P.",
            fireTaxExplanation.joinToString("\n") + "\n" + capitalGainsTaxFormula,
            "Con la pérdida de empleo se suspende el ingreso mensual indicado, incluida la subida salarial simulada, desde el inicio de la simulación durante 12 meses o hasta alcanzar FIRE si ocurre antes. Los gastos continúan. Si los 12 meses terminan antes de FIRE, el ingreso se recupera. El gasto extraordinario se aplica por separado, equivale a cinco ingresos mensuales de base y se paga de inmediato primero con activos líquidos y luego con activos financieros. La parte no cubierta constituye U.",
            "El horizonte es la esperanza de vida menos la edad actual. El modelo busca el primer punto en el que la posición es igual o superior a cero y cubre el objetivo, desde ahora en pasos de 0,01 años y sin incluir el final del horizonte. El plazo se muestra en décimas de año. Si ningún punto cumple los requisitos, FIRE es inalcanzable. Un cruce entre puntos puede pasar inadvertido.",
            "Es una referencia, no una previsión ni una garantía."
        ).joinToString("\n\n")
    }

    // Pluralization & Formats
    override val moneyFormat: String = "%3${'$'}s%1${'$'}s%2${'$'}s%4${'$'}s"
    override val countFormat: String = "%1${'$'}s\u00A0%2${'$'}s"
    override val checkboxPluralForms = PluralForms(one = "casilla", other = "casillas")
    override val yearPluralForms = PluralForms(one = "año", other = "años")
    override val monthPluralForms = PluralForms(one = "mes", other = "meses")
    override val pointPluralForms = PluralForms(one = "punto", other = "puntos")
    override val simulationBadgeSlidersSuffix: String = "deslizadores"
    override val simulationBadgeOnlySliders: String = "Deslizadores de ajuste"

    // Score & Safety Months formats
    override val safetyMonthsValueFormat: String = "%1${'$'}s meses"
    override val shareScoreReportTitle: String = "📊 Informe Financiero & Auditoría de Capital:"

    // CFS Stage descriptions
    override val cfsStageDebt: (String) -> String = { debt -> "CFS < $debt — Te encuentras en deuda neta" }
    override val cfsStageBuffer: (String, String) -> String = { debt, buffer -> "CFS >= $debt y < $buffer — Cuentas con un colchón de emergencia mínimo" }
    override val cfsStageCapital: (String, String) -> String = { buffer, neutral -> "CFS >= $buffer y < $neutral — Inicio de la creación de capital financiero" }
    override val cfsStageInvesting: (String, String) -> String = { neutral, positive -> "CFS >= $neutral y < $positive — Puedes comenzar a invertir a largo plazo" }
    override val cfsStageReturns: (String, String) -> String = { positive, stability -> "CFS >= $positive y < $stability — Los rendimientos generan ingresos tangibles. La inflación tiene mayor impacto en el capital" }
    override val cfsStageStability: (String, String) -> String = { stability, independence -> "CFS >= $stability y < $independence — Firme estabilidad financiera. ¿Cómo valoras tu tiempo insustituible?" }
    override val cfsStageIndependence: (String) -> String = { independence -> "CFS >= $independence — El patrimonio neto incluidos inmuebles supera $independence años de gastos" }

    // Auditor Opinion Share Text
    override val auditShareHeaderTitle: String = "📋 DICTAMEN DEL AUDITOR SOBRE TODOS LOS INDICADORES"
    override val auditShareTotalCountLine: String = "Total de indicadores analizados: %1${'$'}d"
    override val auditSharePositiveHeader: String = "🟢 INDICADORES POSITIVOS (%1${'$'}d):"
    override val auditSharePositiveEmpty: String = "• No se identificaron indicadores positivos"
    override val auditShareNeutralHeader: String = "🟡 INDICADORES NEUTROS (%1${'$'}d):"
    override val auditShareNeutralEmpty: String = "• No hay indicadores neutros"
    override val auditShareNegativeHeader: String = "🔴 INDICADORES NEGATIVOS (%1${'$'}d):"
    override val auditShareNegativeEmpty: String = "• No se detectaron factores críticos o negativos 🎉"
    override val auditShareGeneratedBy: String = "💡 Generado en la app \"Finanzas y FIRE\""
    override val auditShareDisclaimer: String = "⚠️ Importante: Este proyecto es un desarrollo personal facilitado a título informativo «tal cual». El autor no responde de fallos ni pérdidas. Todos los cálculos tienen finalidad informativa y no constituyen asesoramiento financiero. Uso bajo tu propia responsabilidad."

    // Auditor Indicators
    override val auditCashFlowTitle: String = "Flujo de caja (Cash Flow)"
    override val auditCashFlowPositive: String = "✅ Cash Flow (+%1${'$'}s/mes): Superávit presupuestario. Tus ingresos superan a tus gastos, creando una capacidad periódica de inversión para hacer crecer el patrimonio."
    override val auditCashFlowNeutral: String = "⚠️ Cash Flow (0 %1${'$'}s/mes): Presupuesto equilibrado (ingresos iguales a gastos). No hay excedente para ahorrar, por lo que el indicador es negativo."
    override val auditCashFlowNegative: String = "🚨 Cash Flow (%1${'$'}s/mes): Los gastos superan los ingresos. Si está previsto usar los ahorros, estos cubren el déficit y las reservas disminuyen."

    override val auditSavingsRateTitle: String = "Tasa de ahorro"
    override val auditSavingsRatePositive: (String, String) -> String = { value, threshold -> "✅ Capacidad de ahorro (Tasa: $value): Tasa de ahorro elevada (superior al ${threshold}%). Mantener esta tasa puede ayudar a acumular activos de forma constante." }
    override val auditSavingsRateNeutral: (String, String, String) -> String = { value, neutral, positive -> "ℹ️ Capacidad de ahorro (Tasa: $value): Rango neutro (entre $neutral y ${positive}%). El capital avanza de forma constante; optimizar gastos puede ayudar a superar el target de >${positive}%." }
    override val auditSavingsRateNegative: String = "🚨 Capacidad de ahorro (Tasa: %1${'$'}s): Flujo de caja nulo o negativo: tus ingresos actuales no aportan fondos a tu capital."

    override val auditEmergencyFundTitle: String = "Fondo de emergencia"
    override val auditEmergencyFundPositive: String = "✅ Fondo de emergencia (Volumen: %1${'$'}s): La reserva alcanza el objetivo en meses de gastos y puede ayudar a cubrir imprevistos."
    override val auditEmergencyFundNeutral: (String, String) -> String = { value, months -> "ℹ️ Fondo de emergencia (Volumen: $value): Colchón mínimo de base formado. Se aconseja elevarlo progresivamente hasta $months meses de gastos." }
    override val auditEmergencyFundNegative: String = "⚠️ Fondo de emergencia (Volumen: %1${'$'}s): Reserva críticamente baja. Alta vulnerabilidad ante gastos imprevistos y necesidad de préstamos."

    override val auditSafetyMonthsTitle: String = "Colchón de seguridad (Meses)"
    override val auditSafetyMonthsHigh: (String, String) -> String = { value, months -> "✅ Cojín financiero (Reserva: $value meses): Plenamente consolidado con amplio margen. Los riesgos por pérdida de ingresos están amortiguados. La liquidez por encima de $months meses conviene invertirla." }
    override val auditSafetyMonthsTarget: (String, String) -> String = { value, months -> "✅ Cojín financiero (Reserva: $value meses): Se ha alcanzado el objetivo de $months meses de gastos. La reserva puede ayudar a cubrir imprevistos." }
    override val auditSafetyMonthsNeutral: (String, String) -> String = { value, months -> "ℹ️ Cojín financiero (Reserva: $value meses): Colchón básico disponible; se recomienda ampliarlo a $months meses para mayor tranquilidad." }
    override val auditSafetyMonthsNegative: (String, String, String) -> String = { value, neutral, positive -> "⚠️ Cojín financiero (Reserva: $value meses): Muy insuficiente (menos de $neutral meses). Riesgo de caer en espirales de deuda. Prioridad: crear un colchón de ${positive} meses con urgencia." }

    override val auditDebtRatioTitle: String = "Ratio de endeudamiento"
    override val auditDebtRatioZero: String = "✅ Nivel de deuda (Debt Ratio: 0.00): No hay deudas ni préstamos."
    override val auditDebtRatioConservative: String = "✅ Nivel de deuda (Debt Ratio: %1${'$'}s, deuda del %2${'$'}s de los activos): Las deudas son bajas en relación con el total de activos."
    override val auditDebtRatioModerate: String = "ℹ️ Nivel de deuda (Debt Ratio: %1${'$'}s, deuda del %2${'$'}s de los activos): Nivel de deuda moderado. La deuda está bajo control pero exige disciplina ante gastos relevantes."
    override val auditDebtRatioHigh: String = "⚠️ Advertencia: Endeudamiento elevado (Debt Ratio: %1${'$'}s, deuda del %2${'$'}s de los activos)! Fuerte dependencia de acreedores. Se recomienda reestructurar y amortizar."
    override val auditDebtRatioCritical: String = "🚨 RIESGO CRÍTICO: Déficit patrimonial (Debt Ratio: %1${'$'}s, deudas que superan los activos en un %2${'$'}s)! Las obligaciones superan el valor del patrimonio. Reestructuración urgente necesaria."

    override val auditNetWorthTitle: String = "Patrimonio neto"
    override val auditNetWorthStrong: String = "✅ Patrimonio neto (Fondos propios: %1${'$'}s): Saldo fuertemente positivo. El conjunto de activos supera con holgura el pasivo, ofreciendo bases muy sólidas."
    override val auditNetWorthBalanced: String = "ℹ️ Patrimonio neto (Fondos propios: %1${'$'}s): El patrimonio neto no es negativo, pero las deudas superan el %2${'$'}s %% del total de activos."
    override val auditNetWorthNoAssets: String = "ℹ️ Patrimonio neto (%1${'$'}s): No constan activos ni pasivos."
    override val auditNetWorthNegative: String = "🚨 Patrimonio neto (Saldo negativo: %1${'$'}s): Patrimonio neto negativo (insolvencia técnica). Las obligaciones totales superan el conjunto de bienes poseídos."

    override val auditFidelityTitle: String = "Referencia Fidelity"
    override val auditFidelityPositive: String = "✅ Hito patrimonial por edad (Fidelity: %1${'$'}s del objetivo): Tu capital alcanza la referencia para tu edad %2${'$'}s. Trayectoria excelente a largo plazo."
    override val auditFidelityNeutral: String = "ℹ️ Hito patrimonial por edad (Fidelity: %1${'$'}s del objetivo): El capital se alinea con la pauta de ahorro para tu edad %2${'$'}s."
    override val auditFidelityNegativeInsolvent: String = "🚨 Hito patrimonial por edad (Fidelity): El capital líquido y financiero tras deudas es negativo (%1${'$'}s). El pasivo impide alcanzar la referencia %2${'$'}s."
    override val auditFidelityNegativeLagging: String = "⚠️ Hito patrimonial por edad (Fidelity: %1${'$'}s del objetivo): Por debajo del objetivo de referencia para tu edad %2${'$'}s. Se aconseja acelerar el ritmo de ahorro."

    override val auditCfsTitle: String = "Tasa de libertad financiera"
    override val auditCfsIndependence: (String, String) -> String = { cfs, independence -> "🎉 Libertad financiera (CFS: $cfs): El patrimonio neto incluidos inmuebles supera $independence años de gastos." }
    override val auditCfsStability: (String, String, String) -> String = { cfs, stability, independence -> "✅ Libertad financiera (CFS: $cfs): El patrimonio neto supera $stability años de gastos; el siguiente tramo conduce a la barrera de los $independence años." }
    override val auditCfsGrowth: (String, String) -> String = { cfs, stability -> "✅ Libertad financiera (CFS: $cfs): El patrimonio neto cubre varios años de gastos. Próxima meta: CFS > $stability." }
    override val auditCfsInitial: String = "ℹ️ Libertad financiera (CFS: %1${'$'}s): Fase inicial de creación de capital (%2${'$'}s). Enfoque principal en la constancia del ahorro."
    override val auditCfsNegative: String = "🚨 Libertad financiera (CFS: %1${'$'}s): Ratio negativo (%2${'$'}s). Las deudas superan todos los activos, incluidos los inmuebles."
    override val auditCfsBuffer: (String, String) -> String = { cfs, buffer -> "📈 Libertad financiera (CFS: $cfs): El patrimonio neto cubre como máximo $buffer años de gastos." }
    override val auditCfsPathToIndependence: String = "Vas camino de la independencia, pero aún queda recorrido hasta la meta."
    override val auditCfsCloseToIndependence: (percent: Int) -> String = { percent -> "El patrimonio neto alcanza aproximadamente el $percent % del objetivo del CFS. El patrimonio neto incluye los inmuebles; la pestaña FIRE evalúa si puedes vivir de los ingresos del capital." }
    override val auditCfsFinanciallyIndependent: (threshold: String) -> String = { threshold -> "Se ha alcanzado el umbral de CFS de $threshold. El patrimonio neto incluye los inmuebles. La pestaña FIRE evalúa si puedes vivir de los ingresos del capital." }

    override val auditRealReturnTitle: String = "Rentabilidad real del capital"
    override val auditRealReturnPositive: String = "✅ Rentabilidad real (+%1${'$'}s): Con los supuestos introducidos, la rentabilidad supera la inflación (%2${'$'}s frente al %3${'$'}s). El poder adquisitivo aumenta en la proyección."
    override val auditRealReturnNeutral: String = "ℹ️ Rentabilidad real (%1${'$'}s): Con los supuestos introducidos, la rentabilidad compensa la inflación. El poder adquisitivo se mantiene en la proyección."
    override val auditRealReturnNegative: String = "⚠️ Rentabilidad real (%1${'$'}s): Con los supuestos introducidos, la inflación (%2${'$'}s) supera la rentabilidad (%3${'$'}s). El poder adquisitivo disminuye en la proyección."

    // Export Summary
    override val exportHeaderTitle: String = "📊 INFORME FINANCIERO — FINANZAS Y FIRE"
    override val exportSection1Title: String = "1. Datos introducidos:"
    override val exportIncomeLine: String = "• Ingresos: %1${'$'}s/mes"
    override val exportExpensesLine: String = "• Gastos: %1${'$'}s/mes"
    override val exportLiquidAssetsLine: String = "• Activos líquidos: %1${'$'}s"
    override val exportFinancialAssetsLine: String = "• Activos financieros: %1${'$'}s"
    override val exportPropertyAssetsLine: String = "• Bienes físicos / Inmuebles: %1${'$'}s"
    override val exportLiabilitiesLine: String = "• Pasivo (deudas): %1${'$'}s"
    override val exportAgeHorizonLine: (age: Int, lifeExpectancy: Int, horizon: Int) -> String = { age, lifeExpectancy, horizon -> "• Edad: $age años (esperanza: $lifeExpectancy años, horizonte: $horizon años)" }
    override val exportAgeHorizonUnavailableLine: (Int) -> String = { lifeExpectancy ->
        "• Edad: $metricUnavailableValue (esperanza: $lifeExpectancy años, horizonte: $metricUnavailableValue)"
    }
    override val exportReturnsInflationLine: String = "• Rentabilidad nominal: %1${'$'}s | Inflación: %2${'$'}s"
    override val exportTaxLine: String = "• Tipo sobre plusvalías introducido: %1${'$'}s"

    override val exportSection2Title: String = "2. Métricas calculadas:"
    override val exportCashFlowLine: String = "• Cash Flow: %1${'$'}s/mes"
    override val exportSavingsRateLine: String = "• Tasa de ahorro: %1${'$'}s"
    override val exportEmergencyFundLine: String = "• Fondo de emergencia: %1${'$'}s (%2${'$'}s)"
    override val exportDebtRatioLine: String = "• Ratio de endeudamiento: %1${'$'}s"
    override val exportDebtWithoutAssets: String = "Deudas sin activos"
    override val exportNetWorthLine: String = "• Patrimonio neto: %1${'$'}s"
    override val exportRealReturnLine: String = "• Rentabilidad real: %1${'$'}s"
    override val exportEffectiveTaxLine: String = "• Tipo efectivo estimado sobre las retiradas en FIRE: %1${'$'}s"

    override val exportSection3Title: String = "3. Resumen de puntuación:"
    override val exportScoreTotalLine: String = "• Puntuación global: %1${'$'}s"

    override val exportSection4Title: String = "4. Independencia Financiera, FIRE:"
    override val exportCfsLine: String = "• CFS: %1${'$'}s (%2${'$'}s)"
    override val exportFireTargetCapitalLine: String = "• Capital objetivo FIRE: %1${'$'}s"
    override val exportFireTimeToRetirementLine: String = "• Plazo hasta la jubilación: %1${'$'}s"
    override val exportFidelityLine: String = "• Referencia Fidelity: %1${'$'}s (%2${'$'}sx ingresos anuales) — %3${'$'}s del objetivo"

    // Financial Assessment Summary (FA-05)
    override val assessmentSummaryStatusAttention: String = "La situación financiera requiere atención."
    override val assessmentSummaryStatusModerate: String = "Estabilidad financiera moderada."
    override val assessmentSummaryStatusGood: String = "Buena situación financiera."
    override val assessmentSummaryStatusExcellent: String = "Excelente estabilidad financiera según los indicadores evaluados."
    override val assessmentSummaryStatusUnavailable: String = "Datos insuficientes para una evaluación integral."
    override val assessmentSummaryStrengthsOne: (String) -> String = { first -> "Fortaleza: $first." }
    override val assessmentSummaryStrengthsTwo: (String, String) -> String = { first, second -> "Fortalezas: $first; $second." }
    override val assessmentSummaryRisksOne: (String) -> String = { first -> "Riesgo: $first." }
    override val assessmentSummaryRisksTwo: (String, String) -> String = { first, second -> "Riesgos: $first; $second." }
    override val assessmentSummaryNoCriticalDeviations: String = "No se detectaron desviaciones críticas entre los indicadores evaluados."
    override val assessmentSummaryNoteIncomplete: String = "La evaluación está incompleta: algunos indicadores no están disponibles."
    override val assessmentSummaryNotePlannedDrawdown: String = "Si los ahorros se utilizan de forma planificada, un déficit no es necesariamente un problema."

    override val assessmentSummaryStrengthCashFlow: String = "el presupuesto actual genera un flujo de caja positivo"
    override val assessmentSummaryStrengthSavingsRate: String = "la tasa de ahorro es elevada"
    override val assessmentSummaryStrengthEmergencyFund: String = "el fondo de emergencia cubre los gastos imprevistos"
    override val assessmentSummaryStrengthSafetyMonths: String = "la reserva cubre los gastos de forma suficiente"
    override val assessmentSummaryStrengthDebtRatioNoDebt: String = "no existe deuda"
    override val assessmentSummaryStrengthDebtRatioLow: String = "la carga de la deuda es baja respecto al patrimonio"
    override val assessmentSummaryStrengthNetWorth: (String) -> String = { share -> "el patrimonio neto representa al menos el ${share} % de los activos totales" }
    override val assessmentSummaryStrengthFidelity: String = "el capital líquido y financiero alcanza la referencia por edad"
    override val assessmentSummaryStrengthCfs: String = "el patrimonio neto, incluida la vivienda, cubre varios años de gastos"

    override val assessmentSummaryRiskNegativeNetWorth: String = "los pasivos superan los activos y el patrimonio neto es negativo"
    override val assessmentSummaryRiskBudgetDeficit: String = "los gastos superan los ingresos indicados"
    override val assessmentSummaryRiskBudgetNoSurplus: String = "el presupuesto actual no genera excedente"
    override val assessmentSummaryRiskEmergencyFund: String = "el fondo de emergencia es insuficiente para cubrir los gastos"
    override val assessmentSummaryRiskSafetyMonths: String = "la reserva en meses de gastos es insuficiente"
    override val assessmentSummaryRiskDebtRatio: String = "la carga de la deuda es alta respecto al patrimonio"
    override val assessmentSummaryRiskFidelity: String = "el capital líquido y financiero está por debajo de la referencia por edad"
    override val assessmentSummaryRiskCfs: String = "el capital acumulado es insuficiente respecto a los gastos"
}
