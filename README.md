# ByStudents4Students

Mobilna aplikacija se može preuzeti na adresi: http://softeng.pmf.kg.ac.rs:10040/index.html

## Opis projekta

Sistem napravljen kako bi zblizio studente u ucenju i druzenju. Platforma je zasnovana na .NET 8 backendu, PostgreSQL bazi podataka i Android Studio (Kotlin) mobilnoj aplikaciji.

### Struktura direktorijuma

Nakon kloniranja repozitorijuma, struktura projekta je sledeća:

spark  
├── README.md  
├── documentation # Tehnička dokumentacija  
├── frontend # Android Studio projekat (Java/Kotlin)  
├── backend # .NET 8 Web API projekat  
│── ai_service #python  
└── database # SQL skripte za inicijalizaciju baze

### Preduslovi

Pre pokretanja projekta potrebno je instalirati sledeći softver:

- Git (za kloniranje repozitorijuma)  
   [https://git-scm.com/downloads](https://git-scm.com/downloads)

- .NET 8 SDK (za backend deo)  
   [https://dotnet.microsoft.com/download/dotnet/8.0](https://dotnet.microsoft.com/download/dotnet/8.0)

- PostgreSQL (baza podataka)  
   [https://www.postgresql.org/download/](https://www.postgresql.org/download/)

- pgAdmin 4 (opciono, za lakše upravljanje bazom)  
   [https://www.pgadmin.org/download/](https://www.pgadmin.org/download/)

- Android Studio (za razvoj i pokretanje mobilne aplikacije)  
   [https://developer.android.com/studio](https://developer.android.com/studio)

## Konfiguracija okruženja

### Backend konfiguracija

U fajlu backend/appsettings.json podesite parametre za PostgreSQL bazu i JWT, Urls:

```JSON
{
  "DefaultConnection": "Host=YOUR_HOST;Port=YOUR_PORT;Database=ByStudents4Students;Username=YOUR_USERNAME;Password=YOUR_PASSWORD"
},
"AllowedOrigins": [
  "http://YOUR_DOMAIN:10041",
  "http://YOUR_DOMAIN:10042",
  "http://localhost:BACKEND_PORT"
],
"AppSettings": {
  "Token": YOUR_TOKEN,
  "Issuer": YOUR_ISSUER,
  "Audience": YOUR_AUDIENCE
},
"MailSettings": {
  "Host": "smtp.gmail.com",
  "Port": 587,
  "Username": YOUR_EMAIL,
  "Password": YOUR_PASSWORD,
  "SenderEmail": YOUR_EMAIL,
  "SenderName": YOUR_SENDER_NAME
},
"Backend": {
  "ActivationUrl": "http://DOMAIN:BACKEND_PORT/api/auth/activate",
  "BaseUrl": "http://DOMAIN:BACKEND_PORT"
},
"AiServiceSettings": {
  "BaseUrl": "http://DOMAIN:AI_PORT/"
}
```

U backend/Program.cs

```
builder.WebHost.ConfigureKestrel(options =>
{
    options.ListenAnyIP(BACKEND_PORT);
});
```

### Mobilna aplikacija (Android Studio)

Da bi mobilna aplikacija komunicirala sa backendom podesite:

U frontend/app/src/main/java/com/example/bystudents4students/di/NetworkModule.kt

```kotlin
private const val BASE_URL = "http://DOMAIN:BACKEND_PORT/api/"

```

U frontend/app/src/main/java/com/example/bystudents4students/MainActivity.kt

```kotlin
private const val HUB_URL = "http://DOMAIN:BACKEND_PORT/chatHub"

```

- Emulator: Koristite adresu http://10.0.2.2:BACKEND_PORT/api

- Fizički uređaj: Koristite svoju lokalnu IP adresu (npr. http://192.168.1.1:BACKEND_PORT/api)

### Konfiguracija baze podataka

Pokrenite PostgreSQL servis.

Kreirajte novu bazu podataka pod nazivom ByStudents4Students

U novom query terminalu prekopirajte skripte koje se nalaze:

- database/city-uni-fac-prog-subj.sql
- database/user-meet-chat-int-cat.sql

## Instalacija i pokretanje

1. Kloniranje repozitorijuma

```Bash
git clone http://gitlab.pmf.kg.ac.rs/tvoj-nalog/tvoj-projekat.git
cd tvoj-projekat
```

2. Backend

```Bash
cd src/backend
dotnet restore
dotnet build
dotnet run
```

API će biti dostupan na adresi: http://localhost:PORT

3. Mobilna aplikacija

- Otvorite Android Studio.
- Odaberite Open i navigirajte do frontend.
- Sačekajte da se Gradle sinhronizuje.
- Pokrenite aplikaciju na emulatoru ili povezanom Android uređaju.
