namespace backend.DTOs.SubjectDirectory
{
    public class SubjectDTO
    {
        public int Id { get; set; }

        public string Name { get; set; } = null!;

        public int StudyProgramId { get; set; }

        public int StudyYear { get; set; }
    }
}
