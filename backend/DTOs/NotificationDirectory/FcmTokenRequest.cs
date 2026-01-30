namespace backend.DTOs.NotificationDirectory
{
    public class FcmTokenRequest
    {
        public int UserId { get; set; }
        public string Token { get; set; }
    }
}
