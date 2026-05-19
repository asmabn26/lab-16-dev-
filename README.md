# ServiceChronometreJava ⏱️

Une application Android en Java démontrant l'utilisation d'un **Foreground Service** combiné à un **Bound Service** pour créer un chronomètre persistant.

## 🚀 Fonctionnalités
- **Chronomètre en arrière-plan** : Le temps continue de s'écouler même si l'application est fermée ou si le téléphone est verrouillé.
- **Foreground Service** : Utilise une notification persistante pour éviter que le système ne tue le processus.
- **Bound Service** : Communication en temps réel entre l'activité (`MainActivity`) et le service (`ChronometreService`) pour l'affichage fluide du temps.
- **Permissions Android 13+ & 14+** : Gestion correcte des notifications (`POST_NOTIFICATIONS`) et du type de service (`FOREGROUND_SERVICE_DATA_SYNC`).
- **Interface Moderne** : Design épuré avec des thèmes de couleurs professionnelles (Bleu) et des badges d'état dynamiques.

## 🛠️ Architecture technique
- **`MainActivity.java`** : Gère l'interface utilisateur, demande les permissions et se lie au service pour récupérer le temps.
- **`ChronometreService.java`** : Contient la logique du chronomètre (ScheduledExecutorService) et gère la notification système.
- **Thème & UI** : Utilise Material3 avec une palette personnalisée définie dans `colors.xml` et des drawables personnalisés pour les états (En cours / Arrêté).

## 📱 Installation
1. Clonez le dépôt.
2. Ouvrez le projet dans **Android Studio**.
3. Compilez et lancez sur un appareil physique ou un émulateur (API 24+ recommandé).

## 🔑 Permissions Requises
L'application déclare et gère les permissions suivantes :
- `FOREGROUND_SERVICE`
- `FOREGROUND_SERVICE_DATA_SYNC` (Spécifique Android 14+)
- `POST_NOTIFICATIONS` (Demandée au runtime sur Android 13+)

---
Développé avec ❤️ pour illustrer les services Android.