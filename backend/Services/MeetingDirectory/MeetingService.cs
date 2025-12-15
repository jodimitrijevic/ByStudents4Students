using AutoMapper;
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

        public async Task<List<Meeting>> GetAllMeetingsAsync()
            => await _repository.GetAllAsync();

        public async Task<Meeting?> GetMeetingByIdAsync(int id)
            => await _repository.GetByIdAsync(id);

        public async Task<Meeting> CreateMeetingAsync(MeetingCreateDto meetingDto)
        {
            if (meetingDto.TimeFrom >= meetingDto.TimeTo)
            if (meetingDto.TimeFrom >= meetingDto.TimeTo)
                throw new ArgumentException("Vreme nije validno");

            if (meetingDto.GroupType == "1-na-1")
                meetingDto.ParticipantCount = 2;

            var meeting = _mapper.Map<Meeting>(meetingDto);

            return await _repository.CreateAsync(meeting);
        }
        
        public async Task<Meeting?> UpdateMeetingAsync(int id, MeetingCreateDto meetingDto)
        {
            var meetingToUpdate = _mapper.Map<Meeting>(meetingDto);
            meetingToUpdate.Id = id; //DTO ne sadrzi ID pa moramo rucno da ga postavimo.

            return await _repository.UpdateAsync(meetingToUpdate);
        }

        public async Task<bool> DeleteMeetingAsync(int id)
            => await _repository.DeleteAsync(id);
    }
}