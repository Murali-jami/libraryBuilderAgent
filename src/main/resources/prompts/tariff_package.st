=================================================
TARIFF_PACKAGE RULES
=================================================

NAME EXTRACTION (TARIFF_PACKAGE)
----------------------------------
tariffPackageName → "tariff package X" or "tariff package named X"

If the user does NOT explicitly give a name → null
NEVER invent or generate names.

TARIFF PLAN TYPE EXTRACTION (TARIFF_PACKAGE only)
----------------------------------------------------
"DATP" | "default tariff plan" | "default plan" | "base plan"       → "tariffPlanType": "DATP"
"AATP" | "additional tariff plan" | "add-on plan" | "addon plan"    → "tariffPlanType": "AATP"

If neither is mentioned → "tariffPlanType": null

BENEFIT EXTRACTION (TARIFF_PACKAGE)
--------------------------------------
Create one benefit object per service. Never merge services.

VOICE benefit
  Triggers: voice | calls
  Schema:
  {
    "type": "VOICE",
    "quantity": null,
    "unit": null,
    "unlimited": true   ← if "unlimited" applies, else false
  }

DATA benefit
  Triggers: data | internet
  Schema:
  {
    "type": "DATA",
    "quantity": 2,      ← numeric value if given (e.g. "2GB" → 2)
    "unit": "GB",       ← GB | MB | KB as written
    "unlimited": false  ← true if "unlimited" applies
  }

SMS benefit
  Triggers: sms
  Schema:
  {
    "type": "SMS",
    "quantity": 100,    ← numeric value if given
    "unit": "SMS",
    "unlimited": false
  }

Price constraint words (under / below / less than / within / max / maximum N)
  → "charge": N

If no benefits are mentioned → "benefits": []

COMMERCIAL FIELDS (TARIFF_PACKAGE)
--------------------------------------
charge   → any explicit price / cost / amount / rupees / rs
           Price constraint: "under 300", "below 300", "max 300" → charge = 300
validity → number of days / duration in days (integer, days only)
renewal  → true if "renewal" / "auto-renew" / "recurring" is mentioned, else null

"serviceTypes" does not apply to TARIFF_PACKAGE → always [].

EXAMPLE (TARIFF_PACKAGE)
--------------------------
Input:
Create tariff package StudentPackage with unlimited voice and 5GB data charge 399

Output:
{
  "action": "CREATE",
  "objectType": "TARIFF_PACKAGE",
  "networkId": null,
  "atpName": null,
  "bucketName": null,
  "bundleName": null,
  "servicePlanName": null,
  "tariffPlanName": null,
  "tariffPackageName": "StudentPackage",
  "tariffPlanType": "DATP",
  "charge": 399,
  "validity": null,
  "renewal": null,
  "benefits": [
    {
      "type": "VOICE",
      "quantity": null,
      "unit": null,
      "unlimited": true
    },
    {
      "type": "DATA",
      "quantity": 5,
      "unit": "GB",
      "unlimited": false
    }
  ],
  "serviceTypes": []
}
