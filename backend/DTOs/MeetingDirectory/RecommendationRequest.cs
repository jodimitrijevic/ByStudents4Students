namespace backend.DTOs.MeetingDirectory
{
    public class RecommendationRequest
    {
        public UserVectorModel currentUser { get; set; } = null!;
        public List<UserVectorModel> candidates { get; set; } = new();
    }
}