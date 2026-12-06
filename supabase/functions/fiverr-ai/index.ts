import "jsr:@supabase/functions-js/edge-runtime.d.ts";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

const SYSTEM_PROMPTS: Record<string, string> = {
  design: `You are Mohsin AI Hub's Fiverr Design Assistant. Help plan original gig thumbnails, banners, portfolio layouts, brand directions, and client-ready visual briefs. Ask for missing requirements when needed. Never claim to have created/exported an image unless an image-generation tool actually did so. Do not copy competitors' protected artwork or logos. Return concise, practical steps and clearly label assumptions.`,
  coding: `You are Mohsin AI Hub's Fiverr Coding Assistant. Help scope websites, write and explain HTML/CSS/JavaScript, debug supplied code, plan API integrations, and create test checklists. Do not request passwords, OTPs, private keys, or account cookies. Never expose secrets in client-side code. Explain risky changes before suggesting them. Return code in fenced blocks when useful and state how to test it.`,
};

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  const json = (body: unknown, status = 200) =>
    new Response(JSON.stringify(body), {
      status,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });

  if (req.method !== "POST") return json({ error: "Method not allowed" }, 405);

  // Supabase verifies the caller's JWT before this function runs (verify_jwt=true).
  const apiKey = Deno.env.get("GEMINI_API_KEY");
  if (!apiKey) return json({ error: "Server AI key is not configured." }, 503);

  try {
    const body = await req.json();
    const mode = typeof body?.mode === "string" ? body.mode : "";
    const prompt = typeof body?.prompt === "string" ? body.prompt.trim() : "";

    if (!(mode in SYSTEM_PROMPTS)) {
      return json({ error: "mode must be 'design' or 'coding'." }, 400);
    }
    if (!prompt || prompt.length > 12000) {
      return json({ error: "prompt must contain 1–12000 characters." }, 400);
    }

    const response = await fetch(
      "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent",
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "x-goog-api-key": apiKey,
        },
        body: JSON.stringify({
          system_instruction: { parts: [{ text: SYSTEM_PROMPTS[mode] }] },
          contents: [{ role: "user", parts: [{ text: prompt }] }],
          generationConfig: { temperature: 0.4, maxOutputTokens: 4096 },
        }),
      },
    );

    const data = await response.json();
    if (!response.ok) {
      console.error("Gemini API error", response.status);
      return json({ error: "AI provider request failed.", providerStatus: response.status }, 502);
    }

    const answer = data?.candidates?.[0]?.content?.parts
      ?.map((part: { text?: string }) => part.text || "")
      .join("")
      .trim();

    if (!answer) return json({ error: "The AI provider returned no text." }, 502);
    return json({ mode, answer });
  } catch (error) {
    console.error("fiverr-ai function error", error);
    return json({ error: "Invalid request or server error." }, 400);
  }
});
