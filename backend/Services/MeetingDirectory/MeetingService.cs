using backend.Models;
using backend.DTOs;
using backend.Repository.MeetingDirectory;

namespace backend.Services.MeetingDirectory
{
    public class MeetingService : IMeetingService
    {
        private readonly IMeetingRepository _repository;

        public MeetingService(IMeetingRepository repository)
        {
            _repository = repository;
        }

        public async Task<List<Meeting>> GetAllMeetingsAsync()
            => await _repository.GetAllAsync();

        public async Task<Meeting?> GetMeetingByIdAsync(int id)
            => await _repository.GetByIdAsync(id);

        public async Task<Meeting> CreateMeetingAsync(MeetingCreateUpdateDto meetingDto)
        {
            // Mapiranje DTO-a u Entitet
            var meeting = new Meeting
            {
                Title = meetingDto.Title,
                ActivityTypeId = meetingDto.ActivityTypeId,
                Subject = meetingDto.Subject,
                Gender = meetingDto.Gender,
                TimeFrom = meetingDto.TimeFrom,
                TimeTo = meetingDto.TimeTo,
                Date = meetingDto.Date,
                Location = meetingDto.Location,
                ParticipantCount = meetingDto.ParticipantCount,
                Type = meetingDto.Type,
                UserId = meetingDto.UserId
                // Napomena: Id se ne mapira, bice generisan u bazi
            };

            return await _repository.CreateAsync(meeting);
        }

        public async Task<Meeting?> UpdateMeetingAsync(int id, MeetingCreateUpdateDto meetingDto)
        {
            // Mapiranje DTO-a u Entitet
            var meetingToUpdate = new Meeting
            {
                Id = id, // Moramo proslediti ID za ažuriranje
                Title = meetingDto.Title,
                ActivityTypeId = meetingDto.ActivityTypeId,
                Subject = meetingDto.Subject,
                Gender = meetingDto.Gender,
                TimeFrom = meetingDto.TimeFrom,
                TimeTo = meetingDto.TimeTo,
                Date = meetingDto.Date,
                Location = meetingDto.Location,
                ParticipantCount = meetingDto.ParticipantCount,
                Type = meetingDto.Type,
                UserId = meetingDto.UserId
            };

            return await _repository.UpdateAsync(meetingToUpdate);
        }

        public async Task<bool> DeleteMeetingAsync(int id)
            => await _repository.DeleteAsync(id);
    }
}