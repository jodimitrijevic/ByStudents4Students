using System;
using System.Collections.Generic;

namespace backend.Models;

public partial class Meeting
{
    public int Id { get; set; }

    public int UserId { get; set; }
    public int? SubjectId { get; set; }

    public DateTime StartTime { get; set; }
    public DateTime EndTime { get; set; }

    public string Location { get; set; } = null!;
        
    public User User { get; set; } = null!;

    public Subject? Subject { get; set; }
       
    public ICollection<MeetingParticipant> Participants { get; set; } = new List<MeetingParticipant>();

    public ICollection<Chat> Chats { get; set; } = new List<Chat>();
}