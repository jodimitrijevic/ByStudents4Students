namespace backend.DTOs.UserDirectory
{
    public class UserDTO
    {
        public int Id { get; set; }
        public string FirstName { get; set; } = null!;
        public string LastName { get; set; } = null!;
        public string Email { get; set; } = null!;
        public int FacultyId { get; set; }
        public int UniversityId { get; set; }
        public string FacultyName { get; set; } = null!;
        public string UniversityName { get; set; } = null!;
        public string StudyLevel { get; set; } = null!;
        public int StudyYear { get; set; }
        public string Gender { get; set; } = null!;
        public string? ProfileImage { get; set; }
        public int? ReportCount { get; set; }
        public string Rating1 { get; set; } = null!;
        public string Rating2 { get; set; } = null!;
        public string Rating3 { get; set; } = null!;
        public string Status { get; set; } = null!;
        public List<string> InterestNames { get; set; } = new();
        public List<int> InterestIds { get; set; } = new();
    }
}