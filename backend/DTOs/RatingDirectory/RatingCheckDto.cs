namespace backend.DTOs.RatingDirectory
{
    public class RatingCheckDto
    {
        public int MeetingId { get; set; }
        public int RatedUserId { get; set; }
        public int RaterUserId { get; set; }
        public bool HasRated { get; set; }
        public RatingCreateDto? ExistingRating { get; set; }
    }
}
