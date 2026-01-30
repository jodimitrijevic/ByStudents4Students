namespace backend.DTOs.StudyProgramDirectory
{
    public class StudyProgramDTO
    {
        public int Id { get; set; }
        public string Name { get; set; } = null!;
        public string StudyLevel { get; set; } = null!;
        public int FacultyId { get; set; }
        public int Duration { get; set; }
    }
}
