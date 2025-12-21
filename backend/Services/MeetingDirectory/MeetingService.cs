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

        public async Task<Meeting> CreateMeetingAsync(MeetingCreateDto meetingDto)
        {

            if (meetingDto.GroupType == "1-na-1")
                meetingDto.ParticipantCount = 2;

            var meeting = _mapper.Map<Meeting>(meetingDto);

            return await _repository.CreateAsync(meeting);
        }


        public async Task<Meeting?> UpdateMeetingAsync(int id, MeetingUpdateDto dto)
        {
            var existingMeeting = await _repository.GetByIdAsync(id);
            if (existingMeeting == null) return null;

            try
            {
                existingMeeting.Title = dto.Title;
                existingMeeting.Gender = dto.Gender;
                existingMeeting.TimeFrom = dto.TimeFrom;
                existingMeeting.TimeTo = dto.TimeTo;
                existingMeeting.Date = dto.Date;

                if (dto.IsOnline)
                {
                    existingMeeting.Location = "";
                }
                else
                {
                    if (string.IsNullOrWhiteSpace(dto.Location))
                        throw new InvalidOperationException("Lokacija je obavezna za uživo sastanke.");

                    existingMeeting.Location = dto.Location.Trim();
                }

                existingMeeting.GroupType = dto.GroupType;
                existingMeeting.ParticipantCount = dto.ParticipantCount;
                existingMeeting.Type = dto.Type;

                await _repository.UpdateAsync(existingMeeting);

                return existingMeeting;
            }
            catch (Exception ex)
            {
                Console.WriteLine($"UpdateMeetingAsync error: {ex.Message}");
                throw; 
            }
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

        public async Task<MeetingViewUpdateDto?> GetMeetingByIdForUpdateAsync(int id)
        {
            var meeting = await _repository.GetByIdAsync(id);
            return _mapper.Map<MeetingViewUpdateDto>(meeting);
        }
    }
}