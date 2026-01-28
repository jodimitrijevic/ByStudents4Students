namespace backend.DTOs.TokenDirectory
{
    public class TokenResponseDto
    {
        public string? AccessToken { get; set; }
        public string? RefreshToken { get; set; }
        public int? UserId { get; set; }
        public String Status { get; set; }
    }
}
