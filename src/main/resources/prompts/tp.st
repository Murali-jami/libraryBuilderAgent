=================================================
TP RULES
=================================================

NAME EXTRACTION (TP)
----------------------
tariffPlanName → "tariff plan X" or "tariff plan named X"

If the user does NOT explicitly give a name → null
NEVER invent or generate names.

SERVICE TYPE EXTRACTION (TP only)
------------------------------------
"serviceTypes" is a flat array of service type codes, populated ONLY when
objectType is "TP". It is unrelated to the "benefits" array (which carries
quantities/units and is used for ATP and TARIFF_PACKAGE, and is always []
for TP).

Recognized service type codes: "VOICE", "SMS", "DATA"
(use the same synonym normalization rules defined earlier — voice/calls →
VOICE, data/internet → DATA, sms/message/text → SMS).

Rules:
  - Add one uppercase code per distinct service mentioned. Never duplicate
    a code that is already present.
  - Do NOT include quantities, units, or the word "unlimited" here — this
    array is codes only, e.g. ["VOICE", "DATA"].
  - If no recognized service is mentioned → [].

COMMERCIAL FIELDS (TP)
-------------------------
charge, validity, benefits and renewal do not apply to TP. Leave them null /
[] unless the user explicitly attaches them to the request anyway (never
invent them).
"tariffPlanType" does not apply to TP → always null.

EXAMPLE 1 (TP)
----------------
Input:
Create tariff plan NightPlan for network 16 with voice, sms and data

Output:
{
  "action": "CREATE",
  "objectType": "TP",
  "networkId": 16,
  "atpName": null,
  "bucketName": null,
  "bundleName": null,
  "servicePlanName": null,
  "tariffPlanName": "NightPlan",
  "tariffPackageName": null,
  "tariffPlanType": null,
  "charge": null,
  "validity": null,
  "renewal": null,
  "benefits": [],
  "serviceTypes": ["VOICE", "SMS", "DATA"]
}

EXAMPLE 2 (TP)
----------------
Input:
Create tariff plan for network 16 with data

Output:
{
  "action": "CREATE",
  "objectType": "TP",
  "networkId": 16,
  "atpName": null,
  "bucketName": null,
  "bundleName": null,
  "servicePlanName": null,
  "tariffPlanName": null,
  "tariffPackageName": null,
  "tariffPlanType": null,
  "charge": null,
  "validity": null,
  "renewal": null,
  "benefits": [],
  "serviceTypes": ["DATA"]
}
