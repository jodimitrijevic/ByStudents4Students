namespace backend.DTOs.UserDirectory
{
    public class NearbyUserDTO
    {
        public int Id { get; set; }
        public string FirstName { get; set; } = null!;
        public string LastName { get; set; } = null!;
        public string? ProfileImage { get; set; }
        public double Latitude { get; set; }
        public double Longitude { get; set; }
        public double DistanceKm { get; set; }
        public int MatchScore { get; set; }
        public string? FacultyName { get; set; }
        public string? StudyProgramName { get; set; }
    }
}
