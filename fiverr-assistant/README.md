# Mohsin Fiverr Assistant

A separate seller workspace module under Mohzumderadnan786-netizen/-Mohsin-AI-Hub.

- Supabase email/password and Google OAuth sign-in (Google provider must be enabled in Supabase).
- Private per-user order and gig records protected by RLS.
- Revenue and fee estimates; configure the fee per order.
- AI drafting through the server-side `ai-assistant` Edge Function.
- No Fiverr password storage, no scraping, and no automatic message sending.
- Order import remains manual unless Fiverr provides approved API access.

Live backend project: `huwarpumwimmehsbswak`.
Published URL path after GitHub Pages serves the repository root: `/fiverr-assistant/`.

Before production, set Edge Function secrets `AI_API_KEY` and `AI_MODEL` in Supabase. Optionally set `AI_BASE_URL` and `APP_ORIGIN`. Configure Google OAuth client and Supabase Auth redirect URLs for the final site origin.
