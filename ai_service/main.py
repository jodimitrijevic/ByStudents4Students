from fastapi import FastAPI
from pydantic import BaseModel
from typing import List
import numpy as np
from sklearn.metrics.pairwise import cosine_similarity

app = FastAPI()

class UserVectorModel(BaseModel):
    userId: int 
    vector: List[float]

class RecommendationRequest(BaseModel):
    currentUser: UserVectorModel
    candidates: List[UserVectorModel]

@app.post("/recommend")
async def recommend(request: RecommendationRequest):
    if not request.candidates:
        return []

    current_vec = np.array(request.currentUser.vector).reshape(1, -1)
    
    candidate_vecs = np.array([c.vector for c in request.candidates])
    candidate_ids = [c.userId for c in request.candidates]

    similarities = cosine_similarity(current_vec, candidate_vecs)[0]

    results = []
    for i, score in enumerate(similarities):
        results.append({
            "userId": candidate_ids[i], 
            "matchScore": round(float(score) * 100, 2)
        })

    return sorted(results, key=lambda x: x["matchScore"], reverse=True)