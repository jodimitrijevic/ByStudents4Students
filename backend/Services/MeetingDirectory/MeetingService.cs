using backend.Models;
using backend.DTOs;
using backend.Repository.MeetingDirectory;
using AutoMapper;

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

        public async Task<Meeting> CreateMeetingAsync(MeetingCreateUpdateDto meetingDto)
        {
            var meeting = _mapper.Map<Meeting>(meetingDto);

            return await _repository.CreateAsync(meeting);
        }

        public async Task<Meeting?> UpdateMeetingAsync(int id, MeetingCreateUpdateDto meetingDto)
        {
            var meetingToUpdate = _mapper.Map<Meeting>(meetingDto);
            meetingToUpdate.Id = id; //DTO ne sadrzi ID pa moramo rucno da ga postavimo.

            return await _repository.UpdateAsync(meetingToUpdate);
        }

        public async Task<bool> DeleteMeetingAsync(int id)
            => await _repository.DeleteAsync(id);
    }
}