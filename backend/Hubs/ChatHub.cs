using backend.Extensions;
using backend.Services.ChatDirectory;
using backend.Services.ChatPresenceService;
using Microsoft.AspNetCore.SignalR;
using static backend.DTOs.ChatDirectory.ChatDtos;

namespace backend.Hubs
{
    public class ChatHub : Hub
    {
        private readonly IChatService _chatService;
        private readonly ILogger<ChatHub> _logger;
        private readonly IChatPresenceService _presenceService;
        public ChatHub(IChatService chatService, ILogger<ChatHub> logger, IChatPresenceService presenceService)
        {
            _chatService = chatService;
            _logger = logger;
            _presenceService = presenceService;
        }
        public override async Task OnConnectedAsync()
        {
            var userId = Context.User?.GetUserId() ?? 0;

            if (userId == 0)
            {
                await Clients.Caller.SendAsync("Error", "Unauthorized");
                Context.Abort();
                return;
            }

            _logger.LogInformation($"User {userId} connected to ChatHub with ConnectionId: {Context.ConnectionId}");

            var userMeetings = await _chatService.GetUserMeetingsAsync(userId);

            foreach (var meetingId in userMeetings)
            {
                await Groups.AddToGroupAsync(Context.ConnectionId, $"Meeting_{meetingId}");
                _logger.LogInformation($"User {userId} auto-joined group Meeting_{meetingId}");
            }

            await base.OnConnectedAsync();
        }

        public override async Task OnDisconnectedAsync(Exception? exception)
        {
            var userId = Context.User?.GetUserId() ?? 0;
            _presenceService.RemoveUserFromAllMeetings(userId);
            _logger.LogInformation($"User {userId} disconnected from ChatHub");

            await base.OnDisconnectedAsync(exception);
        }

        public async Task SendMessage(SendMessageDto message)
        {
            try
            {
                var userId = Context.User?.GetUserId() ?? 0;

                if (userId == 0)
                {
                    await Clients.Caller.SendAsync("Error", "Unauthorized");
                    return;
                }

                var canWrite = await _chatService.CanUserWriteToMeetingAsync(userId, message.MeetingID);
                if (!canWrite)
                {
                    await Clients.Caller.SendAsync("Error", "You cannot send messages");
                    await Clients.Caller.SendAsync("UpdateChatList");
                    return;
                }

                var chatMessage = await _chatService.SaveMessageAsync(userId, message.MeetingID, message.Text);

                await Clients.Group($"Meeting_{message.MeetingID}")
                    .SendAsync("ReceiveMessage", chatMessage);

                var participants = await _chatService.GetOtherParticipantsAsync(message.MeetingID, userId);
                foreach (var pId in participants)
                {
                    await Clients.User((pId.Id).ToString()).SendAsync("UpdateChatList");

                }
                //await Clients.All.SendAsync("UpdateChatList");
                _logger.LogInformation($"Message sent by user {userId} to meeting {message.MeetingID}");
            }
            catch (UnauthorizedAccessException ex)
            {
                _logger.LogWarning(ex, $"Unauthorized message attempt by user {Context.User?.GetUserId()}");
                await Clients.Caller.SendAsync("Error", ex.Message);
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error sending message");
                await Clients.Caller.SendAsync("Error", "Failed to send message");
            }
        }

        public async Task JoinMeeting(int meetingId)
        {
            try
            {
                var userId = Context.User?.GetUserId() ?? 0;

                if (userId == 0)
                {
                    await Clients.Caller.SendAsync("Error", "Unauthorized");
                    return;
                }

                var isMember = await _chatService.IsUserMeetingMemberAsync(userId, meetingId);
                if (!isMember)
                {
                    await Clients.Caller.SendAsync("Error", "You are not a member of this meeting");
                    return;
                }

                await Groups.AddToGroupAsync(Context.ConnectionId, $"Meeting_{meetingId}");

                _presenceService.UserJoined(userId, meetingId);

                _logger.LogInformation($"User {userId} joined meeting {meetingId}");
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error joining meeting");
                await Clients.Caller.SendAsync("Error", "Failed to join meeting");
            }
        }

        public async Task LeaveMeeting(int meetingId)
        {
            try
            {
                var userId = Context.User?.GetUserId() ?? 0;

                if (userId == 0)
                {
                    await Clients.Caller.SendAsync("Error", "Unauthorized");
                    return;
                }

                await Groups.RemoveFromGroupAsync(Context.ConnectionId, $"Meeting_{meetingId}");

                await _chatService.RemoveUserFromMeetingAsync(userId, meetingId);
                _presenceService.UserLeft(userId, meetingId);

                await Clients.Group($"Meeting_{meetingId}")
                    .SendAsync("UserLeft", new { UserId = userId, MeetingId = meetingId });

                _logger.LogInformation($"User {userId} left meeting {meetingId}");
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error leaving meeting");
                await Clients.Caller.SendAsync("Error", "Failed to leave meeting");
            }
        }

        public async Task LeaveMeetingPresence(int meetingId)
        {
            var userId = Context.User?.GetUserId() ?? 0;
            if (userId == 0) return;

            await Groups.RemoveFromGroupAsync(Context.ConnectionId, $"Meeting_{meetingId}");

            _presenceService.UserLeft(userId, meetingId);

            _logger.LogInformation($"User {userId} is no longer viewing meeting {meetingId}. Notifications enabled.");
        }

        public async Task MarkAsRead(int meetingId, int lastReadMessageId)
        {
            try
            {
                var userId = Context.User?.GetUserId() ?? 0;

                if (userId == 0)
                {
                    await Clients.Caller.SendAsync("Error", "Unauthorized");
                    return;
                }

                var isMember = await _chatService.IsUserMeetingMemberAsync(userId, meetingId);
                if (!isMember)
                {
                    await Clients.Caller.SendAsync("Error", "You are not a member of this meeting");
                    return;
                }

                await _chatService.MarkMessagesAsReadAsync(userId, meetingId, lastReadMessageId);

                await Clients.OthersInGroup($"Meeting_{meetingId}")
                    .SendAsync("MessageRead", new { UserId = userId, MessageId = lastReadMessageId });

                _logger.LogInformation($"User {userId} marked messages as read in meeting {meetingId}");
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error marking messages as read");
                await Clients.Caller.SendAsync("Error", "Failed to mark messages as read");
            }
        }
    }
}
