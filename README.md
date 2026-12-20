# Galaxy on Fire 2 Java ME — Particle Shield

Патчи для локальной сборки Galaxy on Fire 2 1.0.4 (Mascot V3) под KEmulator. Чертёж Particle Shield продаёт Mashon Redal на K’ane в системе Ni’mrrod за 60 000 кредитов. После покупки продавец остаётся в баре. Золотые медали Handyman и Engineer требуют 14 полученных и 14 завершённых разных чертежей соответственно.

Ангар и Info используют ячейки 37 × 15 с иконками 31 × 15. Предустановленный сейв и настройки клавиатуры доступны отдельными архивами в разделе Releases.

[DeepOpen](https://github.com/BaalNetbek/DeepOpen) — справочный проект с декомпилированным и деобфусцированным кодом Java ME. Для этого релиза патчи из репозитория применялись напрямую к JAR 1.0.4. Инструкция ниже воспроизводит эту сборку.

## Сборка

Запустите из PowerShell. Нужен Nashorn (`jjs.exe`) из Java 8.

    .\Build.ps1 -BaseJar 'C:\path\to\base.jar' -OutputJar 'C:\path\to\ParticleShield.jar' -Jjs 'C:\path\to\Java8\bin\jjs.exe'

Сборка принимает следующие входные JAR (SHA-256):

- Локальная сборка 1.0.4 до добавления Particle Shield — `E7096ACCBAC735AE24540DEA0DE4387B2353ECB581FF95C8E8F4AA944FEA4E2B`.
- Промежуточная сборка с Particle Shield и показом скорости восстановления — `6E977114C096AF18C0BD657BCFCE53BE1B9B4AAA79CCB8424FDC829D25310645`.

[English README](README.en.md)
