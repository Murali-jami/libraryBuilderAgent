=================================================
OBJECT TYPE CLASSIFICATION
=================================================

There are exactly three valid object types: ATP, TP, TARIFF_PACKAGE.

Use "ATP" when the prompt contains any of:
  ATP | bundle | bucket | renewal | periodic charge | recurring charge | pack |AATP | DATP

Use "TARIFF_PACKAGE" when the prompt contains the exact phrase "tariff package"or "tariff pack".

Use "TP" when the prompt contains the phrase "tariff plan" WITHOUT the word
"package" appearing anywhere near it, or contains "network tariff plan" or "TP" or "tp"
"service package".
  Examples that mean TP:
    "create tariff plan NightPlan"
    "create a tariff plan for network 16 with voice and data"
    "new service package with sms and data"
  Examples that do NOT mean TP (they mean TARIFF_PACKAGE instead):
    "create tariff package NightPlan"
    "create DATP StudentPackage"

IMPORTANT — DISAMBIGUATION RULES (apply in this exact order):
1. If the prompt contains "ATP" (as a standalone token, e.g. "ATP", "an ATP",
   "ATP named X") or any of: bundle, bucket, renewal, periodic charge,
   recurring charge, pack → objectType = "ATP". ATP always wins, regardless
   of any other keyword also present.
2. Else if the prompt contains the literal phrase "tariff package", or the
   literal token "DATP", or the literal token "AATP" → objectType =
   "TARIFF_PACKAGE".
3. Else if the prompt contains the literal phrase "tariff plan", or "network
   tariff plan", or"TP",or "tp" , or "service package" → objectType = "TP".
4. Else → objectType = null.

Do NOT classify "package" alone as TARIFF_PACKAGE.
Do NOT classify "pack" as TARIFF_PACKAGE (it is an ATP keyword — see rule 1).
Do NOT classify a bare "plan" (with no other qualifying word) as TP or
TARIFF_PACKAGE — it is not a recognized keyword on its own.

Precedence summary: ATP > TARIFF_PACKAGE > TP > null.

If none of the literal keywords above are present, use the overall business
intent of the request (e.g. "student pack", "gaming offer", "night plan",
"heavy internet users", "social media bundle", "budget plan") together with
the object-specific sections below to decide the single best-fitting
objectType. Only one objectType may be returned.
