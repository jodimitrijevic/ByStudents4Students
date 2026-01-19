namespace backend.DTOs.ChatDirectory
{
    public class ChatDtos
    {
        public class SendMessageDto
        {
            public int MeetingID { get; set; }
            public string Text { get; set; } = string.Empty;
        }

        
        public class ChatMessageDto
        {
            public int ID { get; set; }
            public int MeetingID { get; set; }
            public int UserID { get; set; }
            public string SenderName { get; set; } = string.Empty;
            public string SenderImage { get; set; } = string.Empty;
            public string Text { get; set; } = string.Empty;
            public DateTime Timestamp { get; set; }
        }

        
        public class ChatListItemDto
        {
            public int MeetingID { get; set; }
            public string MeetingTitle { get; set; } = string.Empty;
            public string GroupType { get; set; } = string.Empty; // "OneOnOne" ili "Group"
            public string? ChatImage { get; set; } // URL slike ili null za default
            public string LastMessage { get; set; } = string.Empty;
            public DateTime? LastMessageTime { get; set; }
            public int UnreadCount { get; set; }
            public int ParticipantCount { get; set; }
            public int? LastReadMessageID { get; set; }
            public bool IsMeetingEnded { get; set; }
        }

        
        public class MarkAsReadDto
        {
            public int MeetingID { get; set; }
            public int LastReadMessageID { get; set; }
        }

        public class ChatDetailsDto
        {
            public int MeetingID { get; set; }
            public string MeetingTitle { get; set; } = string.Empty;
            public string GroupType { get; set; } = string.Empty;
            public List<ChatParticipantDto> Participants { get; set; } = new();
            public List<ChatMessageDto> Messages { get; set; } = new();
            public bool IsMeetingEnded { get; set; } = false;
        }

       
        public class PaginatedMessagesDto
        {
            public List<ChatMessageDto> Messages { get; set; } = new();
            public int CurrentPage { get; set; }
            public int PageSize { get; set; }
            public int TotalMessages { get; set; }
            public bool HasMoreMessages { get; set; }
        }

        
        public class ChatParticipantDto
        {
            public int UserID { get; set; }
            public string FirstName { get; set; } = string.Empty;
            public string LastName { get; set; } = string.Empty;
            public string? ProfileImage { get; set; }
            public bool IsCreator { get; set; }
        }

        
        public class LeaveChatDto
        {
            public int MeetingID { get; set; }
        }
    }
}
