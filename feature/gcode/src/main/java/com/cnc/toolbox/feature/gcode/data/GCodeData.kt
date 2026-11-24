package com.cnc.toolbox.feature.gcode.data

data class GCodeEntry(
    val code: String,
    val title: String,
    val description: String,
    val syntax: String? = null,
    val category: String, // "Движение", "Компенсация", "Токарные циклы", "Фрезерные циклы", "Координаты", "Скорость и подача", "M-коды", "Специальные"
    val systems: List<String>, // "ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain"
    val equivalentNotes: String? = null
)

object GCodeDatabase {
    val CODES = listOf(
        // ==========================================
        // 1. УНИВЕРСАЛЬНЫЕ ISO / DIN (ОБЩИЕ ДЛЯ ВСЕХ)
        // ==========================================
        GCodeEntry(
            code = "G00",
            title = "Ускоренное перемещение",
            description = "Быстрое позиционирование осей на максимальной скорости холостого хода без резания заготовки.",
            syntax = "G00 X.. Y.. Z..",
            category = "Движение",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain аналог: L X.. Y.. Z.. FMAX"
        ),
        GCodeEntry(
            code = "G01",
            title = "Линейная интерполяция",
            description = "Прямолинейное рабочее перемещение с заданной скоростью подачи F.",
            syntax = "G01 X.. Y.. Z.. F..",
            category = "Движение",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain аналог: L X.. Y.. Z.. F..."
        ),
        GCodeEntry(
            code = "G02",
            title = "Круговая интерполяция по часовой (CW)",
            description = "Движение по дуге окружности по часовой стрелке с радиусом R или векторами центра I, J, K.",
            syntax = "G02 X.. Y.. R.. F..\nили G02 X.. Y.. I.. J.. F..",
            category = "Движение",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain аналог: CC (центр) + C X.. Y.. DR- F..."
        ),
        GCodeEntry(
            code = "G03",
            title = "Круговая интерполяция против часовой (CCW)",
            description = "Движение по дуге окружности против часовой стрелки.",
            syntax = "G03 X.. Y.. R.. F..\nили G03 X.. Y.. I.. J.. F..",
            category = "Движение",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain аналог: CC (центр) + C X.. Y.. DR+ F..."
        ),
        GCodeEntry(
            code = "G04",
            title = "Выдержка времени (пауза)",
            description = "Приостановка подачи на дне отверстия или канавки на время X (сек) или P (миллисекунды).",
            syntax = "G04 P1000 (пауза 1 секунда)",
            category = "Движение",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain: CYCL DEF 9.0 DWELL TIME или FUNCTION DWELL"
        ),
        GCodeEntry(
            code = "G17",
            title = "Выбор плоскости XY",
            description = "Основная рабочая плоскость для фрезерной обработки и круговой интерполяции дуг G02/G03.",
            syntax = "G17",
            category = "Координаты",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "G18",
            title = "Выбор плоскости ZX",
            description = "Основная рабочая плоскость для токарной обработки наружного и внутреннего контура.",
            syntax = "G18",
            category = "Координаты",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "G19",
            title = "Выбор плоскости YZ",
            description = "Боковая плоскость фрезерования при обработке на 4/5 осях.",
            syntax = "G19",
            category = "Координаты",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "G20",
            title = "Дюймовая система (Inches)",
            description = "Все линейные координаты, размеры и подачи интерпретируются в дюймах.",
            syntax = "G20",
            category = "Координаты",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "G21",
            title = "Метрическая система (Миллиметры)",
            description = "Все размеры, координаты и подачи интерпретируются в миллиметрах.",
            syntax = "G21",
            category = "Координаты",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "G40",
            title = "Отмена коррекции на радиус инструмента",
            description = "Выключение автоматической компенсации радиуса пластины (точение) или радиуса фрезы.",
            syntax = "G40 G01 X.. Y..",
            category = "Компенсация",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain: R0"
        ),
        GCodeEntry(
            code = "G41",
            title = "Коррекция на радиус слева от контура",
            description = "Инструмент смещен влево по направлению движения (попутное фрезерование / прямое точение).",
            syntax = "G01 G41 X.. Y.. D01 F..",
            category = "Компенсация",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain: RL"
        ),
        GCodeEntry(
            code = "G42",
            title = "Коррекция на радиус справа от контура",
            description = "Инструмент смещен вправо от контура детали (встречное фрезерование).",
            syntax = "G01 G42 X.. Y.. D01 F..",
            category = "Компенсация",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain: RR"
        ),
        GCodeEntry(
            code = "G90",
            title = "Абсолютная система координат",
            description = "Все координаты отсчитываются от абсолютного нуля текущей системы координат детали.",
            syntax = "G90 G01 X50.0 Y20.0",
            category = "Координаты",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "G91",
            title = "Относительная система (приращения)",
            description = "Координаты отсчитываются от текущей точки нахождения инструмента.",
            syntax = "G91 G01 Z-5.0",
            category = "Координаты",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain: модификатор IX / IY / IZ (Incremental)"
        ),
        GCodeEntry(
            code = "G94",
            title = "Минутная подача (мм/мин)",
            description = "Подача F задается в миллиметрах в минуту. Стандарт для фрезерной обработки.",
            syntax = "G94 F500",
            category = "Скорость и подача",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "G95",
            title = "Подача на оборот (мм/об)",
            description = "Подача F синхронизирована с оборотами шпинделя (мм на 1 оборот). Стандарт для точения и нарезания резьбы.",
            syntax = "G95 F0.2",
            category = "Скорость и подача",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "G96",
            title = "Постоянная скорость резания (CSS, Vc)",
            description = "ЧПУ автоматически меняет обороты шпинделя при перемещении резца по оси X, поддерживая постоянную скорость Vc (м/мин).",
            syntax = "G96 S180 M03",
            category = "Скорость и подача",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "G97",
            title = "Постоянные обороты шпинделя (RPM)",
            description = "Фиксированная частота вращения шпинделя в об/мин (отмена режима постоянной скорости резания G96).",
            syntax = "G97 S1200 M03",
            category = "Скорость и подача",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik")
        ),

        // ==========================================
        // 2. СИСТЕМА FANUC / HAAS
        // ==========================================
        GCodeEntry(
            code = "G28",
            title = "Возврат в нулевую точку станка",
            description = "Автоматический безопасный отвод инструмента в референтный ноль станка через промежуточную точку.",
            syntax = "G91 G28 Z0. (безопасный подъем Z)\nG28 X0. Y0.",
            category = "Движение",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: G74 X.. Y.. Z.. или SUPA G00 Z0\nВ Heidenhain: L Z+0 FMAX M91"
        ),
        GCodeEntry(
            code = "G43",
            title = "Компенсация длины инструмента (+)",
            description = "Считывание фактического вылета инструмента из таблицы корректоров (H-номер).",
            syntax = "G43 H01 Z50.",
            category = "Компенсация",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik и Heidenhain вылет учитывается автоматически при вызове T... D... / TOOL CALL"
        ),
        GCodeEntry(
            code = "G50 / G92",
            title = "Ограничение макс. оборотов шпинделя",
            description = "Защита патрона от центробежного раскрытия кулачков в режиме постоянной скорости G96.",
            syntax = "G50 S2500 (максимум 2500 об/мин)",
            category = "Скорость и подача",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: LIMS = 2500"
        ),
        GCodeEntry(
            code = "G53",
            title = "Машинная система координат",
            description = "Перемещение без учета рабочих смещений детали G54 (в чистых машинных нулях).",
            syntax = "G53 G00 Z0. (безопасная высота станка)",
            category = "Координаты",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: SUPA G00 Z0\nВ Heidenhain: L Z+0 FMAX M91"
        ),
        GCodeEntry(
            code = "G54-G59",
            title = "Рабочие системы координат (WCS)",
            description = "Базовые 6 смещений нуля заготовки в памяти стойки.",
            syntax = "G54 (вызов привязки детали №1)",
            category = "Координаты",
            systems = listOf("Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain: PRESET / DATUM TABLE (CYCL DEF 247)"
        ),
        GCodeEntry(
            code = "G70",
            title = "Чистовой токарный цикл",
            description = "Чистовой проход контура детали, заданного блоками P и Q. Снимает припуски циклов G71/G72/G73.",
            syntax = "G70 P100 Q200 F0.12",
            category = "Токарные циклы",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik чистовая обработка задается параметром VARI в CYCLE95"
        ),
        GCodeEntry(
            code = "G71",
            title = "Черновой продольный цикл (Type I/II)",
            description = "Послойная черновая продольная обработка контура.\nСтрока 1: U - глубина съема на сторону, R - отскок резца.\nСтрока 2: P/Q - номера начала/конца контура, U - припуск на чистовую по X (на диаметр), W - припуск по Z, F - подача.",
            syntax = "G71 U2.0 R0.5\nG71 P100 Q200 U0.4 W0.1 F0.25\nN100 G00 X20.0 (вход по X)\n...\nN200 G01 X60.0 Z-40.0",
            category = "Токарные циклы",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: CYCLE95 (контурный токарный цикл)\nВ Heidenhain: TurnPlus / контурные циклы"
        ),
        GCodeEntry(
            code = "G72",
            title = "Черновой торцевой цикл",
            description = "Послойное снятие припуска вдоль оси X на торце детали. В кадре контура P движение строго по оси Z.",
            syntax = "G72 W2.0 R0.5\nG72 P100 Q200 U0.4 W0.1 F0.25",
            category = "Токарные циклы",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: CYCLE95 с обработкой торца"
        ),
        GCodeEntry(
            code = "G76",
            title = "Многопроходный резьбонарезной цикл",
            description = "Нарезание резьбы с постоянным объемом стружки за проход.\nСтрока 1: P(число чистовых проходов, сбег, угол профиля 60°/55°), Q(мин. глубина съема мкм), R(чистовой припуск мм).\nСтрока 2: X(внутр. диаметр), Z(длина), P(высота профиля мкм), Q(1-й съем мкм), F(шаг).",
            syntax = "G76 P020060 Q50 R0.05\nG76 X27.546 Z-25.0 P1226 Q250 F2.0",
            category = "Токарные циклы",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: CYCLE97 (резьбовой цикл)\nВ Heidenhain: CYCL DEF 206 / CYCL DEF 209"
        ),
        GCodeEntry(
            code = "G80",
            title = "Отмена постоянного цикла",
            description = "Обязательное завершение модального сверлильного или резьбового цикла G81-G89.",
            syntax = "G80",
            category = "Фрезерные циклы",
            systems = listOf("Fanuc / Haas", "Sinumerik"),
            equivalentNotes = "В Heidenhain циклы вызываются точечно через CYCL CALL"
        ),
        GCodeEntry(
            code = "G81",
            title = "Цикл центрования / простого сверления",
            description = "Врезание на рабочей подаче F до Z, быстрый возврат G00 в плоскость R.",
            syntax = "G81 X0. Y0. Z-10.0 R2.0 F120.",
            category = "Фрезерные циклы",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: CYCLE81 (сверление/центрирование)\nВ Heidenhain: CYCL DEF 200 DRILLING"
        ),
        GCodeEntry(
            code = "G83",
            title = "Глубокое сверление с полным выводом (Peck)",
            description = "Сверление с шагом Q (мм) и полным возвратом в плоскость R для выброса стружки и доступа СОЖ.",
            syntax = "G83 X0. Y0. Z-45.0 R2.0 Q4.0 F100.",
            category = "Фрезерные циклы",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: CYCLE83 (глубокое сверление)\nВ Heidenhain: CYCL DEF 205 UNIVERSAL PECKING"
        ),
        GCodeEntry(
            code = "G84",
            title = "Жесткое нарезание резьбы метчиком (Rigid Tap)",
            description = "Синхронизированное нарезание резьбы. На Fanuc перед вызовом требуется синхронизация M29 S... Подача F = Обороты * Шаг (в G94).",
            syntax = "M29 S500 (Rigid mode)\nG84 X0. Y0. Z-18.0 R3.0 F750.\nG80",
            category = "Фрезерные циклы",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: CYCLE84 / CYCLE840\nВ Heidenhain: CYCL DEF 209 RIGID TAPPING"
        ),
        GCodeEntry(
            code = "G65",
            title = "Вызов макропрограммы (Fanuc Macro B)",
            description = "Вызов параметрической программы с передачей переменных аргументов (A..Z).",
            syntax = "G65 P9010 A50.0 B2.0 R10.",
            category = "Специальные",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik используются подпрограммы SPF с параметрами CALL / MCALL\nВ Heidenhain: Q-параметры (Q1..Q100) и вызов FN-функций"
        ),

        // ==========================================
        // 3. СИСТЕМА SIEMENS SINUMERIK
        // ==========================================
        GCodeEntry(
            code = "CYCLE95",
            title = "Контурный токарный цикл (Sinumerik)",
            description = "Снятие припуска по произвольному контуру заготовки. Задает черновую обработку, чистовой проход, внутреннее или наружное точение через параметр VARI.",
            syntax = "CYCLE95(\"CONTOUR\", 2.0, 0.4, 0.1, 0.2, 0.12, 0, 9, 1, 0.2, 0.1, 0.05)",
            category = "Токарные циклы",
            systems = listOf("Sinumerik"),
            equivalentNotes = "Аналог в Fanuc/Haas: циклы G71, G72, G73 и G70"
        ),
        GCodeEntry(
            code = "CYCLE97",
            title = "Резьбонарезной цикл (Sinumerik)",
            description = "Нарезание наружной и внутренней цилиндрической или конической резьбы с постоянным или прогрессивным шагом врезания.",
            syntax = "CYCLE97(2.0, 0.0, -25.0, -25.0, 30.0, 30.0, 5, 2, 1.227, 0.25, 0, 0, 3, 1, 1, 1)",
            category = "Токарные циклы",
            systems = listOf("Sinumerik"),
            equivalentNotes = "Аналог в Fanuc/Haas: G76"
        ),
        GCodeEntry(
            code = "CYCLE83",
            title = "Глубокое сверление (Sinumerik)",
            description = "Сверление глубоких отверстий с возможностью выбора: ломка стружки без вывода инструмента или полный вывод сверла для очистки.",
            syntax = "CYCLE83(3.0, 0.0, 2.0, -45.0, , 5.0, 0.8, 0, 0, 0, 1, 1)",
            category = "Фрезерные циклы",
            systems = listOf("Sinumerik"),
            equivalentNotes = "Аналог в Fanuc/Haas: G83 (полный вывод) и G73 (ломка стружки)\nАналог в Heidenhain: CYCL DEF 205"
        ),
        GCodeEntry(
            code = "CYCLE84 / 840",
            title = "Резьбонарезание метчиком (Sinumerik)",
            description = "CYCLE84: жесткое нарезание резьбы без компенсационного патрона. CYCLE840: нарезание с компенсатором длины.",
            syntax = "CYCLE84(3.0, 0.0, 2.0, -20.0, 0.0, , 3, 2.0, 0, 0, 500, 500)",
            category = "Фрезерные циклы",
            systems = listOf("Sinumerik"),
            equivalentNotes = "Аналог в Fanuc: G84 (M29 Rigid Mode)"
        ),
        GCodeEntry(
            code = "TRANS / ATRANS",
            title = "Смещение нулевой точки (Sinumerik)",
            description = "TRANS — абсолютное смещение начала координат детали. ATRANS (Additive) — аддитивное (дополнительное) смещение нуля.",
            syntax = "TRANS X50.0 Y100.0 Z10.0\nATRANS Z-5.0 (сдвиг Z еще на 5 мм)",
            category = "Координаты",
            systems = listOf("Sinumerik"),
            equivalentNotes = "Аналог в Fanuc: G52 (локальная СК) или макрос G10"
        ),
        GCodeEntry(
            code = "ROT / AROT",
            title = "Поворот системы координат (Sinumerik)",
            description = "ROT — абсолютный поворот плоскости обработки на угол вокруг оси Z (или RPL=...). AROT — приращение угла поворота.",
            syntax = "ROT RPL=45.0 (поворот на 45 градусов)",
            category = "Координаты",
            systems = listOf("Sinumerik"),
            equivalentNotes = "Аналог в Fanuc: G68 X.. Y.. R.."
        ),
        GCodeEntry(
            code = "SUPA",
            title = "Подавление всех смещений (Sinumerik)",
            description = "Кадровое подавление всех привязок детали (G54-G599) и корректоров инструмента. Выполняется строго в машинном нуле.",
            syntax = "SUPA G00 Z0. D0",
            category = "Координаты",
            systems = listOf("Sinumerik"),
            equivalentNotes = "Аналог в Fanuc: G53 G00 Z0\nАналог в Heidenhain: L Z+0 FMAX M91"
        ),
        GCodeEntry(
            code = "SPOS",
            title = "Позиционирование шпинделя (Sinumerik)",
            description = "Ориентация шпинделя на заданный угол с переходом в режим управления по замкнутому контуру осей.",
            syntax = "SPOS=0 (или SPOS=180.0)",
            category = "Движение",
            systems = listOf("Sinumerik"),
            equivalentNotes = "Аналог в Fanuc: M19 (или M19 S..)"
        ),
        GCodeEntry(
            code = "CIP",
            title = "Круговая интерполяция по 3 точкам (Sinumerik)",
            description = "Движение по дуге окружности через заданную промежуточную точку (I1, J1, K1) до конечной точки.",
            syntax = "CIP X50.0 Y30.0 I1=25.0 J1=40.0 F300",
            category = "Движение",
            systems = listOf("Sinumerik"),
            equivalentNotes = "В Heidenhain: CR (радиус) или CT (касательная дуга)"
        ),
        GCodeEntry(
            code = "M17",
            title = "Конец подпрограммы (Sinumerik)",
            description = "Завершение выполнения подпрограммы (SPF) и автоматический возврат в главную программу (MPF).",
            syntax = "M17",
            category = "M-коды",
            systems = listOf("Sinumerik"),
            equivalentNotes = "Аналог в Fanuc: M99"
        ),

        // ==========================================
        // 4. СИСТЕМА HEIDENHAIN (KLARTEXT)
        // ==========================================
        GCodeEntry(
            code = "L FMAX / L",
            title = "Линейный кадр перемещения (Heidenhain)",
            description = "Базовый кадр прямолинейного перемещения: с подачей FMAX (холостой ход, аналог G00) или рабочей подачей F (аналог G01).",
            syntax = "L X+50.0 Y+20.0 Z+10.0 FMAX\nL Z-5.0 F150 M3",
            category = "Движение",
            systems = listOf("Heidenhain"),
            equivalentNotes = "Аналог в ISO: G00 и G01"
        ),
        GCodeEntry(
            code = "CC / C",
            title = "Круговая траектория (Heidenhain)",
            description = "CC задает координаты полюса/центра круга. Кадр C выполняет перемещение к конечной точке с направлением вращения DR+ (против часовой) или DR- (по часовой).",
            syntax = "CC X+30.0 Y+30.0\nC X+50.0 Y+30.0 DR+ F250",
            category = "Движение",
            systems = listOf("Heidenhain"),
            equivalentNotes = "Аналог в ISO: G02 / G03 с векторами I, J"
        ),
        GCodeEntry(
            code = "CYCL DEF 200",
            title = "Сверление (Heidenhain DRILLING)",
            description = "Базовый диалоговый цикл центрования и простого сверления без ломки стружки.",
            syntax = "CYCL DEF 200 DRILLING ~\n  Q200=2 ;BEZOPASNOE RASSTOYANIE ~\n  Q201=-15 ;GLUBINA ~\n  Q206=120 ;PODACHA VREZANIYA ~\n  Q202=15 ;GLUBINA VREZANIYA ~\n  Q210=0 ;VREMYA OZHIDANIYA VVERHU ~\n  Q203=+0 ;KOORD. POVERHNOSTI ~\n  Q204=50 ;2-E BEZOP. RASSTOYANIE\nCYCL CALL POS",
            category = "Фрезерные циклы",
            systems = listOf("Heidenhain"),
            equivalentNotes = "Аналог в Fanuc: G81 / G82"
        ),
        GCodeEntry(
            code = "CYCL DEF 205",
            title = "Универсальное глубокое сверление (Heidenhain)",
            description = "Сверление глубоких отверстий с уменьшением глубины каждого шага врезания (дегрессия), ломкой стружки и выводом инструмента.",
            syntax = "CYCL DEF 205 UNIVERSAL PECKING ~\n  Q200=2 ;BEZOPASN. RASSTOYANIE ~\n  Q201=-50 ;GLUBINA ~\n  Q206=100 ;PODACHA VREZANIYA ~\n  Q202=8 ;1-YA GLUBINA VREZANIYA ~\n  Q212=1 ;ZNACENIE SGONA ~\n  Q205=2 ;MIN. GLUBINA VREZANIYA\nCYCL CALL",
            category = "Фрезерные циклы",
            systems = listOf("Heidenhain"),
            equivalentNotes = "Аналог в Fanuc: G83\nАналог в Sinumerik: CYCLE83"
        ),
        GCodeEntry(
            code = "CYCL DEF 209",
            title = "Нарезание резьбы с ломкой стружки (Heidenhain)",
            description = "Синхронизированное жесткое нарезание резьбы метчиком с автоматическим выкручиванием и ломкой стружки на глубине.",
            syntax = "CYCL DEF 209 TAPPING W/ CHIP BRKG ~\n  Q200=2 ;BEZOPASNOST ~\n  Q201=-22 ;GLUBINA ~\n  Q239=+1.5 ;SHAG REZBY ~\n  Q203=+0 ;POVERHNOST ~\n  Q204=50 ;2-YA BEZOPASNOST ~\n  Q257=5 ;GLUBINA DO LOMKI\nCYCL CALL",
            category = "Фрезерные циклы",
            systems = listOf("Heidenhain"),
            equivalentNotes = "Аналог в Fanuc: G84 (M29)"
        ),
        GCodeEntry(
            code = "M91",
            title = "Позиционирование в нуле станка (Heidenhain)",
            description = "Модификатор кадра перемещения: координаты в кадре отсчитываются от абсолютного машинного нуля станка M.",
            syntax = "L Z+0 R0 FMAX M91",
            category = "Координаты",
            systems = listOf("Heidenhain"),
            equivalentNotes = "Аналог в Fanuc: G53 G00 Z0\nАналог в Sinumerik: SUPA"
        ),
        GCodeEntry(
            code = "M128 / TCPM",
            title = "Управление центром инструмента в 5 осях (Heidenhain)",
            description = "Tool Center Point Management (TCPM): ЧПУ непрерывно компенсирует положение вершины фрезы при повороте наклонно-поворотных столов или головки.",
            syntax = "FUNCTION TCPM F CONT AXIS POS PATHCTRL AXIS (или M128)",
            category = "Специальные",
            systems = listOf("Heidenhain"),
            equivalentNotes = "Аналог в Fanuc: G43.4 (5-Axis RTCP)\nАналог в Sinumerik: TRAORI"
        ),

        // ==========================================
        // 5. ОБЩИЕ M-КОДЫ (СТАНДАРТНЫЕ ДЛЯ БОЛЬШИНСТВА)
        // ==========================================
        GCodeEntry(
            code = "M00",
            title = "Обязательный технологический останов",
            description = "Полный останов выполнения программы, шпинделя и подачи СОЖ. Для продолжения нажать кнопку Cycle Start.",
            syntax = "M00 (очистка стружки / замер детали)",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain")
        ),
        GCodeEntry(
            code = "M01",
            title = "Опциональный (условный) останов",
            description = "Остановка программы только если на физической панели оператора включена кнопка Optional Stop.",
            syntax = "M01",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain")
        ),
        GCodeEntry(
            code = "M02",
            title = "Конец программы",
            description = "Завершение программы детали без автоматического сброса курсора на первый кадр.",
            syntax = "M02",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain")
        ),
        GCodeEntry(
            code = "M03",
            title = "Вращение шпинделя по часовой стрелке (CW)",
            description = "Прямое (правое) вращение шпинделя со скоростью S.",
            syntax = "S1500 M03",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain")
        ),
        GCodeEntry(
            code = "M04",
            title = "Вращение шпинделя против часовой (CCW)",
            description = "Обратное (левое) вращение шпинделя (для левых метчиков, обратных резцов).",
            syntax = "S1000 M04",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain")
        ),
        GCodeEntry(
            code = "M05",
            title = "Останов шпинделя",
            description = "Торможение и полная остановка вращения инструмента/заготовки.",
            syntax = "M05",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain")
        ),
        GCodeEntry(
            code = "M06",
            title = "Автоматическая смена инструмента",
            description = "Физическая смена инструмента в шпинделе или поворот револьверной головки на позицию T.",
            syntax = "T05 M06",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain"),
            equivalentNotes = "В Heidenhain смена выполняется вызовом TOOL CALL ... Z S..."
        ),
        GCodeEntry(
            code = "M08",
            title = "Включение СОЖ (подача эмульсии)",
            description = "Включение основного насоса подачи охлаждающей жидкости (эмульсии) в зону резания.",
            syntax = "M08",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain")
        ),
        GCodeEntry(
            code = "M09",
            title = "Выключение всех видов СОЖ и обдува",
            description = "Полное отключение охлаждения, масляного тумана и продувки воздухом.",
            syntax = "M09",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain")
        ),
        GCodeEntry(
            code = "M19",
            title = "Ориентация шпинделя",
            description = "Точная угловая фиксация шпинделя в заданном положении (для расточных резцов или смены инструмента).",
            syntax = "M19 (или M19 S180.0)",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain"),
            equivalentNotes = "В Sinumerik аналог: SPOS=..."
        ),
        GCodeEntry(
            code = "M29",
            title = "Жесткая синхронизация шпинделя (Fanuc)",
            description = "Перевод шпинделя и оси подачи в жесткую электронную синхронизацию перед вызовом G84.",
            syntax = "M29 S400\nG84 Z-20.0 R2.0 F600.",
            category = "M-коды",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik синхронизация выполняется автоматически циклом CYCLE84"
        ),
        GCodeEntry(
            code = "M30",
            title = "Конец программы и возврат на начало",
            description = "Останов шпинделя, выключение СОЖ, завершение детали и перемотка курсора на первый кадр программы.",
            syntax = "M30",
            category = "M-коды",
            systems = listOf("ISO", "Fanuc / Haas", "Sinumerik", "Heidenhain")
        ),
        GCodeEntry(
            code = "M88 / M89",
            title = "СОЖ высокого давления сквозь инструмент (TSC)",
            description = "Подача охлаждающей жидкости под давлением (20-70 бар) непосредственно через каналы сверла или фрезы.",
            syntax = "M88 (вкл)\n...\nM89 (выкл)",
            category = "M-коды",
            systems = listOf("Fanuc / Haas", "Sinumerik")
        ),
        GCodeEntry(
            code = "M98 / M99",
            title = "Вызов и возврат из подпрограммы",
            description = "M98 P... L... — переход к выполнению подпрограммы P с количеством циклов L. M99 — возврат в главную программу.",
            syntax = "M98 P2001 L4 (вызов 4 раза)\n...\n(В конце подпрограммы:)\nM99",
            category = "M-коды",
            systems = listOf("Fanuc / Haas"),
            equivalentNotes = "В Sinumerik: вызов по имени SUB_NAME() и окончание M17\nВ Heidenhain: CALL LBL ... и LBL 0"
        )
    )
}
