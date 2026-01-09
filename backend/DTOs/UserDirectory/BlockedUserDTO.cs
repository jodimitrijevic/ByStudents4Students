namespace backend.DTOs.UserDirectory
{
    public class BlockedUserDTO
    {
        public int Id { get; set; }
        public string? FirstName { get; set; }
        public string? LastName { get; set; }
        public string? FacultyName { get; set; }
        public string? UniversityName { get; set; }
        public string? ProfileImage { get; set; }
        public string? Status { get; set; }
    }
}