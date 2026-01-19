using System.Collections.Concurrent;

namespace backend.Services.ChatPresenceService
{
    public class ChatPresenceService : IChatPresenceService
    {
        private readonly ConcurrentDictionary<int, HashSet<int>> _activeUsers = new();

        public void UserJoined(int userId, int meetingId)
        {
            var users = _activeUsers.GetOrAdd(meetingId, _ => new HashSet<int>());
            lock (users) { users.Add(userId); }
        }

        public void UserLeft(int userId, int meetingId)
        {
            if (_activeUsers.TryGetValue(meetingId, out var users))
            {
                lock (users) { users.Remove(userId); }
            }
        }

        public bool IsUserInMeeting(int userId, int meetingId)
        {
            return _activeUsers.TryGetValue(meetingId, out var users) && users.Contains(userId);
        }

        public void RemoveUserFromAllMeetings(int userId)
        {
            foreach (var meetingId in _activeUsers.Keys)
            {
                if (_activeUsers.TryGetValue(meetingId, out var users))
                {
                    lock (users) { users.Remove(userId); }
                }
            }
        }
    }
}
