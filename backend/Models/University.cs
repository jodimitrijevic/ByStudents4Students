using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class University
{
    public int Id { get; set; }

    public string Name { get; set; } = null!;

    public virtual ICollection<Faculty> Faculties { get; set; } = new List<Faculty>();

    public virtual ICollection<User> Users { get; set; } = new List<User>();
}
