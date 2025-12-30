using AutoMapper;
using backend.DTOs.NotificationDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class NotificationProfile : Profile
    {
        public NotificationProfile()
        {
            CreateMap<AppNotification, AppNotificationView>();
        }
    }
}
