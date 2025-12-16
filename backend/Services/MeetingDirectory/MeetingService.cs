using AutoMapper;
using backend.DTOs;
using backend.DTOs.MeetingDirectory;
using backend.Models;
using backend.Repository.MeetingDirectory;
using Microsoft.EntityFrameworkCore;

namespace backend.Services.MeetingDirectory
{
    public class MeetingService : IMeetingService
    {
        private readonly IMeetingRepository _repository;
        private readonly IMapper _mapper;

        public MeetingService(IMeetingRepository repository,IMapper mapper)
        {
            _repository = repository;
            _mapper = mapper;
        }

        public async Task<List<MeetingDetailsDto>> GetAllMeetingsAsync()
        {
            var meetings = await _repository.GetAllAsync();
            return _mapper.Map<List<MeetingDetailsDto>>(meetings);
        }

        public async Task<MeetingDetailsDto?> GetMeetingByIdAsync(int id)
        {
            var meeting = await _repository.GetByIdAsync(id);
            if (meeting == null) return null;

            return _mapper.Map<MeetingDetailsDto>(meeting);
        }
        // public async Task<Meeting> CreateMeetingAsync(MeetingCreateDto meetingDto)

        public async Task<MeetingDetailsDto> CreateMeetingAsync(MeetingCreateDto meetingDto)
        {
            if (meetingDto.TimeFrom >= meetingDto.TimeTo)
                throw new ArgumentException("Vreme nije validno");

            if (meetingDto.GroupType == "1-na-1")
                meetingDto.ParticipantCount = 2;

            var meeting = _mapper.Map<Meeting>(meetingDto);

            var user = await _repository.GetUserByIdAsync(meetingDto.UserId);
            if (user == null)
                throw new Exception("User not found");

            meeting.Users = new List<User> { user };

            var created = await _repository.CreateAsync(meeting);
            return _mapper.Map<MeetingDetailsDto>(created);
        }
        
        // public async Task<Meeting?> UpdateMeetingAsync(int id, MeetingCreateDto meetingDto)


        public async Task<Meeting?> UpdateMeetingAsync(int id, MeetingCreateDto meetingDto)
        {
            var meetingToUpdate = _mapper.Map<Meeting>(meetingDto);
            meetingToUpdate.Id = id;

            return await _repository.UpdateAsync(meetingToUpdate);
        }

        public async Task<bool> DeleteMeetingAsync(int id)
            => await _repository.DeleteAsync(id);
        public async Task<List<MeetingDetailsDto>> GetMeetingHistoryForUserAsync(int userId)
        {
            var meetings = await _repository.GetMeetingHistoryForUserAsync(userId);
            return _mapper.Map<List<MeetingDetailsDto>>(meetings);
        }
        public async Task<List<MeetingDetailsDto>> GetActiveMeetingsForUserAsync(int userId)
        {
            var meetings = await _repository.GetActiveMeetingsForUserAsync(userId);
            return _mapper.Map<List<MeetingDetailsDto>>(meetings);
        }
    }
}