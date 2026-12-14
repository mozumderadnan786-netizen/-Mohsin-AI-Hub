# Mohsin AI Hub — Firebase setup

This repository is configured for a separate Firebase project. The Online Store's existing Supabase project is not part of this setup.

## Project target
- Firebase project ID: `mohsin-ai-hub`
- Hosting: repository root (same static app)
- Firestore rules: `firestore.rules`
- Firestore indexes: `firestore.indexes.json`

The project ID is a requested target and must be created/confirmed in Firebase Console before deployment. The files in this commit do not create a Google Cloud/Firebase project or enable billing/services.

## Required console setup
1. Create a Firebase project with project ID `mohsin-ai-hub` (if available).
2. Register a Web App named **Mohsin AI Hub** and copy its Firebase web configuration.
3. In Authentication → Sign-in method, enable **Anonymous**.
4. Create the Cloud Firestore database.
5. Deploy the rules and Hosting configuration from this repository using Firebase CLI:
   `firebase login`
   `firebase use mohsin-ai-hub`
   `firebase deploy --only firestore:rules,firestore:indexes,hosting`

## Security model
- Firestore rules deny all access by default.
- A signed-in user can read/write only under `/users/{their-own-uid}/...`.
- Anonymous authentication is supported; no email/password or Google sign-in is required for the planned guest flow.
- Never put service-account credentials, Admin SDK private keys, or provider API keys in frontend files or GitHub.

## Important status
This is deployment configuration only. Firebase project creation, enabling Anonymous Authentication, database provisioning, and deployment require authorized Firebase account access. No deployment is claimed until Firebase reports success.
