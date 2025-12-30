using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class AppNotification
{
    public int Id { get; set; }

    public int ReceiverId { get; set; }

    public int SenderId { get; set; }

    public int? MeetingId { get; set; }

    public string Title { get; set; } = null!;

    public string Message { get; set; } = null!;

    public string Type { get; set; } = null!;

    public bool? IsRead { get; set; }

    public bool? IsActioned { get; set; }

    public DateTime? CreatedAt { get; set; }

    public virtual Meeting? Meeting { get; set; }

    public virtual User Receiver { get; set; } = null!;

    public virtual User Sender { get; set; } = null!;
}
