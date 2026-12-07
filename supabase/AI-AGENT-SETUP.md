# Mohsin AI Hub — AI Agent Setup

## এই আপডেটে কী আছে
- Main AI Agent-এর ৭টি এবং Fiverr Assistant-এর ৯টি — মোট ১৬টি Agent একই `ai-agent` Edge Function ব্যবহার করে।
- উভয় অংশ একই Supabase Auth session ব্যবহার করে।
- Browser-এ কোনো Anthropic API key রাখা হয় না।
- Private Vault, PDF Reader, Photo Album, Google Drive Backup, Income Manager, Management Center, Online Store ও Bangladesh Services-এর বিদ্যমান কোড অক্ষত রাখা হয়েছে।

## 1. Supabase Edge Function
1. Supabase Dashboard খুলুন → Edge Functions।
2. `ai-agent` নামে Function তৈরি করুন।
3. Repository-র `supabase/functions/ai-agent/index.ts` ফাইলের সম্পূর্ণ কোড বসান।
4. Deploy করার সময় JWT verification চালু রাখুন। Function নিজেও user token যাচাই করে।

## 2. Server Secret
Supabase Dashboard → Edge Functions → Secrets-এ:
- Name: `ANTHROPIC_API_KEY`
- Value: আপনার Anthropic API key

এই key কখনো GitHub, index.html, browser code, chat বা অন্য কাউকে দেবেন না। এটি শুধু Supabase Secret-এ লিখবেন।

## 3. Auth URL
Supabase → Authentication → URL Configuration:
- Site URL: `https://mozumderadnan786-netizen.github.io/-Mohsin-AI-Hub/`
- Redirect URLs-এ একই URL যোগ করুন।

Google Sign-in ব্যবহার করলে Authentication → Providers → Google-এ Provider configure করতে হবে।

## 4. GitHub Pages
এই আপডেটের ফাইলগুলো Repository-র root-এ রাখুন:
- `index.html`
- `logo-96.jpg` (এটাই header logo, favicon ও app icon)
- `manifest.webmanifest`
- `sw.js`

## 5. Live refresh
Commit হওয়ার পর GitHub Pages deploy শেষ হতে ১–৩ মিনিট অপেক্ষা করুন। Android Chrome-এ সাইটটি reload করুন। পুরোনো cache থাকলে Site settings থেকে cached data clear করে আবার খুলুন।

## গুরুত্বপূর্ণ
Repository-তে কোড রাখা মানেই Edge Function deploy হওয়া নয়। Supabase project সক্রিয় থাকা, Auth provider ঠিক থাকা, Secret সেট থাকা এবং Function deploy হওয়া আবশ্যক। কোনো Supabase project restore বা billing পরিবর্তন এই আপডেটে করা হয়নি।
