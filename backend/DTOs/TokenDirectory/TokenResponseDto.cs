namespace backend.DTOs.TokenDirectory
{
    public class TokenResponseDto
    {
        public required string AccessToken { get; set; }
        public required string RefreshToken { get; set; }
        public required int UserId { get; set; }
    }
}
