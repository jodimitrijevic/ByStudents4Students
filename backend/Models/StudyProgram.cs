using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class StudyProgram
{
    public int Id { get; set; }

    public string Name { get; set; } = null!;

    public string StudyLevel { get; set; } = null!;

    public int FacultyId { get; set; }

    public int Duration { get; set; }

    public virtual Faculty Faculty { get; set; } = null!;

    public virtual ICollection<Subject> Subjects { get; set; } = new List<Subject>();

    public virtual ICollection<User> Users { get; set; } = new List<User>();
}
