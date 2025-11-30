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

    public virtual Meeting Meeting { get; set; } = null!;

    public virtual User User { get; set; } = null!;
}
