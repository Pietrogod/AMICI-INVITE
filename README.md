# Amici (fase 1)

Mod Fabric per Minecraft Java 26.3: schermata Amici, lista amici salvata e riquadro di invito
in alto a destra con ✓ / ✗. La rete (indirizzo fisso con playit.gg, inviti veri, ingresso nel mondo) arriva nella fase 2.

## Come ottenere il file .jar (senza installare niente)
1. Crea un account su github.com e un nuovo repository (anche privato).
2. Carica tutti i file di questa cartella (trascinali nella pagina "uploading an existing file").
   Attenzione: devono finire nel repository anche la cartella nascosta `.github`.
3. Vai nella scheda **Actions**: parte da solo il lavoro "build" (circa 3-5 minuti).
4. Quando è verde, aprilo e scarica **Artifacts**: dentro c'è `amici-0.1.0.jar`.
   (Ignora il file che finisce con `-sources.jar`.)
5. Se il lavoro diventa rosso, copiami l'errore che vedi nel log e lo correggo.

## Installazione in Prism Launcher
Istanza Minecraft 26.3 con Fabric Loader (0.20.1 o superiore), poi nella cartella `mods`:
Fabric API per la 26.3 e `amici-0.1.0.jar`. Serve Java 25.

## Uso
- `O` apre la schermata Amici (tasto cambiabile in Opzioni > Controlli).
- Aggiungi un amico con nome e codice, poi prova "Simula invito (test)" per vedere il riquadro.
- `Y` / `N` oppure un clic su ✓ / ✗ rispondono all'invito.
