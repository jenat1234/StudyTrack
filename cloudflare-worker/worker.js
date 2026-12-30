/**
 * StudyTrack AI Routine Scanner - Cloudflare Worker (Free Tier)
 *
 * Setup (2 minutes, no coding needed):
 * 1. Go to https://dash.cloudflare.com -> Workers & Pages -> Create -> Create Worker.
 * 2. Paste this entire file into worker.js and click "Deploy".
 * 3. Go to Worker Settings -> Variables and Secrets -> Add Secret:
 *      Name: GEMINI_API_KEY
 *      Value: Your free Google AI Studio key (https://aistudio.google.com/apikey)
 * 4. Copy your Worker URL (e.g. https://studytrack-ai.yourname.workers.dev)
 *    and paste it into StudyTrack -> Settings -> AI Routine Scanner -> Backend URL.
 */

const MODEL_NAME = "gemini-3.8-flash";

const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type",
};

function jsonResponse(body, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      ...CORS_HEADERS,
    },
  });
}

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: CORS_HEADERS });
    }

    if (request.method !== "POST") {
      return jsonResponse({ error: "Method not allowed. Use POST." }, 405);
    }

    const apiKey = (env.GEMINI_API_KEY || "").trim();
    if (!apiKey) {
      return jsonResponse(
        { error: "Server missing GEMINI_API_KEY secret in Cloudflare Worker." },
        500
      );
    }

    let payload;
    try {
      payload = await request.json();
    } catch {
      return jsonResponse({ error: "Invalid JSON body." }, 400);
    }

    const mimeType = (payload.mimeType || "image/jpeg").trim();
    const base64Data = (payload.base64Data || "").trim();
    if (!base64Data) {
      return jsonResponse({ error: "base64Data is required." }, 400);
    }

    const prompt = [
      "Extract all exams from this exam routine (image or PDF, may be in English or Bengali).",
      'Return ONLY a valid JSON array. Each object must have:',
      '- "name": string (short clear subject/exam name)',
      '- "date": string in exact ISO format "YYYY-MM-DD"',
      '- "hour": integer 0-23 (exam start hour; if no time is listed, use 8)',
      '- "minute": integer 0-59 (exam start minute; if no time is listed, use 0)',
      '- "notes": string (time range or short note like "10:00 AM - 1:00 PM", or empty string)',
      "If no exams are found, return [].",
    ].join("\n");

    const geminiUrl = `https://generativelanguage.googleapis.com/v1beta/models/${MODEL_NAME}:generateContent?key=${encodeURIComponent(apiKey)}`;

    try {
      const geminiRes = await fetch(geminiUrl, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          contents: [
            {
              parts: [
                { text: prompt },
                { inlineData: { mimeType, data: base64Data } },
              ],
            },
          ],
          generationConfig: {
            temperature: 0.1,
            responseMimeType: "application/json",
          },
        }),
      });

      const data = await geminiRes.json();
      if (!geminiRes.ok) {
        const msg =
          (data && data.error && data.error.message) ||
          `Gemini API error (${geminiRes.status})`;
        return jsonResponse({ error: msg }, geminiRes.status);
      }

      const rawText =
        data?.candidates?.[0]?.content?.parts?.[0]?.text?.trim() || "";
      if (!rawText) {
        return jsonResponse({ exams: [] }, 200);
      }

      const cleaned = rawText
        .replace(/^```json\s*/i, "")
        .replace(/^```\s*/i, "")
        .replace(/\s*```$/, "")
        .trim();

      let exams = [];
      try {
        const parsed = JSON.parse(cleaned);
        if (Array.isArray(parsed)) exams = parsed;
      } catch {
        return jsonResponse(
          { error: "AI returned unreadable JSON format." },
          502
        );
      }

      return jsonResponse({ exams }, 200);
    } catch (err) {
      return jsonResponse(
        { error: err?.message || "Failed to contact Gemini API." },
        502
      );
    }
  },
};
