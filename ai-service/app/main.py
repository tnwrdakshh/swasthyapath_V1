from typing import Optional, List
from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel, Field
import os
import re

app = FastAPI(
    title="SwasthyaPath AI Navigation Assistance Service",
    version="1.0.0",
    description="Constrained navigation, specialty explanation, and query structuring service."
)

AI_SERVICE_API_KEY = os.getenv("AI_SERVICE_API_KEY", "")

FORBIDDEN_DIAGNOSTIC_PATTERNS = [
    r"\byou have\b",
    r"\byou are suffering from\b",
    r"\bdiagnos(e|is)\b",
    r"\bprescribe\b",
    r"\btake\s+\d+\s*mg\b",
    r"\brecommended treatment\b",
]

SPECIALTY_KEYWORDS = {
    "cardiology": ["heart", "cardiac", "chest", "blood pressure", "hypertension", "palpitation"],
    "neurology": ["brain", "nerve", "migraine", "headache", "seizure", "dizziness"],
    "pediatrics": ["child", "baby", "infant", "pediatric", "kid", "vaccination"],
    "orthopedics": ["bone", "joint", "knee", "fracture", "back pain", "spine"],
    "dermatology": ["skin", "rash", "acne", "eczema", "hair", "allergy"],
    "oncology": ["cancer", "tumor", "oncology", "chemotherapy"],
    "general-medicine": ["fever", "cold", "cough", "checkup", "general", "fatigue"],
    "gastroenterology": ["stomach", "digestion", "liver", "acid", "gastric", "abdomen"],
    "pulmonology": ["lung", "breathing", "asthma", "respiratory", "cough"],
    "endocrinology": ["diabetes", "thyroid", "hormone", "sugar"],
    "nephrology": ["kidney", "renal", "dialysis"],
    "psychiatry": ["mental", "anxiety", "depression", "sleep", "stress"],
}


class SearchStructureRequest(BaseModel):
    sanitizedQuery: str = Field(..., max_length=500)
    knownSpecialtySlugs: List[str] = Field(default_factory=list)


class SearchStructureResponse(BaseModel):
    suggestedSpecialtySlug: Optional[str] = None
    suggestedCity: Optional[str] = None
    structuredKeywords: Optional[str] = None
    explanation: str
    disclaimer: str


class SpecialtyExplainRequest(BaseModel):
    specialtyName: str
    specialtyDescription: str


class SpecialtyExplainResponse(BaseModel):
    plainLanguageSummary: str
    commonReasonsToVisit: List[str]
    disclaimer: str


def verify_key(x_ai_api_key: Optional[str]):
    if AI_SERVICE_API_KEY and x_ai_api_key != AI_SERVICE_API_KEY:
        raise HTTPException(status_code=401, detail="Invalid AI service API key")


def contains_forbidden_clinical_claims(text: str) -> bool:
    lowered = text.lower()
    return any(re.search(pattern, lowered) for pattern in FORBIDDEN_DIAGNOSTIC_PATTERNS)


@app.get("/health")
def health():
    return {"status": "UP", "service": "swasthyapath-ai-service"}


@app.post("/v1/assist/structure-search", response_model=SearchStructureResponse)
def structure_search(
    req: SearchStructureRequest,
    x_ai_api_key: Optional[str] = Header(default=None)
):
    verify_key(x_ai_api_key)
    lowered = req.sanitizedQuery.lower()

    matched_slug = None
    for slug, keywords in SPECIALTY_KEYWORDS.items():
        if slug in req.knownSpecialtySlugs or not req.knownSpecialtySlugs:
            if any(kw in lowered for kw in keywords):
                matched_slug = slug
                break

    city = None
    for known_city in ["bengaluru", "bangalore", "mumbai", "delhi", "pune", "chennai", "hyderabad", "kolkata"]:
        if known_city in lowered:
            city = "Bengaluru" if known_city == "bangalore" else known_city.capitalize()
            break

    explanation = (
        f"Structured your navigation request"
        + (f" toward {matched_slug.replace('-', ' ').title()}" if matched_slug else "")
        + (f" in {city}" if city else "")
        + ". Only verified backend provider records are shown below."
    )

    if contains_forbidden_clinical_claims(explanation):
        explanation = "Navigation query structured for provider discovery."

    return SearchStructureResponse(
        suggestedSpecialtySlug=matched_slug,
        suggestedCity=city,
        structuredKeywords=None if matched_slug else req.sanitizedQuery[:80],
        explanation=explanation,
        disclaimer="AI-generated navigation assistance only. Does not constitute medical advice or diagnosis."
    )


@app.post("/v1/assist/explain-specialty", response_model=SpecialtyExplainResponse)
def explain_specialty(
    req: SpecialtyExplainRequest,
    x_ai_api_key: Optional[str] = Header(default=None)
):
    verify_key(x_ai_api_key)
    summary = (
        f"{req.specialtyName} focuses on: {req.specialtyDescription} "
        "Patients typically consult this specialty for evaluation, guidance, and coordinated care."
    )
    return SpecialtyExplainResponse(
        plainLanguageSummary=summary,
        commonReasonsToVisit=[
            f"Routine evaluation related to {req.specialtyName.lower()}",
            "Follow-up consultation or referral from a general physician",
        ],
        disclaimer="AI-generated educational summary. Consult a qualified doctor for medical advice."
    )
