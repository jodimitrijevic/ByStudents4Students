using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class Subject
{
    public int Id { get; set; }

    public string Name { get; set; } = null!;

    public int StudyProgramId { get; set; }

    public int StudyYear { get; set; }

    public virtual ICollection<Meeting> Meetings { get; set; } = new List<Meeting>();

    public virtual StudyProgram StudyProgram { get; set; } = null!;
}
