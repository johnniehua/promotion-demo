# Portfolio-Demo starten

Die Demo verwendet eine isolierte H2-In-Memory-Datenbank und fiktive Beispieldaten.
Sie verbindet sich nicht mit der Hochschul-Datenbank und benoetigt kein Hochschul-VPN.

## Lokal starten

Voraussetzungen: Java 21.

Linux/macOS:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo
```

Anschliessend die von Spring Boot angezeigte lokale Adresse oeffnen (standardmaessig Port 8080).

## Wichtige Hinweise

- Alle Demo-Unternehmen und Stellenangebote sind fiktiv.
- Die Datenbank ist fluechtig: Nach einem Neustart wird sie neu angelegt und erneut befuellt.
- Im Demo-Profil ist der HTTP-Zugriff fuer die oeffentliche Vorfuehrung freigegeben. Keine echten Konten oder vertraulichen Daten verwenden.
- Das Demo-Profil deaktiviert nicht automatisch jede Vaadin-Route mit Rollenannotation; geschuetzte Profil-/Bearbeitungsseiten koennen weiterhin eine Anmeldung verlangen.
- Fuer den normalen Betrieb werden DB_URL, DB_USERNAME und DB_PASSWORD als Umgebungsvariablen benoetigt.
- Vor dem Push auf GitHub unbedingt pruefen, dass keine Zugangsdaten, echten Nutzerdaten oder Hochschul-Konfigurationen im Repository liegen.

## Deployment

Das Projekt ist eine Spring-Boot-/Vaadin-Anwendung und benoetigt einen Java-Host. GitHub Pages kann den Java-Server nicht ausfuehren. Auf dem Hosting-Anbieter das Profil `demo` aktivieren (z. B. Umgebungsvariable `SPRING_PROFILES_ACTIVE=demo`).
