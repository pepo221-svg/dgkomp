# PV Battery Monitor (Android)

Prosta aplikacja Android (Kotlin + Jetpack Compose), która:

- pobiera poziom baterii magazynu energii z API Twojej fotowoltaiki,
- pozwala ustawić progi alertów (niski / wysoki),
- wysyła powiadomienia push w tle (WorkManager co 15 minut).

## Co musisz mieć

1. Endpoint HTTP, który zwraca JSON z poziomem baterii.
2. Najlepiej pole z jedną z nazw:
   - `battery_level`
   - `batteryLevel`
   - `battery_percent`
   - `soc`
3. (Opcjonalnie) token API Bearer.

Przykładowa odpowiedź:

```json
{
  "battery_level": 67.4,
  "timestamp": "2026-06-27T08:00:00Z"
}
```

## Jak uruchomić

1. Otwórz projekt w Android Studio.
2. Poczekaj na synchronizację Gradle.
3. Uruchom na telefonie lub emulatorze.
4. W aplikacji wpisz:
   - API URL,
   - token (jeśli wymagany),
   - progi alertów.
5. Kliknij **Zapisz**, potem **Odśwież teraz**.

## Dalsze rozszerzenia

- integracja pod konkretny falownik (Fronius, Huawei, Solarman, Victron itp.),
- wykres historii poziomu baterii,
- osobne alerty dla ładowania/rozładowania,
- widget na ekran główny.
