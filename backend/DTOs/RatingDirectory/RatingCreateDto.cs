namespace backend.DTOs.RatingDirectory
{
    public class RatingCreateDto
    {
        public int RatedUserId { get; set; }
        public int RaterUserId { get; set; }
        public int MeetingId { get; set; }

        public int CommunicationQuality { get; set; }  
        public int AccuracyAndReliability { get; set; }
        public int TeamWork { get; set; }              
    }
}
