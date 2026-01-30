using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class Domain
{
    public int Id { get; set; }

    public string Name { get; set; } = null!;

    public int FacultyId { get; set; }

    public virtual Faculty Faculty { get; set; } = null!;
}
