# Galaxy on Fire 2 Java ME 1.0.4 Enhanced Extended

**Языки** · [English](README.md) · Русский · [Как продолжить разработку](AGENTS.md#start-without-chat-history) · [Открытые запросы на слияние](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pulls)

Целевая среда — **KEmulator на современном ПК**. Поддержку старых телефонов не планируем. Сначала приведём в порядок восстановленный код и исправим ошибки, сохранив логику V3 и [намеренные изменения Enhanced](#изменения-в-игре). Затем займёмся новым контентом. Долгосрочная цель — версия для Windows без эмулятора.

Обе версии **Mascot Capsule V3** собираются из Java-кода, 612 штатных файлов, отдельных иконок предметов и таблиц JSON. Исходный JAR игры не требуется. По умолчанию собирается мод. Сейв и раскладка KEmulator остаются только в [архивах релизов](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/releases).

[**Руководства**](docs/README.ru.md) · [Исходники и ресурсы](docs/sources/README.ru.md) · [План](ROADMAP.md) · [Архитектура](docs/architecture/README.ru.md) · [Проверки](tests/README.md)

## Сборка в Windows

Понадобятся PowerShell 7, полный JDK 8 с Nashorn (`javac.exe` и `jjs.exe`) и инструменты Java ME из [DeepOpen code/build](https://github.com/BaalNetbek/DeepOpen/tree/main/code/build). Для обеих версий нужны `libs/cldc11.jar`, `libs/midp21.jar`, `libs/jsr135.jar`, `libs/mascotv3.jar`, `libs/nokiaui.jar`, `tools/preverify.exe` и `tools/preverify2.exe`. Оба EXE должны лежать рядом. Для Enhanced также нужен `libs/jsr75_file.jar` из того же SDK.

Результаты сборки Enhanced и проверок сюжета для конкретных версий указаны в [PR № 7](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pull/7). В полном клоне этой ветки укажите свои пути и запустите команды для нужных вариантов.

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk8'
$env:GOF2_J2ME_SDK = 'C:\path\to\DeepOpen-main\code\build'
./Build.ps1
./Build.ps1 -Variant Stock
```

| Команда | Результат | Классы Java |
| --- | --- | --- |
| `./Build.ps1` | `dist/GOF2-1.0.4-enhanced.jar` | 135 исходников Java и сгенерированные `ModConfig`, `ItemIds`, `ItemGroup`, `ItemType`, `ShipIds`, `SystemIds`, `StationIds`, `MedalIds`, `StoryStage` и `StoryData` |
| `./Build.ps1 -Variant Stock` | `dist/GOF2-1.0.4-stock.jar` | 125 исходников из [коммита чистой V3](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/696aac30a6c171221c1dfc1f1acd1716dfc7f191) |

**ZIP или неполный клон.** Для Enhanced используются файлы из распакованного архива ветки. Для Stock скрипт извлекает чистые Java-файлы из локальной истории командой `git archive`. Если этого коммита нет, распакуйте [архив чистых исходников](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/archive/696aac30a6c171221c1dfc1f1acd1716dfc7f191.zip) и передайте путь к его каталогу `src` текущему скрипту.

```powershell
./Build.ps1 -Variant Stock -StockSource 'C:\path\to\clean\src'
```

Обе сборки используют текущие базовые определения из `data/items` и `data/world`, таблицы и ресурсы. Для сравнения с исходной версией Stock оставьте эти данные без изменений. Другой путь к результату можно задать через `-OutputJar`.

**[Сохранения в KEmulator](docs/saves/README.ru.md).** Enhanced использует G2SV v3. Для переноса RMS закройте игру и запустите [конвертер](tools/ImportSaves.ps1).

## Изменения в игре

### Particle Shield и чертёж

- Mashon Redal продаёт чертёж Particle Shield за 160 000 кредитов на K’ane в системе Ni’mrrod. После покупки он остаётся в баре.
- Ёмкость щита — 380 единиц, время восстановления — 55 000 мс. Для сборки нужны Fluxed Matter Shield, 10 Pure Wueterion, 30 Nanotech, 20 Energy Cells и 25 Microchips.
- Штатные чертежи оборудования и ракет стоят как в PC Full HD с округлением. Для основного оружия цена составляет четверть округлённой, а для Wolverine установлена цена 30 000 кредитов. Khador Drive выдаётся по сюжету. Цены можно менять в `blueprintPrice` в [описании предмета](data/items).

### Добыча

- В Info у буров есть **Core Yield**. Это число ядер за успешное извлечение с учётом свободного места в трюме. Gunant’s Drill даёт 3 ядра, остальные буры по умолчанию дают по одному. Сначала трюм заполняют ядра, оставшееся место занимает руда.
- Обе границы цены ядер руды и Void Essence увеличены в пять раз.
- Десять обычных ядер называются **Pure Gold**, **Pure Titanium** и так далее. Их описание в Info объясняет добычу и переработку. Имя Void Essence сохранено.
- Khador просит добыть 5 Void Essence из ядер астероидов класса A в пространстве Войдов и сразу засчитывает их в рецепт Khador Drive. Для рецепта также требуется по одной единице Pure Hacekaite, Pure Wolperite и Pure Wueterion.
- В рецептах Shadow Ninja, Gunant’s Drill, T’yol, Fluxed Matter Shield и Rhoda Blackhole обновлён состав материалов и компонентов.
- В ангаре откройте вкладку **Refinery** между Shop и Blueprints. У руды те же иконки, что и в Shop. Выберите руду, нажмите **Refine**, затем выберите число партий кнопками влево и вправо и подтвердите кнопкой огня. Одна партия превращает 30 т руды в 1 т соответствующего Pure-материала без платы кредитами. Void Crystals и Void Essence переработке не подлежат.

### Маскировка

- Длительность работы взята из полной версии. Кулдаун J2ME складывается из времени зарядки и 7 секунд кулдауна на Normal в полной версии. Для U’tool установлен кулдаун 5 секунд. Отсчёт начинается после окончания маскировки, в том числе при ручном отключении.
- Диапазон цен готового Shadow Ninja — от 59 800 до 91 699 кредитов.

### Корабли и цены

- Phantom всегда есть в продаже на Ko-on. Цена рассчитывается по общим правилам при любом наборе медалей.
- При покупке и зачёте корабля в ангаре скидка от базовой цены равна техуровню станции в процентах. Базовая цена Phantom — 332 200 кредитов. На Ko-on с техуровнем 5 цена составляет 315 590.

### Медали и награды

В Enhanced пять золотых медалей. В меню **Status → Medals** выберите медаль и нажмите **Info**. Условия видны сразу. Длинные списки прокручиваются клавишами вверх и вниз. [Прогресс](docs/medals/README.ru.md#награды-и-загрузка) зависит от состава текущих каталогов.

| Медаль | Условие | Что видно в Info |
| --- | --- | --- |
| Veteran | Выдаётся в начале игры | Описание |
| Geologist | Добыть буром все 11 типов ядер из астероидов класса A, включая Void Essence | Счётчик и недостающие ядра. Переработка руды не засчитывается. |
| Explorer | Пристыковаться к каждой из 100 станций в 22 системах | Счётчик посещений. Непосещённые станции можно найти на карте. |
| Engineer | Изготовить хотя бы один предмет по каждому из 14 чертежей. Чертёж Khador Drive выдаётся по сюжету. | Счётчик и единый список ещё не изготовленных предметов, включая те, для которых пока нет чертежа |
| Void Terror | Завершить кампанию | Описание |

- После получения **Void Terror** на портрете Кита в меню Status появляются чёрные очки. Пилоты сопровождения в залах ожидания сами платят за место в команде. Их можно взять даже при нулевом балансе.
- Когда собраны **все пять золотых медалей**, чёрные очки сменяются золотыми, а на Thynome открывается продажа VoidX.

### Интерфейс

- Устаревшей вкладки Online в меню нет.
- В Info время перезарядки оружия, ускорителей и маскировок подписано **Recharge time**. Положительные процентные бонусы ускорителей, маневровых сопел и сжатия груза показываются со знаком `+`.
- В ангаре и Info используются ячейки 37 × 15. При покупке и продаже в ангаре предметы группируются по типу.
- В Info указаны время и скорость восстановления щитов, а также скорость ремонта корпуса и брони ремонтными ботами. Для фона карты по умолчанию используется изображение 512 × 512.

## Настройка своей сборки

Чтобы собрать свой вариант мода, найдите нужный файл в таблице, внесите правки и снова запустите [Build.ps1](Build.ps1).

| Что изменить | Где править | Как передать свою копию |
| --- | --- | --- |
| Предметы, характеристики, рецепты и цены чертежей | [data/items](data/items) · [Формат](docs/item-fields/README.ru.md) | `-ItemDirectory` |
| Продавца Particle Shield, множитель цены ядер, продажу Phantom и ширину ячейки | [content.json](content.json) | `-ContentFile` |
| Порядок медалей и английские тексты | [data/medals.json](data/medals.json) · [Правила и ключи](docs/medals/README.ru.md#редактирование-каталога) | |
| Реплики Хадора и пилотов сопровождения, подсказки и подписи настроек | [tools/EnhancedData.json](tools/EnhancedData.json) | |
| Корабли, системы и станции | [data/world](data/world) · [Руководство](docs/world/README.ru.md) | `-WorldDirectory` для Enhanced |
| Сюжетные задания, диалоги и награды | [data/missions](data/missions) · [Кампания](docs/story/README.ru.md) | `-MissionDirectory` для Enhanced |
| Иконки кораблей в Enhanced | [assets/ships](assets/ships) | `-ShipIconDirectory` |
| Дополнительные модели Mascot в Enhanced | `assets/models/` · [Форматы](docs/world/README.ru.md#собственные-модели) | `-ModelDirectory` |
| Агенты, штатные группы деталей и тексты | [tables/stock](tables/stock) · [Руководство](tables/README.md) | `-TableDirectory` |
| Штатные изображения, звуки, текстуры, модели и анимации | [assets/stock](assets/stock) · [Руководство по ресурсам](assets/README.md) | `-AssetDirectory` |
| Иконки по классам предметов, включая Particle Shield | [assets/items](assets/items) · [Упаковка иконок](assets/README.md#item-icons) | `-IconDirectory` |
| Фон карты мода | [assets/fog-512.png](assets/fog-512.png) | |

У предмета и PNG **37 × 15** совпадают подпапка и имя файла. Например, [AB-3](data/items/tractor-beams/ab-3-kingfisher.json) использует [эту иконку](assets/items/tractor-beams/ab-3-kingfisher.png). Поля `enhanced` меняют только версию мода. Для импорта старых записей сохраняйте исходный порядок предметов и ингредиентов.

В [руководстве по иконкам оборудования](docs/icons/README.ru.md) показано, как меняется рисунок от уровня к уровню и как проверить Particle Shield покоординатным наложением.

### Ключи предметов и порядок в ангаре

- Сборщик Enhanced находит предметы по именам файлов и сортирует дополнительные ключи после [закреплённых позиций](tools/legacy-slots.json). Имя файла без расширения служит постоянным ключом для рецептов, `visualFrom` и сохранений. Для переименования в игре меняйте `name`.
- Для сортировки используйте [order.json](data/items/order.json). Перемещайте типы внутри группы и ключи внутри типа. Новый предмет по умолчанию попадает в конец своего типа. Техуровень на порядок не влияет. Сортировка меняет только отображение в магазине и списке выбора оборудования из груза.
- В [beam-lasers](data/items/beam-lasers) вынесены Wulf, Cougar и Wolverine. В Info они подписаны **Beam Laser**. У всех трёх сохранены тип лазера V3 и исходная боевая модель.

Для Polytron Boost, AB-4 Octopus, Ketar Repair Bot II и Rhoda Vortex пока есть только эскизы иконок. Particle Shield доступен в игре. Enhanced загружает отдельные PNG по первому запросу и кеширует их для всех экранов. В Stock сохранён атлас.

### Корабли, системы, станции и сюжет

В [legacy-slots.json](tools/legacy-slots.json) закреплены номера 37 кораблей, 22 систем, 100 станций и 46 этапов кампании. Оставьте этот файл без изменений. У каждого корабля, системы и станции имя JSON-файла служит постоянным ключом. Для переименования в игре меняйте `name`.

| Что изменить | Где править |
| --- | --- |
| Название, слоты, цену и предпросмотр Phantom | [phantom.json](data/world/ships/phantom.json) · [Иконка 31 × 15](assets/ships/phantom.png) |
| Продажу корабля на Ko-on | В [content.json](content.json) у `shipStock` указаны `ship` и `station` |
| Техуровень и планету K’ane | [kane.json](data/world/stations/kane.json) |
| Орбиты, соседей, врата и региональный напиток | [union.json](data/world/systems/union.json) |
| Этап сдачи эссенции | [collect-void-essence.json](data/missions/campaign/collect-void-essence.json) |

Сборщик определяет систему станции по списку `stations`. Для Mashon достаточно указать станцию. У штатных агентов сохранены отдельные ссылки на систему и станцию. Например, у Tulant Kheont указаны Behén и Taygete, хотя Taygete находится в Pan. Это исходные данные V3.

Сборщик Enhanced автоматически находит корабли, системы и станции в [data/world](data/world) и сортирует дополнительные ключи внутри каждого каталога. В [руководстве по миру](docs/world/README.ru.md) разобраны модели, продажа кораблей, маршруты, экономика и обычные задания.

### Сюжетные миссии

У каждого из 46 штатных этапов есть [свой JSON](data/missions/campaign). Ключи [дополнительных этапов](docs/story/README.ru.md) компилятор читает из [data/missions/ids.json](data/missions/ids.json). Позиция в списке определяет номер этапа. Порядок прохождения задают ссылки `next`. Сохранения используют постоянный ключ этапа. В Stock осталась исходная кампания.

## Исходники и совместимость

- [src/AE](src/AE) содержит отрисовку Mascot V3, ввод, звук и математику.
- [src/GoF2](src/GoF2) содержит игровое состояние, бой, добычу, миссии и [работу с сохранениями](src/GoF2/RecordHandler.java).
- [src/Main](src/Main) содержит MIDlet и экраны игры, включая [ангар](src/Main/HangarWindow.java) и [бар](src/Main/SpaceLounge.java).
- [tools/EnhancedData.js](tools/EnhancedData.js) применяет изменения мода к упакованным данным и создаёт Java-константы во временной папке. Старые [скрипты правки байткода](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/5b3abf5d3160523d0271565cb46fd8f1b4b5583d/patches) доступны в истории проекта.

### Где менять логику

- [catalog.json](tools/catalog.json) задаёт количество общих ресурсов, число и размеры штатных таблиц для проверки и генерации констант. [ItemDefinition](src/GoF2/ItemDefinition.java) хранит общие характеристики и рецепты. Цена и количество хранятся в экземпляре предмета.
- [Generator](src/GoF2/Generator.java) формирует ассортимент. Покупку и продажу предметов обрабатывают [HangarList](src/Main/HangarList.java) и [Item.transaction](src/GoF2/Item.java). [HangarTransactions](src/GoF2/HangarTransactions.java) отвечает за цены, обмен кораблей и переработку руды.
- [Campaign](src/GoF2/Campaign.java) применяет цели и награды из `StoryData`. [Status](src/GoF2/Status.java) отслеживает текущий этап и последнюю достигнутую сюжетную веху V3.
- [RecordHandler](src/GoF2/RecordHandler.java) управляет слотами. [SaveSerializer](src/GoF2/SaveSerializer.java) описывает формат G2SV, [FileStorage](src/GoF2/FileStorage.java) отвечает за доступ к файлам через JSR-75.

Позиции Particle Shield и продавца закреплены для совместимости со старыми данными. [G2SV v3](docs/saves/README.ru.md) хранит прогресс производства по ключам продукта и ингредиентов. Проверяйте изменения рецептов на копии слота с незавершённым производством.

Java-код восстановлен из V3 1.0.4 с помощью [имён из DeepOpen](https://github.com/BaalNetbek/DeepOpen/tree/main/Recaf/GoF2/V3_1.0.4) и Vineflower 1.11.2. У части переменных остались имена, присвоенные декомпилятором. Компилятор читает исходники Java 1.3 и создаёт классы формата 1.1 с пустым путём к готовым классам приложения. После проверки CLDC скрипт упаковывает JAR для MIDP 2.0 с фиксированными метками времени. Для сравнения контрольных сумм используйте одинаковые версии инструментов.

## Проверки

[Руководство по тестам](tests/README.md) содержит команды для PowerShell 7 и JDK 8. Соберите обе версии и задайте в `$kem` путь к KEmulator nnx64 2.22.1. Начните с [проверки игры](tests/README.md#environment-and-game-smoke-checks). Для Stock понадобится копия `1.rms`, если хотите проверить загрузку сейва.

Отдельно проверяются [перенос и восстановление сейвов](docs/saves/README.ru.md#проверки), [мир и иконки](docs/world/README.ru.md#проверки) и [кампания с временными заданиями](docs/story/README.ru.md#проверки). Проверки без окна охватывают отдельные сценарии. Полное прохождение кампании пока не проверено.
