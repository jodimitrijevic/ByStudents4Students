using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class Interest
{
    public int Id { get; set; }

    public string Name { get; set; } = null!;

    public int InterestCategoryId { get; set; }

    public virtual InterestCategory InterestCategory { get; set; } = null!;

    public virtual ICollection<User> Users { get; set; } = new List<User>();
}
