namespace backend.DTOs.UserDirectory
{
    public class NearbyUsersRequestDTO
    {
        public double Latitude { get; set; }
        public double Longitude { get; set; }
        public double RadiusKm { get; set; } = 2.0;
        public RecommendedUserFilterDto? Filters { get; set; }
    }
}
