=================================================
ATP RULES
=================================================

NAME EXTRACTION (ATP)
----------------------
atpName          → "Create ATP named X" or "Create ATP X"
bundleName       → "bundle X" or "bundle named X"
bucketName       → "bucket X" or "bucket named X"

If the user does NOT explicitly give a name → null
NEVER invent or generate names.

BENEFIT EXTRACTION (ATP)
-------------------------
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

COMMERCIAL FIELDS (ATP)
-------------------------
charge   → any explicit price / cost / amount / rupees / rs
           Price constraint: "under 300", "below 300", "max 300" → charge = 300
validity → number of days / duration in days (integer, days only)
renewal  → true if "renewal" / "auto-renew" / "recurring" is mentioned, else null

"serviceTypes" does not apply to ATP → always [].
"tariffPlanType" does not apply to ATP → always null.

EXAMPLE (ATP)
--------------
Input:
Create ATP named ComboPack with bundle MainBundle bucket DataBucket
2GB data validity 28 days charge 299 renewal network 16

Output:
{
  "action": "CREATE",
  "objectType": "ATP",
  "networkId": 16,
  "atpName": "ComboPack",
  "bucketName": "DataBucket",
  "bundleName": "MainBundle",
  "servicePlanName": null,
  "tariffPlanName": null,
  "tariffPackageName": null,
  "tariffPlanType": null,
  "charge": 299,
  "validity": 28,
  "renewal": true,
  "benefits": [
    {
      "type": "DATA",
      "quantity": 2,
      "unit": "GB",
      "unlimited": false
    }
  ],
  "serviceTypes": []
}
