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
            var activationBaseUrl = config["Frontend:ActivationUrl"];

            var activationLink =
                $"{activationBaseUrl}?token={token}";

            var message = new MimeMessage();
            message.From.Add(
                new MailboxAddress(
                    mailSettings["SenderName"],
                    mailSettings["SenderEmail"]
                )
            );

            message.To.Add(new MailboxAddress(email, email));

            message.Subject = "Aktiviraj svoj Spark nalog";

            var builder = new BodyBuilder
            {
                HtmlBody = $@"
                    <h2>Aktiviraj svoj nalog</h2>
                    <p>Klikni na link ispod da bi nastavio registraciju:</p>
                    <a href=""{activationLink}"">Aktiviraj nalog</a>
                ",
                TextBody = $"Aktiviraj svoj nalog: {activationLink}"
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
