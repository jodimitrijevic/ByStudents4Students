﻿using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class User
{
    public int Id { get; set; }

    public string? FirstName { get; set; }

    public string? LastName { get; set; }

    public string Email { get; set; } = null!;

    public string? PasswordHash { get; set; }

    public int? FacultyId { get; set; }

    public int? UniversityId { get; set; }

    public int? StudyProgramId { get; set; }

    public string? StudyLevel { get; set; }

    public int? StudyYear { get; set; }

    public string? Gender { get; set; }

    public string? ProfileImage { get; set; }

    public int? ReportCount { get; set; }

    public float? Rating1 { get; set; } = 0;

    public float? Rating2 { get; set; } = 0;

    public float? Rating3 { get; set; } = 0;
    public int TotalRatings { get; set; } = 0;

    public string? Status { get; set; }

    public bool Activated { get; set; }

    public string? RefreshToken { get; set; }

    public DateTime? RefreshTokenExpiryTime { get; set; }

    public virtual ICollection<Chat> Chats { get; set; } = new List<Chat>();

    public virtual Faculty? Faculty { get; set; }

    public virtual ICollection<Meeting> Meetings { get; set; } = new List<Meeting>();

    public virtual StudyProgram? StudyProgram { get; set; }

    public virtual University? University { get; set; }

    public virtual ICollection<Interest> Interests { get; set; } = new List<Interest>();

    public virtual ICollection<Meeting> Meetings1 { get; set; } = new List<Meeting>();

    public virtual ICollection<Meeting> MeetingsNavigation { get; set; } = new List<Meeting>();
}
