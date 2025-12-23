using backend.Models;

public class UserRating
{
    public int Id { get; set; }
    public int RatedUserId { get; set; }
    public int RaterUserId { get; set; }
    public int MeetingId { get; set; }

    public int CommunicationQuality { get; set; } 
    public int AccuracyAndReliability { get; set; } 
    public int TeamWork { get; set; }             

    public DateTime CreatedAt { get; set; }

    public virtual User RatedUser { get; set; } = null!;
    public virtual User RaterUser { get; set; } = null!;
    public virtual Meeting Meeting { get; set; } = null!;
}