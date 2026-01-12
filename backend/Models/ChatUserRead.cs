using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class ChatUserRead
{
    public int Id { get; set; }

    public int UserId { get; set; }

    public int MeetingId { get; set; }

    public int LastReadMessageId { get; set; }

    public DateTime LastReadAt { get; set; }

    public virtual Chat LastReadMessage { get; set; } = null!;

    public virtual Meeting Meeting { get; set; } = null!;

    public virtual User User { get; set; } = null!;
}
