# TP 12: Service SOAP avec Apache CXF et Sécurité WS-Security

Ce projet est un exemple de service web SOAP créé avec Apache CXF en utilisant une approche "code-first". Il expose un service `HelloService` et le sécurise à l'aide de WS-Security (UsernameToken).

## Table des matières
- [Technologies utilisées](#technologies-utilisées)
- [Prérequis](#prérequis)
- [Structure du projet](#structure-du-projet)
- [Comment compiler et exécuter](#comment-compiler-et-exécuter)
  - [Via un IDE (IntelliJ IDEA)](#via-un-ide-intellij-idea)
  - [Via la ligne de commande Maven](#via-la-ligne-de-commande-maven)
- [Endpoints](#endpoints)
- [Configuration de la sécurité](#configuration-de-la-sécurité)
- [Comment tester avec SoapUI](#comment-tester-avec-soapui)
  - [Test 1 : Sans authentification (doit échouer)](#test-1--sans-authentification-doit-échouer)
  - [Test 2 : Avec authentification (doit réussir)](#test-2--avec-authentification-doit-réussir)

---

## Technologies utilisées
- **Java 17**
- **Apache CXF 3.5.5** : Framework pour les services SOAP.
- **Maven**: Gestion des dépendances et du build.
- **WSS4J 2.4.1**: Implémentation de la sécurité WS-Security.
- **JAXB**: Binding XML pour les objets Java.
- **Jetty**: Serveur HTTP embarqué pour l'exécution.

## Prérequis
- JDK 17 ou supérieur.
- Apache Maven.
- Un client SOAP comme SoapUI ou Postman.

## Structure du projet
```
.
├── pom.xml               # Fichier de configuration Maven
└── src
    └── main
        └── java
            └── com
                └── example
                    └── cxf
                        ├── api/            # Interface du service (contrat)
                        │   └── HelloService.java
                        ���── impl/           # Implémentation du service
                        │   └── HelloServiceImpl.java
                        ├── model/          # Modèles de données (JAXB)
                        │   └── Person.java
                        ├── security/       # Logique de sécurité
                        │   └── UTPasswordCallback.java
                        ├── client/         # (Optionnel) Client Java
                        │   └── ClientDemo.java
                        ├── Server.java     # Serveur non sécurisé
                        └── SecureServer.java # Serveur sécurisé avec WS-Security
```

## Comment compiler et exécuter

### Via un IDE (IntelliJ IDEA)
1.  **Importez le projet** comme un projet Maven.
2.  **Rechargez les dépendances Maven** :
    -   Ouvrez la fenêtre Maven (`View` > `Tool Windows` > `Maven`).
    -   Cliquez sur le bouton `Reload All Maven Projects` (🔄).
3.  **Exécutez le serveur sécurisé** :
    -   Naviguez vers `src/main/java/com/example/cxf/SecureServer.java`.
    -   Faites un clic droit et sélectionnez `Run 'SecureServer.main()'`.

### Via la ligne de commande Maven
1.  Ouvrez un terminal à la racine du projet.
2.  Compilez le projet :
    ```bash
    mvn clean install
    ```
3.  Exécutez le serveur sécurisé :
    ```bash
    mvn exec:java -Dexec.mainClass="com.example.cxf.SecureServer"
    ```

Le serveur démarrera et affichera les informations de connexion dans la console.

## Endpoints
-   **WSDL du service sécurisé** : `http://localhost:8080/services/hello-secure?wsdl`
-   **Endpoint du service** : `http://localhost:8080/services/hello-secure`

## Configuration de la sécurité
Le service est sécurisé avec **WS-Security UsernameToken**. Les informations d'identification requises sont :
-   **Username**: `student`
-   **Password**: `secret123`
-   **Type de mot de passe**: `PasswordText` (transmis en clair dans l'en-tête SOAP)

La logique de validation se trouve dans `UTPasswordCallback.java`.

## Comment tester avec SoapUI

### Test 1 : Sans authentification (doit échouer)
1.  Créez un nouveau projet SOAP dans SoapUI avec le WSDL : `http://localhost:8080/services/hello-secure?wsdl`.
2.  Ouvrez une requête pour l'opération `sayHello`.
3.  Envoyez la requête sans aucune configuration d'authentification.
4.  **Résultat attendu** : Une erreur SOAP (`SoapFault`) indiquant un problème de sécurité.

### Test 2 : Avec authentification (doit réussir)

#### Option A : Ajout manuel de l'en-tête de sécurité
C'est la méthode la plus fiable si votre version de SoapUI ne supporte pas WSS nativement.

1.  Dans la fenêtre de la requête XML, insérez l'en-tête `<wsse:Security>` à l'intérieur de `<soapenv:Header>`.

**Exemple de requête complète :**
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:api="http://api.cxf.example.com/">
   <soapenv:Header>
      <wsse:Security xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd" xmlns:wsu="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd">
         <wsse:UsernameToken wsu:Id="UsernameToken-1">
            <wsse:Username>student</wsse:Username>
            <wsse:Password Type="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordText">secret123</wsse:Password>
         </wsse:UsernameToken>
      </wsse:Security>
   </soapenv:Header>
   <soapenv:Body>
      <api:sayHello>
         <name>World</name>
      </api:sayHello>
   </soapenv:Body>
</soapenv:Envelope>
```
2.  Envoyez la requête.
3.  **Résultat attendu** : Une réponse SOAP valide avec le message "Bonjour, World".

#### Option B : Utilisation de l'onglet "Auth" (si disponible)
1.  En bas de la fenêtre de requête, cliquez sur l'onglet **Auth**.
2.  Cliquez sur **Add New Authorization** et sélectionnez **WSS Username Token**.
3.  Remplissez les champs :
    -   **Username**: `student`
    -   **Password**: `secret123`
    -   **Password Type**: `PasswordText`
4.  Envoyez la requête. SoapUI ajoutera automatiquement l'en-tête de sécurité.

# Captures d'ecran
<img width="1895" height="1182" alt="Screenshot 2025-11-11 195722" src="https://github.com/user-attachments/assets/b18afd31-cb4e-40dc-8c14-cb2ee3503646" />
Premier lancement de SoapUi

<img width="1351" height="287" alt="Screenshot 2025-11-11 195902" src="https://github.com/user-attachments/assets/9be37fad-a732-4ca7-8866-0dae12491faa" />
<img width="1373" height="340" alt="Screenshot 2025-11-11 195949" src="https://github.com/user-attachments/assets/2628da05-1736-47a7-b0ad-81016fd6bf8d" />
Normal Service

<img width="1358" height="431" alt="Screenshot 2025-11-11 210422" src="https://github.com/user-attachments/assets/3b626380-5538-4d40-9349-659747d67cbd" />
<img width="1385" height="473" alt="Screenshot 2025-11-11 210450" src="https://github.com/user-attachments/assets/b2e70303-4aa5-471a-9038-baa48e1ed6c2" />
Secure service
