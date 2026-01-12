using AutoMapper;
using backend.DTOs;
using backend.DTOs.ChatDirectory;
using backend.Models;
using backend.Repository.ChatDirectory;
using backend.Repository.ChatUserReadDirectory;
using backend.Repository.MeetingDirectory;
using backend.Repository.UserDirectory;
using backend.Services.NotificationDirectory;
using backend.Services.UserDirectory;
using static backend.DTOs.ChatDirectory.ChatDtos;

namespace backend.Services.ChatDirectory
{
    public class ChatService : IChatService
    {
        private readonly IChatRepository _chatRepository;
        private readonly IChatUserReadRepository _chatUserReadRepository;
        private readonly INotificationService _notificationService;
        private readonly IUserRepository _userRepository;
        private readonly IMeetingRepository _meetingRepository;
        private readonly IMapper _mapper;
        private readonly ILogger<ChatService> _logger;

        public ChatService(IChatRepository chatRepository,
            IMapper mapper,
            IUserRepository userRepository, 
            INotificationService notificationService, 
            IMeetingRepository meetingRepository)
        {
            _chatRepository = chatRepository;
            _mapper = mapper;
            _userRepository = userRepository;
            _meetingRepository = meetingRepository;
            _notificationService = notificationService;
        }

        public async Task<List<ChatReadDto>> GetAllChatsAsync()
        {
            var chats = await _chatRepository.GetAllAsync();
            
            return _mapper.Map<List<ChatReadDto>>(chats);
        }

        public async Task<Chat?> GetChatByIdAsync(int id)
            => await _chatRepository.GetByIdAsync(id);

        public async Task<Chat> CreateChatAsync(ChatCreateDto chatDto)
        {
            var chat = _mapper.Map<Chat>(chatDto);

            return await _chatRepository.CreateAsync(chat);
        }

        public async Task<bool> DeleteChatAsync(int id)
            => await _chatRepository.DeleteAsync(id);

        public async Task<ChatMessageDto> SaveMessageAsync(int userId, int meetingId, string text)
        {
            var user = await _userRepository.GetByIdAsync(userId);
            if (user == null)
                throw new Exception("User not found");

            var chat = new Chat
            {
                MeetingId = meetingId,
                UserId = userId,
                Text = text,
                Timestamp = DateTime.UtcNow,
                IsDeleted = false
            };

            var savedChat = await _chatRepository.CreateAsync(chat);

            await MarkMessagesAsReadAsync(userId, meetingId, savedChat.Id);

            await SendChatNotificationsAsync(meetingId, userId, text);

            return new ChatMessageDto
            {
                ID = savedChat.Id,
                MeetingID = savedChat.MeetingId,
                UserID = savedChat.UserId,
                SenderName = $"{user.FirstName} {user.LastName}",
                SenderImage = user.ProfileImage ?? "",
                Text = savedChat.Text,
                Timestamp = savedChat.Timestamp
            };
        }

        public async Task<PaginatedMessagesDto> GetMeetingMessagesAsync(int meetingId, int userId, int page = 1, int pageSize = 50)
        {
            if (!await IsUserMeetingMemberAsync(userId, meetingId))
                throw new UnauthorizedAccessException("User is not a member of this meeting");

            var totalMessages = await _chatRepository.GetTotalMessageCountAsync(meetingId);
            var messages = await _chatRepository.GetMessagesByMeetingIdAsync(meetingId, page, pageSize);

            var messageDtos = messages
                .OrderBy(m => m.Timestamp)
                .Select(c => new ChatMessageDto
                {
                    ID = c.Id,
                    MeetingID = c.MeetingId,
                    UserID = c.UserId,
                    SenderName = $"{c.User.FirstName} {c.User.LastName}",
                    SenderImage = c.User.ProfileImage ?? "",
                    Text = c.Text,
                    Timestamp = c.Timestamp
                })
                .ToList();

            var skip = (page - 1) * pageSize;

            return new PaginatedMessagesDto
            {
                Messages = messageDtos,
                CurrentPage = page,
                PageSize = pageSize,
                TotalMessages = totalMessages,
                HasMoreMessages = skip + pageSize < totalMessages
            };
        }

        public async Task<List<ChatListItemDto>> GetUserChatsAsync(int userId)
        {
            var userMeetings = await _meetingRepository.GetMeetingsForUserAsync(userId);

            var chatList = new List<ChatListItemDto>();

            foreach (var meeting in userMeetings)
            {
                var lastMessage = await _chatRepository.GetLatestMessageByMeetingIdAsync(meeting.Id);
                var participantCount = meeting.UsersNavigation.Count;
                var isOneOnOne = meeting.GroupType.Equals("1-na-1", StringComparison.OrdinalIgnoreCase);

                string? chatImage = null;
                if (isOneOnOne)
                {
                    var otherUser = meeting.UsersNavigation
                        .FirstOrDefault(mu => mu.Id != userId);
                    chatImage = otherUser?.ProfileImage;
                }

                var unreadCount = await GetUnreadMessageCountAsync(userId, meeting.Id);
                var lastReadMessageId = await GetLastReadMessageIdAsync(userId, meeting.Id);

                chatList.Add(new ChatListItemDto
                {
                    MeetingID = meeting.Id,
                    MeetingTitle = meeting.Title,
                    GroupType = meeting.GroupType,
                    ChatImage = chatImage,
                    LastMessage = lastMessage?.Text ?? "",
                    LastMessageTime = lastMessage?.Timestamp,
                    UnreadCount = unreadCount,
                    ParticipantCount = participantCount,
                    LastReadMessageID = lastReadMessageId
                });
            }

            return chatList.OrderByDescending(c => c.LastMessageTime).ToList();
        }

        public async Task<ChatDetailsDto> GetChatDetailsAsync(int meetingId, int userId)
        {
            if (!await IsUserMeetingMemberAsync(userId, meetingId))
                throw new UnauthorizedAccessException("User is not a member of this meeting");

            var meeting = await _meetingRepository.GetMeetingWithParticipantsAsync(meetingId);

            if (meeting == null)
                throw new Exception("Meeting not found");

            var participants = meeting.UsersNavigation.Select(mu => new ChatParticipantDto
            {
                UserID = mu.Id,
                FirstName = mu.FirstName ?? "",
                LastName = mu.LastName ?? "",
                ProfileImage = mu.ProfileImage,
                IsCreator = mu.Id == meeting.UserId
            }).ToList();

            return new ChatDetailsDto
            {
                MeetingID = meeting.Id,
                MeetingTitle = meeting.Title,
                GroupType = meeting.GroupType,
                Participants = participants,
                Messages = new List<ChatMessageDto>()
            };
        }

        public async Task<bool> IsUserMeetingMemberAsync(int userId, int meetingId)
        {
            return await _meetingRepository.IsUserMeetingMemberAsync(userId, meetingId);
        }

        public async Task<List<int>> GetUserMeetingsAsync(int userId)
        {
            return await _meetingRepository.GetMeetingIdsForUserAsync(userId);
        }

        public async Task RemoveUserFromMeetingAsync(int userId, int meetingId)
        {
            await _meetingRepository.RemoveParticipantAsync(meetingId, userId);

            await _chatUserReadRepository.DeleteByUserAndMeetingAsync(userId, meetingId);
        }

        public async Task<int> GetUnreadMessageCountAsync(int userId, int meetingId)
        {
            var chatUserRead = await _chatUserReadRepository.GetByUserAndMeetingAsync(userId, meetingId);
            return await _chatRepository.GetUnreadCountAsync(meetingId, chatUserRead?.LastReadMessageId);
        }

        public async Task MarkMessagesAsReadAsync(int userId, int meetingId, int lastReadMessageId)
        {
            var chatUserRead = await _chatUserReadRepository.GetByUserAndMeetingAsync(userId, meetingId);

            if (chatUserRead == null)
            {
                chatUserRead = new ChatUserRead
                {
                    UserId = userId,
                    MeetingId = meetingId,
                    LastReadMessageId = lastReadMessageId,
                    LastReadAt = DateTime.UtcNow
                };
                await _chatUserReadRepository.CreateAsync(chatUserRead);
            }
            else
            {
                if (lastReadMessageId > chatUserRead.LastReadMessageId)
                {
                    chatUserRead.LastReadMessageId = lastReadMessageId;
                    chatUserRead.LastReadAt = DateTime.UtcNow;
                    await _chatUserReadRepository.UpdateAsync(chatUserRead);
                }
            }
        }

        public async Task<int?> GetLastReadMessageIdAsync(int userId, int meetingId)
        {
            var chatUserRead = await _chatUserReadRepository.GetByUserAndMeetingAsync(userId, meetingId);
            return chatUserRead?.LastReadMessageId;
        }

        private async Task SendChatNotificationsAsync(int meetingId, int senderId, string messageText)
        {
            try
            {
                var meeting = await _meetingRepository.GetByIdAsync(meetingId);
                if (meeting == null) return;

                var sender = await _userRepository.GetByIdAsync(senderId);
                if (sender == null) return;

                var participants = await _meetingRepository.GetOtherParticipantsAsync(meetingId, senderId);

                var senderName = $"{sender.FirstName} {sender.LastName}";
                var truncatedMessage = messageText.Length > 50
                    ? messageText.Substring(0, 50) + "..."
                    : messageText;

                foreach (var participant in participants)
                {
                    if (!string.IsNullOrEmpty(participant.FcmToken))
                    {
                        await _notificationService.SendChatNotification(
                            participant.FcmToken,
                            $"{senderName} ({meeting.Title})",
                            truncatedMessage,
                            senderId,
                            participant.Id,
                            meetingId
                        );
                    }
                }
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error sending chat notifications");
            }
        }
    }
}