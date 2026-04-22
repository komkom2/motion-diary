import OpenAI from "openai";
import { onRequest } from "firebase-functions/v2/https";
import * as logger from "firebase-functions/logger";

type MoodSummary = {
  blue: number;
  purple: number;
  pink: number;
  orange: number;
  yellow: number;
};

type WeeklyTrend = {
  week: number;
  moodSummary: MoodSummary;
};

type MonthlyReflectionPayload = {
  month: string;
  moodSummary: MoodSummary;
  weeklyTrend: WeeklyTrend[];
};

type MonthlyReflectionRequest = {
  prompt?: string;
  payload?: MonthlyReflectionPayload;
};

const model = process.env.OPENAI_MODEL || "gpt-4o-mini";
const apiKey = process.env.OPENAI_API_KEY;
const openai = apiKey ? new OpenAI({ apiKey }) : null;

export const generateMonthlyReflection = onRequest(
  { cors: true, region: "asia-northeast1", invoker: "public" },
  async (req, res) => {
    if (req.method !== "POST") {
      res.status(405).json({ error: "Method not allowed" });
      return;
    }

    if (!openai) {
      logger.error("OPENAI_API_KEY is not configured");
      res.status(500).json({ error: "OpenAI is not configured" });
      return;
    }

    const body = req.body as MonthlyReflectionRequest;
    if (!body?.prompt || !body?.payload) {
      res.status(400).json({ error: "prompt and payload are required" });
      return;
    }

    try {
      const completion = await openai.responses.create({
        model,
        input: [
          {
            role: "system",
            content: [
              {
                type: "input_text",
                text:
                  "あなたは日記アプリの月次振り返りアシスタントです。出力は日本語のみ、200文字前後、優しく自然で、感情傾向に触れ、説教っぽくならないようにしてください。"
              }
            ]
          },
          {
            role: "user",
            content: [
              {
                type: "input_text",
                text: `${body.prompt}\n\nJSON:\n${JSON.stringify(body.payload, null, 2)}`
              }
            ]
          }
        ]
      });

      const comment = completion.output_text.trim();
      if (!comment) {
        res.status(502).json({ error: "Empty response from OpenAI" });
        return;
      }

      res.status(200).json({ comment });
    } catch (error) {
      logger.error("generateMonthlyReflection failed", error);
      res.status(500).json({ error: "Failed to generate reflection" });
    }
  }
);
