namespace backend.DTOs.UserDirectory
{
    public class UserRegisterDTO
    {
        public int Id { get; set; }
        public string Email { get; set; } = null!;
        public int FacultyId { get; set; }
        public int UniversityId { get; set; }
        //public string? AccessToken { get; set; }
        //public string? RefreshToken { get; set; }
    }
}
