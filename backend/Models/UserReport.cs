using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class UserReport
{
    public int Id { get; set; }

    public int ReporterUserId { get; set; }

    public int ReportedUserId { get; set; }

    public string? Reason { get; set; }

    public string? Description { get; set; }

    public DateTime? CreatedAt { get; set; }

    public virtual User ReportedUser { get; set; } = null!;

    public virtual User ReporterUser { get; set; } = null!;
}
