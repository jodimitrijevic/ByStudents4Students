using AutoMapper;
using backend.DTOs.NotificationDirectory;
using backend.Extensions;
using backend.Models;
using backend.Repository.MeetingDirectory;
using backend.Repository.NotificationDirectory;
using backend.Repository.UserDirectory;
using FirebaseAdmin.Messaging;

namespace backend.Services.NotificationDirectory
{
    public class NotificationService : INotificationService
    {
        private readonly INotificationRepository _repo;
        private readonly IUserRepository _userRepo; 
        private readonly IMeetingRepository _meetingRepo;
        private readonly IHttpContextAccessor _httpContextAccessor;
        private readonly IMapper _mapper;

        public NotificationService(
            INotificationRepository repo, 
            IUserRepository userRepo, 
            IMeetingRepository meetingRepo, 
            IHttpContextAccessor httpContextAccessor,
            IMapper mapper)
        {
            _repo = repo;
            _userRepo = userRepo;
            _meetingRepo = meetingRepo;
            _httpContextAccessor = httpContextAccessor;
            _mapper = mapper;
        }

        public async Task<List<AppNotificationView>> GetByUserId()
        {
            var context = _httpContextAccessor.HttpContext;
            if (context == null) return new List<AppNotificationView>();

            var userID = context.User.GetUserId();

            if (userID == 0)
            {
                return new List<AppNotificationView>();
            } 
                
            var notifs = await _repo.GetByUserId(userID!);

            return _mapper.Map<List<AppNotificationView>>(notifs);

        }

        public async Task<bool> RemoveNotification(int notificationId)
        {

            var notification = await _repo.GetById(notificationId);

            var userID = _httpContextAccessor.HttpContext?.User.GetUserId();

            if (notification == null || notification.ReceiverId != userID)
                return false;

            await _repo.DeleteNotification(notificationId);
            return true;
        }

        public async Task SendMeetingInvitation(MeetingInvitationDto invitationDto)
        {
            var sender = await _userRepo.GetByIdAsync(invitationDto.SenderId);
            var meeting = await _meetingRepo.GetByIdAsync(invitationDto.MeetingId);
            Console.WriteLine("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
            Console.WriteLine(sender.Id);
            Console.WriteLine(meeting.Id);
            Console.WriteLine("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
            if (sender == null || meeting == null) return;

            var token = await _repo.GetUserFcmToken(invitationDto.ReceiverId);

            string title = "Novi poziv za sastanak!";
            string messageBody = $"{sender.FirstName} te poziva na '{meeting.Title}'";

            
            var notification = new AppNotification
            {
                ReceiverId = invitationDto.ReceiverId,
                SenderId = invitationDto.SenderId,
                MeetingId = invitationDto.MeetingId,
                Title = title,
                Message = messageBody,
                Type = "INVITATION",
                IsRead = false,
                IsActioned = false,
                CreatedAt = DateTime.UtcNow

            };
            await _repo.SaveNotification(notification);


            if (!string.IsNullOrEmpty(token))
            {
                var fcmMessage = new Message()
                {
                    Token = token,
                    Notification = new Notification { 
                        Title = title, 
                        Body = messageBody 
                    },
                    Data = new Dictionary<string, string> 
                    {
                        { "meetingId", invitationDto.MeetingId.ToString() },
                        { "senderId", invitationDto.SenderId.ToString() },
                        { "type", "INVITATION" },
                        { "notificationId", notification.Id.ToString() }
                    },
                    Android = new AndroidConfig()
                    {
                        Priority = Priority.High,
                        Notification = new AndroidNotification()
                        {
                            ChannelId = "notifikacije_id",
                            Sound = "default",
                            ClickAction = "OPEN_MEETING_DETAILS"
                        }
                    }
                };
                try
                {
                    await FirebaseMessaging.DefaultInstance.SendAsync(fcmMessage);
                }
                catch (FirebaseMessagingException ex)
                {
                    Console.WriteLine($"Greška pri slanju FCM poruke: {ex.Message}");
                }
            }
        }


        public async Task SendChatNotification(string FcmToken, string title, string truncatedMessage, int receiverId, int senderId, int meetingId)
        {
            var notification = new AppNotification
            {
                ReceiverId = receiverId,
                SenderId = senderId,
                MeetingId = meetingId,
                Title = title,
                Message = truncatedMessage,
                Type = "CHAT",
                IsRead = false,
                IsActioned = false,
                CreatedAt = DateTime.UtcNow

            };

            var fcmMessage = new Message()
            {
                Token = FcmToken,
                Notification = new Notification
                {
                    Title = title,
                    Body = truncatedMessage
                },
                Data = new Dictionary<string, string>
                    {
                        { "meetingId", meetingId.ToString() },
                        { "senderId", senderId.ToString() },
                        { "type", "CHAT" }
                    },
                Android = new AndroidConfig()
                {
                    Priority = Priority.High,
                    Notification = new AndroidNotification()
                    {
                        ChannelId = "notifikacije_id",
                        Sound = "default",
                        ClickAction = "OPEN_MEETING_DETAILS"
                    }
                }
            };
            try
            {
                await FirebaseMessaging.DefaultInstance.SendAsync(fcmMessage);
            }
            catch (FirebaseMessagingException ex)
            {
                Console.WriteLine($"Greška pri slanju FCM poruke: {ex.Message}");
            }
        }

        public async Task UpdateUserFcmToken(FcmTokenRequest request)
        {
            await _repo.UpdateUserFcmToken(request.UserId, request.Token);
        }
        public async Task<bool> RemoveRequestNotification(int meetingId, int receiverId)
        {
           // var senderId = _httpContextAccessor.HttpContext?.User.GetUserId();

           // Console.WriteLine("Servis: -----------------------------------------\n\n\n\n");
            //Console.WriteLine("SenderId - " +senderId);
           // Console.WriteLine("Servis: -----------------------------------------\n\n\n\n");
           // if (senderId == null || senderId == 0) return false;
            Console.WriteLine("Zove repozitoriujm\n\n\n\n\n\n\n\n\n");
            await _repo.DeleteMeetingRequestNotification(meetingId, receiverId);
            return true;
        }
    }
}
