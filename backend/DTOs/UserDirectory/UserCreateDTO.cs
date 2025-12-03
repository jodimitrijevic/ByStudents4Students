namespace backend.DTOs.UserDirectory
{
    public class UserCreateDTO
    {
        public string FirstName { get; set; } = null!;
        public string LastName { get; set; } = null!;
        public string Email { get; set; } = null!;
        public string Password { get; set; } = null!;
        public int UniversityId { get; set; }
        public int FacultyId { get; set; }
        public string StudyLevel { get; set; } = null!;
        public int StudyYear { get; set; }
        public string Gender { get; set; } = null!;
        public string? ProfileImage { get; set; }
        public string Status { get; set; } = null!;
        public List<int> InterestIds { get; set; } = new();
    }
}