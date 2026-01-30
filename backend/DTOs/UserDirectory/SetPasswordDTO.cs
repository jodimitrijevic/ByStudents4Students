namespace backend.DTOs.UserDirectory
{
    public class SetPasswordDTO
    {
        public string ActivationToken { get; set; } = null!;
        public string Password { get; set; } = null!;
    }
}
