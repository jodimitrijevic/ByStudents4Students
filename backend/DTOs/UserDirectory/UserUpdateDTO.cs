namespace backend.DTOs.UserDirectory
{
    public class UserUpdateDTO
    {
        public string FirstName { get; set; } = null!;
        public string LastName { get; set; } = null!;
        public int StudyProgramId { get; set; }
        public string StudyLevel { get; set; } = null!;
        public int StudyYear { get; set; }
        public string Gender { get; set; } = null!;
        public List<int> InterestIds { get; set; } = new();
        public string? ProfileImage { get; set; }
        public string Status { get; set; }
    }
}