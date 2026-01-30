using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class Chat
{
    public int Id { get; set; }

    public int MeetingId { get; set; }

    public int UserId { get; set; }

    public string Text { get; set; } = null!;

    public DateTime Timestamp { get; set; }

    public bool IsDeleted { get; set; }

    public virtual ICollection<ChatUserRead> ChatUserReads { get; set; } = new List<ChatUserRead>();

    public virtual Meeting Meeting { get; set; } = null!;

    public virtual User User { get; set; } = null!;
}
