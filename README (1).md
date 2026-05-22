<div align="center">

# 🤖 AiScanner

### Application Mobile Android de Scan Intelligent d'Objets par Intelligence Artificielle

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Flask](https://img.shields.io/badge/Flask-000000?style=for-the-badge&logo=flask&logoColor=white)
![Railway](https://img.shields.io/badge/Railway-0B0D0E?style=for-the-badge&logo=railway&logoColor=white)

**Projet de Fin d'Année — PFA 2025/2026**

</div>

---

## 📖 À propos du projet

**AiScanner** est une application mobile Android intelligente qui permet à l'utilisateur de scanner les objets de son environnement à l'aide de la caméra de son smartphone. L'application identifie automatiquement les objets capturés grâce à l'**Intelligence Artificielle** (Google ML Kit), affiche leur localisation géographique sur une **carte interactive** (OpenStreetMap), et sauvegarde l'historique complet des scans dans **Firebase Realtime Database** ainsi que dans un **backend REST API** développé en Flask Python et déployé sur Railway.

---

## ✨ Fonctionnalités principales

- 🔐 **Authentification sécurisée** via Firebase Authentication (inscription, connexion, déconnexion)
- 📸 **Détection d'objets en temps réel** avec Google ML Kit et affichage du pourcentage de confiance
- 🗺️ **Géolocalisation GPS précise** des scans avec affichage sur OpenStreetMap
- 🔊 **Synthèse vocale (Text-to-Speech)** pour annoncer l'objet détecté
- 📚 **Historique complet** des scans avec photos, labels et coordonnées GPS
- ☁️ **Double sauvegarde** : Firebase Realtime Database + Backend Flask personnel
- 🎯 **Reconnaissance intelligente** avec seuil de confiance configurable

---

## 🏗️ Architecture du projet

Le projet est composé de **deux dépôts complémentaires** :

| Composant | Description | Repository |
|-----------|-------------|------------|
| 📱 **Frontend Android** | Application mobile (ce repo) | `AiScanner-Android` |
| ⚙️ **Backend API** | Serveur REST en Flask Python | [AiScanner-Backend](https://github.com/salmaamarir/AiScanner-Backend) |

### Architecture en couches

```
┌─────────────────────────────────────────────┐
│   📱 Couche Présentation (Android UI)       │
│   Login • Scan • History • Maps Activities  │
├─────────────────────────────────────────────┤
│   🧠 Couche Métier (Kotlin)                  │
│   ML Kit • GPS Manager • TTS Engine         │
├─────────────────────────────────────────────┤
│   ☁️  Couche Données                          │
│   Firebase Auth + Realtime DB               │
│   Backend Flask + SQLite (Railway)          │
└─────────────────────────────────────────────┘
```

---

## 🛠️ Technologies utilisées

### Mobile (Android)
- **Langage** : Kotlin
- **IDE** : Android Studio
- **Architecture** : MVVM + ViewBinding
- **Compatibilité** : Android 7.0+ (API 24, 99,2% des appareils)
- **Caméra** : CameraX
- **IA** : Google ML Kit (détection d'objets)
- **Cartographie** : OSMDroid (OpenStreetMap)
- **Synthèse vocale** : Android TextToSpeech API

### Backend
- **Framework** : Flask (Python)
- **Base de données** : SQLite
- **Déploiement** : Railway Cloud
- **API** : REST (JSON)

### Services Cloud
- **Firebase Authentication** — Gestion des utilisateurs
- **Firebase Realtime Database** — Stockage temps réel
- **Railway** — Hébergement du backend Flask

---

## 📑 Documentation du projet

| Document | Description |
|----------|-------------|
| 📊 [Présentation PFA](./AiScanner_Presentation_PFA.pptx) | Slides de soutenance |
| 📄 [Rapport détaillé](./Rapport_AiScanner_Ameliore.docx) | Rapport complet du projet |
| 🎥 Démo vidéo | À venir |

---

## 🚀 Démarrage rapide

### Prérequis
- Android Studio (Hedgehog ou plus récent)
- JDK 17+
- Un appareil Android ou un émulateur (API 24+)
- Un compte Firebase configuré

### Installation

```bash
# 1. Cloner le repository
git clone https://github.com/salmaamarir/AiScanner-Android.git

# 2. Ouvrir le projet dans Android Studio

# 3. Ajouter votre fichier google-services.json dans app/

# 4. Synchroniser Gradle puis lancer l'application
```

### Permissions requises
- 📷 `CAMERA` — Pour la capture d'images
- 📍 `ACCESS_FINE_LOCATION` — Pour la géolocalisation GPS
- 🌐 `INTERNET` — Pour Firebase et le backend Flask

---

## 📊 Aperçu fonctionnel

### Modules développés

| Module | Description | Technologies |
|--------|-------------|--------------|
| **A1** — Authentification | Inscription, connexion, déconnexion | Firebase Auth |
| **A2** — Backend personnel | API REST et persistance | Flask, SQLite, Railway |
| **A3** — Caméra, GPS, Maps | Capture, géoloc, cartographie | CameraX, GPS, OSMDroid |
| **A4** — Intelligence Artificielle | Détection d'objets temps réel | Google ML Kit |

---

## 🎯 Règles métier clés

- ✅ Seul un utilisateur authentifié peut accéder aux fonctionnalités
- ✅ Chaque scan est sauvegardé **simultanément** sur Firebase et sur le backend Flask
- ✅ Si la confiance IA est < 10%, l'objet est classifié comme *"Unknown Object"*
- ✅ Chaque utilisateur ne voit que ses propres scans (filtrage par UID Firebase)
- ✅ Permissions caméra et GPS demandées à l'exécution (runtime permissions Android 6+)

---

## 👤 Auteur

<div align="center">

**Salma AMARIR**

*Filière : Ingénierie Informatique — Développement Digital & Systèmes d'Information*

**Encadré par :** Mohammed BOUSMAH

</div>

---

## 📝 Licence

Ce projet a été réalisé dans le cadre d'un Projet de Fin d'Année académique.  
Tous droits réservés © 2026 Salma AMARIR.

---

<div align="center">

⭐ **Si ce projet vous plaît, n'hésitez pas à lui mettre une étoile !** ⭐

</div>
