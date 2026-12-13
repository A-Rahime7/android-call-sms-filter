# Application Android de filtrage des appels et SMS

Projet académique individuel (4ᵉ année, 2025–2026).

## Fonctionnalités
- Gestion d'une liste noire et d'une liste blanche de numéros
- Vérification de chaque appel entrant à partir de ces listes
- Rejet automatique des appels non autorisés (Android 9 ou plus)
- Notification indiquant la raison du blocage
- Alerte sonore et notification pour les SMS de numéros filtrés (le message reste dans la boîte de réception)

## Technologies
Java, XML, Android Studio, BroadcastReceiver, TelecomManager

## Permissions principales
L'application a besoin d'accéder à l'état du téléphone, au journal d'appels,
à la réception des SMS et aux notifications, et de pouvoir mettre fin aux appels.

## Lancer le projet
1. Cloner le dépôt et l'ouvrir dans Android Studio
2. Exécuter l'application sur un appareil ou un émulateur
3. Accorder les permissions demandées

## Limites
Le rejet des appels utilise une méthode dépréciée depuis Android 10.
Son comportement peut varier selon l'appareil.
