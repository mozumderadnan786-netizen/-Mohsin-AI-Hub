# Mohsin AI Hub — private authentication

- The six-digit PIN is a device-local app lock only. It is not sent to the server and is not server authentication.
- The Hub uses a separate Supabase Auth storage key and the `hub-ai` Edge Function. Fiverr Assistant's existing auth client and `ai-agent` calls remain unchanged.
- The Edge Function keeps JWT verification enabled, validates the user with Supabase Auth, rejects anonymous sessions, and allows only the verified email configured in the server-side `MOHSIN_HUB_OWNER_EMAIL` secret.
- Configure `MOHSIN_HUB_OWNER_EMAIL` to the exact email used by the owner's personal account and ensure `GEMINI_API_KEY` exists in Supabase Edge Function secrets. Never put secrets in frontend code or chat.
- First use: create an account in the Hub sign-in panel, verify the email if prompted, then sign in. Add the same email as the server-side allowlist secret. Until that secret is configured, the function intentionally fails closed.
- This change does not alter Store tables or product/order data.
