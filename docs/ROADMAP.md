# Roadmap

Wensen die nog moeten. Met een ster wat het meeste oplevert.

## Nakijken op de Xperia 1 VI

- Hoogte van de notch tegen de statusbalk, de hoeken van 16 dp, het volume-signaal (de emulator heeft geen audio).
- Gedrag als Sony de toegankelijkheidsdienst uitzet na een update (IslandKeeper met Shizuku).
- Echte apps en gesprekken op het toestel: mediasessies, het hartje in Spotify en PixelPlayer, welke app de camera heeft.
- De equalizer en de springs: batterij en framerate op 120 Hz.
- Installeren via de browser (beperkte instellingen voor toegankelijkheid).
- Twee spelers tegelijk met de echte Sonos: de druppel, het hoesje in de kaart en opzij vegen naar de andere speler.
- Live updates van echte apps: de stappen en stops van een bezorging of rit, en de aankomsttijd van Maps.
- De pil weg in de eigen speler: Spotify (speler, lyrics, minispeler) en andere muziek-apps.
- Sonos via PixelPlayer: de groepsnaam op het eiland, de hoes van PixelPlayer en één kaart naast de Sonos-app.
- De verversing van het scherm met de equalizer op halve snelheid: zakt die nu onder de 60 Hz?
- Pauze op de kaart met de echte Sonos-app ernaast: het icoon draait meteen om (nagespeeld met nep-spelers, niet met de Sonos).
- De pil in de echte PixelPlayer: geen flits na het meldingenpaneel, en weg in het Connect device-paneel (`HIDE_ISLAND`, vanaf mod.16).
- De volumebalk met de Sonos: het glijden na een tik is op de telefoon gemeten en goed. Nog na te kijken: de speakernaam (kort, binnen de balk, vervaagt van kant) en de volumeknoppen zonder vertraging.

## Nakijken op een telefoon met cameragat

- De banner onder de lens, en de klok en de volumebalk ernaast (nagekeken op emulators).

## Muziek

- Een equalizer die echt op de muziek beweegt (Visualizer, vraagt microfoonrecht, daarom een keuze).
- De hoes vervaagd als achtergrond van de geopende kaart.
- De pil ook weg als er een venster over de eigen speler ligt (wachtrij, uitvoer kiezen).

## Gesprekken

- Weigeren met een kort sms-antwoord ("Ik bel je zo terug").
- Contactfoto uit Contacten als de bel-app er geen meegeeft.

## Systeem en apparaten

- ★ Opladen als druppel die zich vult: de handtekening van Drip, met snelladen als snellere golf, en Battery Care van Sony
  ("houdt op 80%").
- Schermafbeelding en schermopname: miniatuur in de notch met delen en verwijderen, en een rode stip met tijd tijdens
  het opnemen.
- Wekker die afgaat: snoozen en uitzetten in de notch.
- Wifi of mobiel weg, vliegtuigmodus, hotspot aan met het aantal verbonden apparaten.

## Tijd en planning

- Snelle timer, stopwatch en pomodoro starten vanuit de notch.
- Spraakmemo opnemen vanuit de notch, met de duur erin.

## Live updates

- ★Navigatie: rijstrookadvies erbij.

## Meldingen

- Meerdere meldingen gestapeld, met kleine bolletjes van de apps die wachten.
- Per app een eigen haptiek en kleur.

## Bediening en uitbreiden

- ★ Volgorde zelf kiezen: in de instellingen een lijst van wat Drip kan tonen (gesprekken, navigatie en andere live-updates,
  muziek, camera en microfoon, zaklamp, opladen), waar mogelijk per app, die je versleept. Het bovenste wordt het grote
  eiland, het tweede het bolletje ernaast. Nu ligt de volgorde vast in die rij; navigatie gaat dus al voor muziek.
  Testen kan op een nieuwe Xperia-emulator (`tools/xperia-corners/make-emulator.sh`, de oude is op 2026-12-05 weggehaald).
- Een widget van je startscherm in de geopende notch (agenda, weer, notities), zoals Shima dat kan.
- Een mini-bedieningspaneel bij een lege notch (vegen langs de bovenrand): zaklamp, wifi, bluetooth, draaien, niet storen.

## Uiterlijk

- Camera in de hoek van het scherm: de gesloten pil staat op het midden van de camera en loopt daardoor half buiten beeld. Op het scherm houden, met de inhoud naast de lens en de kleine druppel aan de andere kant.
- Glas: de geopende kaart met een vervaagde achtergrond in plaats van zwart.
- Licht eiland in licht thema.
- Liggend en in games: een klein eiland in de hoek, of alleen gesprekken laten zien.
- Het eiland verbergen terwijl het meldingenpaneel open is.
- Apps zonder startscherm-icoon tonen met hun naam en icoon (manifest `<queries>` verbreden).
