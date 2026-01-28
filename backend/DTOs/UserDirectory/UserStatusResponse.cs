namespace backend.DTOs.UserDirectory
{
    public class UserStatusResponse
    {
        public string Status { get; set; }
        public int? UserId { get; set; }
        public int? FacultyId { get; set; }
        public int? UniversityId { get; set; }
    }
}
