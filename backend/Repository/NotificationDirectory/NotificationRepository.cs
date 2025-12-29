using backend.DTOs.NotificationDirectory;
using backend.Models;
using FirebaseAdmin.Messaging;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.NotificationDirectory
{
    public class NotificationRepository : INotificationRepository
    {
        private readonly AppDbContext _context;

        public NotificationRepository(AppDbContext context)
        {
            _context = context;
        }
        public async Task DeleteNotification(int notificationId)
        {
            var notification = await _context.AppNotifications.FindAsync(notificationId);
            if (notification != null)
            {
                _context.AppNotifications.Remove(notification);
                await _context.SaveChangesAsync();
            }
        }

        public async Task UpdateUserFcmToken(int userId, string token)
        {
            var user = await _context.Users.FindAsync(userId);
            if (user != null)
            {
                user.FcmToken = token;
                await _context.SaveChangesAsync();
            }
        }

        public async Task<string> GetUserFcmToken(int userId)
        {
            var user = await _context.Users.FindAsync(userId);
            return user?.FcmToken;
        }

        public async Task SaveNotification(AppNotification notification)
        {
            await _context.AppNotifications.AddAsync(notification);
            await _context.SaveChangesAsync();
        }

        public async Task<AppNotification?> GetById(int notificationId)
        {
            return await _context.AppNotifications.FindAsync(notificationId);
        }

        public async Task<List<AppNotification>> GetByUserId(int userId)
        {
            return await _context.AppNotifications
                .Where(n => n.ReceiverId == userId) 
                .OrderByDescending(n => n.CreatedAt) 
                .ToListAsync();
        }
    }
}
