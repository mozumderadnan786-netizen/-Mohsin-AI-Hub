# Fiverr AI Agents backend

This folder contains the server-side Supabase Edge Function for the Design and Coding assistants.

## Security model
- Deploy with JWT verification enabled (`verify_jwt = true`).
- Store the Gemini API key only as the Supabase Edge Function secret `GEMINI_API_KEY`.
- Never put the Gemini key in `index.html`, browser JavaScript, Figma, GitHub, or a chat message.
- The browser must send a signed-in user's Supabase access token in the Authorization header.
- The function accepts only `design` or `coding` mode and limits prompts to 12,000 characters.
- It does not log prompt contents or access Fiverr accounts, messages, orders, or payments.

## Deployment is not complete yet
The currently connected Supabase projects were reported as INACTIVE. Do not restore either project without checking potential billing and getting the user's confirmation.

After choosing and restoring an existing project:
1. Set the secret in Supabase Dashboard > Edge Functions > Secrets:
   - Name: `GEMINI_API_KEY`
   - Value: the Gemini API key (enter it directly in Supabase; never send it in chat).
2. Deploy `supabase/functions/fiverr-ai/index.ts` as an Edge Function named `fiverr-ai`.
3. Keep JWT verification enabled.
4. Configure the web app with the project URL and publishable key, and implement Supabase Auth before calling the function.
5. Test both modes with non-sensitive sample prompts and review provider usage/billing.

The function alone is not a complete application integration. Client-side Auth, endpoint configuration, and usage controls still need to be completed.
