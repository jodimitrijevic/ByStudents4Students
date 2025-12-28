using FirebaseAdmin.Messaging;
using Microsoft.AspNetCore.Mvc;

namespace backend.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class NotificationController : ControllerBase
    {
        [HttpPost("send-test")]
        public async Task<IActionResult> SendNotification()
        {
            
            var mojToken = "dDohh8yTQmicWuQI67kt25:APA91bHnZWkS1j6K5CdgE2WWAODMP9GNWZWZrcl5agJwLpERxVjx7-UcLhQAH0VlkjDJglQE2DbO17FUZbdgjVz7ReOf-hbEE2QtwpLlNqHqNOPNolT75xQ";

            var message = new Message()
            {
                Token = mojToken,
                Notification = new Notification()
                {
                    Title = "Zdravo!",
                    Body = "Ovo je prva notifikacija sa .NET 8 backenda!"
                },
                
                Android = new AndroidConfig()
                {
                    Priority = Priority.High,
                    Notification = new AndroidNotification()
                    {
                        ChannelId = "notifikacije_id" 
                    }
                }
            };

            try
            {
                string response = await FirebaseMessaging.DefaultInstance.SendAsync(message);
                return Ok(new { Success = true, Response = response });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Success = false, Error = ex.Message });
            }
        }
    }
}
