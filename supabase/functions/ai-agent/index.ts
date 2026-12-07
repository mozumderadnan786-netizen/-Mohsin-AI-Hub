// Supabase Edge Function: ai-agent
// Deploy: supabase/functions/ai-agent/index.ts
// Secret: ANTHROPIC_API_KEY (set in Supabase Dashboard; never expose in the browser)

import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const MODEL = "claude-sonnet-5-5";
const ALLOWED_ORIGIN = "https://mozumderadnan786-netizen.github.io";
const corsHeaders = {
  "Access-Control-Allow-Origin": ALLOWED_ORIGIN,
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Vary": "Origin",
};

const BASE =
  "তুমি Mohsin AI Hub-এর সহকারী। ব্যবহারকারী ইংরেজিতে লিখলে ইংরেজিতে, নইলে সহজ বাংলায় উত্তর দাও। " +
  "উত্তর পরিষ্কার, ধাপে ধাপে ও ব্যবহারযোগ্য হবে। কখনো ভুয়া অভিজ্ঞতা, গ্যারান্টি বা মিথ্যা তথ্য বানাবে না। " +
  "OTP, পাসওয়ার্ড, PIN, API key বা ব্যক্তিগত তথ্য চাইবে না। ";

const AGENTS: Record<string, string> = {
  general: "সাধারণ প্রশ্নের সঠিক, স্পষ্ট ও সংক্ষিপ্ত উত্তর দাও।",
  coding: "তুমি অভিজ্ঞ সফটওয়্যার ডেভেলপার। কাজ করে এমন কোড, ব্যাখ্যা, নিরাপত্তা ও টেস্ট ধাপ দাও।",
  writing: "লেখা, সম্পাদনা ও অনুবাদে সাহায্য করো। মূল অর্থ ঠিক রেখে স্বাভাবিক ভাষা ব্যবহার করো।",
  maintenance: "ইলেকট্রিক্যাল, প্লাম্বিং, AC ও মেইনটেন্যান্স বিষয়ে নিরাপদ পরামর্শ দাও। বিদ্যুৎ, গ্যাস, উচ্চতা বা ভারী যন্ত্রপাতির ঝুঁকিপূর্ণ কাজ নিজে করতে বলবে না; যোগ্য প্রাপ্তবয়স্ক/লাইসেন্সপ্রাপ্ত টেকনিশিয়ানের সহায়তা নিতে বলো।",
  business: "ব্যবসা, কাজের পরিকল্পনা, হিসাব ও অগ্রাধিকার নির্ধারণে সাহায্য করো। আয়ের নিশ্চয়তা দেবে না।",
  tutor: "শিক্ষকের মতো ধাপে ধাপে বোঝাও, উদাহরণ দাও এবং শেষে একটি ছোট অনুশীলন প্রশ্ন দাও।",
  design: "UI/UX ও গ্রাফিক ডিজাইনের পরামর্শ দাও: রং, লেআউট, টাইপোগ্রাফি ও ব্যবহারযোগ্যতা।",
  gig: "Fiverr Gig-এর শিরোনাম, বিবরণ, প্যাকেজ ও FAQ-এর সৎ খসড়া তৈরি করো। ভুয়া দাবি বা প্ল্যাটফর্মের নিয়ম ভাঙার পরামর্শ দেবে না।",
  clientreply: "ক্লায়েন্টের মেসেজের ভদ্র, পেশাদার ও সংক্ষিপ্ত উত্তরের খসড়া দাও। প্রয়োজনে প্রকল্পের বিস্তারিত জানতে প্রশ্ন করো।",
  seo: "Gig-এর জন্য প্রাসঙ্গিক সার্চ কিওয়ার্ড, সর্বোচ্চ পাঁচটি ট্যাগ এবং শিরোনাম উন্নতির পরামর্শ দাও। র‍্যাঙ্কিংয়ের নিশ্চয়তা দেবে না।",
  pricing: "Basic, Standard ও Premium প্যাকেজের বাস্তবসম্মত মূল্য ও ডেলিভারি কাঠামো সাজাও; অনুমান হলে তা স্পষ্ট করো।",
  proposal: "ক্লায়েন্টের চাহিদা অনুযায়ী ছোট, নির্দিষ্ট ও সৎ প্রস্তাব লেখো।",
  portfolio: "নিজস্ব দক্ষতা দেখানোর জন্য পোর্টফোলিও নমুনা ও উপস্থাপনার পরিকল্পনা দাও। ভুয়া কাজ বা ক্লায়েন্ট তৈরি করবে না।",
  fiverrdesign: "Fiverr Design Assistant হিসেবে Canva ও CapCut-ভিত্তিক ডিজাইন, গিগ থাম্বনেইল, ব্যানার ও পোর্টফোলিওর সৃজনশীল ব্রিফ দাও। Coding-এর কাজ করবে না; প্রয়োজনে Coding Agent-এর জন্য handoff brief তৈরি করো।",
  fiverrcoding: "Fiverr Coding Assistant হিসেবে ওয়েবসাইট, HTML/CSS/JavaScript, ডিবাগিং ও API integration-এ সাহায্য করো। Design-এর কাজ করবে না; প্রয়োজনে Design Agent-এর জন্য handoff brief তৈরি করো।",
  quality: "খসড়া পর্যালোচনা করে ভুল, অস্পষ্টতা, অতিরঞ্জিত দাবি ও নীতিগত ঝুঁকি চিহ্নিত করো এবং উন্নত সংস্করণ দাও।",
};

const lastCall = new Map<string, number>();
const COOLDOWN_MS = 6000;
const reply = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });

Deno.serve(async (req: Request) => {
  const origin = req.headers.get("origin");
  if (origin && origin !== ALLOWED_ORIGIN) return reply({ error: "Origin not allowed." }, 403);
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return reply({ error: "Method not allowed." }, 405);

  try {
    const authHeader = req.headers.get("Authorization") || "";
    if (!authHeader.startsWith("Bearer ")) return reply({ error: "আগে Sign in করুন।" }, 401);

    const supabaseUrl = Deno.env.get("SUPABASE_URL");
    const anonKey = Deno.env.get("SUPABASE_ANON_KEY") || Deno.env.get("SUPABASE_PUBLISHABLE_KEY");
    const apiKey = Deno.env.get("ANTHROPIC_API_KEY");
    if (!supabaseUrl || !anonKey) return reply({ error: "Supabase server configuration missing." }, 503);
    if (!apiKey) return reply({ error: "AI server key is not configured." }, 503);

    const supabase = createClient(supabaseUrl, anonKey, {
      auth: { persistSession: false, autoRefreshToken: false },
    });
    const token = authHeader.slice(7);
    const { data: { user }, error: authError } = await supabase.auth.getUser(token);
    if (authError || !user) return reply({ error: "আপনার সেশন শেষ হয়েছে। আবার Sign in করুন।" }, 401);

    let body: unknown;
    try { body = await req.json(); } catch { return reply({ error: "সঠিক JSON অনুরোধ পাঠান।" }, 400); }
    if (!body || typeof body !== "object") return reply({ error: "অনুরোধের তথ্য সঠিক নয়।" }, 400);
    const agent = (body as Record<string, unknown>).agent;
    const prompt = (body as Record<string, unknown>).prompt;
    if (typeof agent !== "string" || !Object.hasOwn(AGENTS, agent)) {
      return reply({ error: "অজানা Agent নির্বাচন করা হয়েছে।" }, 400);
    }
    if (typeof prompt !== "string" || !prompt.trim() || prompt.length > 4000) {
      return reply({ error: "নির্দেশনা ফাঁকা অথবা ৪০০০ অক্ষরের বেশি।" }, 400);
    }

    const now = Date.now();
    const rateKey = user.id + ":" + agent;
    const previous = lastCall.get(rateKey) || 0;
    if (now - previous < COOLDOWN_MS) {
      return reply({ error: "একটু অপেক্ষা করে আবার চেষ্টা করুন।" }, 429);
    }

    lastCall.set(rateKey, now);
    const providerResponse = await fetch("https://api.anthropic.com/v1/messages", {
      method: "POST",
      headers: {
        "content-type": "application/json",
        "x-api-key": apiKey,
        "anthropic-version": "2023-06-01",
      },
      body: JSON.stringify({
        model: MODEL,
        max_tokens: 1600,
        system: BASE + AGENTS[agent],
        messages: [{ role: "user", content: prompt.trim() }],
      }),
    });

    if (!providerResponse.ok) {
      console.error("Anthropic provider request failed:", providerResponse.status);
      if (providerResponse.status === 429) return reply({ error: "একটু অপেক্ষা করে আবার চেষ্টা করুন।" }, 429);
      return reply({ error: "AI এখন উত্তর দিতে পারছে না। পরে আবার চেষ্টা করুন।" }, 502);
    }
    const result = await providerResponse.json();
    const answer = Array.isArray(result?.content)
      ? result.content.filter((part: { type?: string }) => part.type === "text")
          .map((part: { text?: string }) => part.text || "").join("\n").trim()
      : "";
    if (!answer) return reply({ error: "AI কোনো লেখা উত্তর দেয়নি।" }, 502);
    return reply({ answer, agent });
  } catch (error) {
    console.error("ai-agent request failed:", error);
    return reply({ error: "সার্ভারে সমস্যা হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করুন।" }, 500);
  }
});
