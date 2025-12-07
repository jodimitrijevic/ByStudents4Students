namespace backend.Services.EmailDirectory
{
    public interface IEmailService
    {
        Task SendActivationEmailAsync(string email, string token);
    }
}
