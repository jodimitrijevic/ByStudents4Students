using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class User
{
    public int Id { get; set; }

    public string FirstName { get; set; } = null!;

    public string LastName { get; set; } = null!;

    public string Email { get; set; } = null!;

    public string Password { get; set; } = null!;

    public int UniversityId { get; set; }

    public int FacultyId { get; set; }

    public string StudyLevel { get; set; } = null!;

    public int StudyYear { get; set; }

    public string Gender { get; set; } = null!;

    public string? ProfileImage { get; set; }

    public int? ReportCount { get; set; }

    public string Rating1 { get; set; } = null!;

    public string Rating2 { get; set; } = null!;

    public string Rating3 { get; set; } = null!;

    public string Status { get; set; } = null!;

    public string? RefreshToken { get; set; }

    public DateTime? RefreshTokenExpiryTime { get; set; }

    public virtual ICollection<Chat> Chats { get; set; } = new List<Chat>();

    public virtual Faculty Faculty { get; set; } = null!;

    public virtual ICollection<Meeting> Meetings { get; set; } = new List<Meeting>();

    public virtual University University { get; set; } = null!;

    public virtual ICollection<Interest> Interests { get; set; } = new List<Interest>();

    public virtual ICollection<Meeting> Meetings1 { get; set; } = new List<Meeting>();

    public virtual ICollection<Meeting> MeetingsNavigation { get; set; } = new List<Meeting>();
}
