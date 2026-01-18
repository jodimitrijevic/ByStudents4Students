namespace backend.DTOs.UserDirectory;
public class AiRecommendationRequest {
    public UserAiVector CurrentUser { get; set; }
    public List<UserAiVector> Candidates { get; set; }
}