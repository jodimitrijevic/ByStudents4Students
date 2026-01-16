namespace backend.DTOs.UserDirectory
{
    public class RecommendedUserDto
    {
        public int UserId { get; set; }

        public string FirstName { get; set; } = null!;
        public string LastName { get; set; } = null!;
        public string? ProfileImage { get; set; }

        public string FacultyName { get; set; } = null!;
        public string StudyProgramName { get; set; } = null!;
        public string CityName { get; set; } = null!;

        public double MatchScore { get; set; }
        public string? Status { get; set; }
    }
}
