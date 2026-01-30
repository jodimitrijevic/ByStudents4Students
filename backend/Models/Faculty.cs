using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class Faculty
{
    public int Id { get; set; }

    public string Name { get; set; } = null!;

    public int CityId { get; set; }

    public int UniversityId { get; set; }

    public virtual City City { get; set; } = null!;

    public virtual ICollection<Domain> Domains { get; set; } = new List<Domain>();

    public virtual ICollection<StudyProgram> StudyPrograms { get; set; } = new List<StudyProgram>();

    public virtual University University { get; set; } = null!;

    public virtual ICollection<User> Users { get; set; } = new List<User>();
}
