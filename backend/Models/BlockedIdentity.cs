using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class BlockedIdentity
{
    public int Id { get; set; }

    public string? Email { get; set; }

    public string? EmailDomain { get; set; }

    public int? UserId { get; set; }

    public string? Reason { get; set; }

    public DateTime? BlockedAt { get; set; }
}
