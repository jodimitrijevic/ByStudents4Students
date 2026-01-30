using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class Meeting
{
    public int Id { get; set; }

    public string Title { get; set; } = null!;

    public int ActivityTypeId { get; set; }

    public int? SubjectId { get; set; }

    public string Gender { get; set; } = null!;

    public TimeOnly TimeFrom { get; set; }

    public TimeOnly TimeTo { get; set; }

    public DateOnly Date { get; set; }

    public string Location { get; set; } = null!;

    public string GroupType { get; set; } = null!;

    public int ParticipantCount { get; set; }

    public string Type { get; set; } = null!;

    public int UserId { get; set; }

    public virtual ICollection<AppNotification> AppNotifications { get; set; } = new List<AppNotification>();

    public virtual ICollection<ChatUserRead> ChatUserReads { get; set; } = new List<ChatUserRead>();

    public virtual ICollection<Chat> Chats { get; set; } = new List<Chat>();

    public virtual Subject? Subject { get; set; }

    public virtual User User { get; set; } = null!;

    public virtual ICollection<UserRating> UserRatings { get; set; } = new List<UserRating>();

    public virtual ICollection<User> Users { get; set; } = new List<User>();

    public virtual ICollection<User> UsersNavigation { get; set; } = new List<User>();
}
