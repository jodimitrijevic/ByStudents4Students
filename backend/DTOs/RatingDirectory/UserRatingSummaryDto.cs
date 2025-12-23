namespace backend.DTOs.RatingDirectory
{
    public class UserRatingSummaryDto
    {
        public int UserId { get; set; }
        public float CommunicationQuality { get; set; }
        public float AccuracyAndReliability { get; set; }
        public float TeamWork { get; set; }
        public int TotalRatings { get; set; }
        public float OverallAverage { get; set; } 
    }
}
