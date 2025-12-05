using MailKit.Net.Smtp;
using MailKit.Security;
using MimeKit;

namespace backend.Services.EmailDirectory
{
    public class EmailService(IConfiguration config) : IEmailService
    {
        public async Task SendActivationEmailAsync(string email, string token)
        {
            var mailSettings = config.GetSection("MailSettings");
            var activationLink =
                $"https://frontend-app.com/activate?email={email}&token={token}";

            var message = new MimeMessage();
            message.From.Add(
                new MailboxAddress(
                    mailSettings["SenderName"],
                    mailSettings["SenderEmail"]
                )
            );

            message.To.Add(new MailboxAddress(email, email));

            message.Subject = "Activate your Spark account";

            var builder = new BodyBuilder
            {
                HtmlBody = $@"
                    <h2>Activate your account</h2>
                    <p>Click the link below to continue registration:</p>
                    <a href=""{activationLink}"">Activate Account</a>
                ",
                TextBody = $"Activate your account: {activationLink}"
            };

            message.Body = builder.ToMessageBody();

            using var client = new SmtpClient();
            await client.ConnectAsync(
                mailSettings["Host"],
                int.Parse(mailSettings["Port"]!),
                SecureSocketOptions.StartTls
            );

            await client.AuthenticateAsync(
                mailSettings["Username"],
                mailSettings["Password"]
            );

            await client.SendAsync(message);
            await client.DisconnectAsync(true);
        }
    }
}
