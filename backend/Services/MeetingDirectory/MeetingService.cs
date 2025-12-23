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
        private readonly AppDbContext _context;

        public MeetingService(IMeetingRepository repository, IMapper mapper, AppDbContext context)
        {
            _repository = repository;
            _mapper = mapper;
            _context = context;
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
            Console.WriteLine($"[SERVICE] Creating meeting for userId: {meetingDto.UserId}");

            if (meetingDto.GroupType == "1-na-1")
                meetingDto.ParticipantCount = 2;

            // Map DTO to Meeting entity
            var meeting = _mapper.Map<Meeting>(meetingDto);

            Console.WriteLine($"[SERVICE] Meeting mapped: Title={meeting.Title}, UserId={meeting.UserId}");

            // Pronađi kreatora sastanka
            var creator = await _context.Users.FindAsync(meetingDto.UserId);

            if (creator == null)
            {
                Console.WriteLine($"[SERVICE ERROR] User with ID {meetingDto.UserId} not found!");
                throw new InvalidOperationException($"Korisnik sa ID {meetingDto.UserId} ne postoji.");
            }

            Console.WriteLine($"[SERVICE] Creator found: {creator.FirstName} {creator.LastName}");

            // Dodaj kreatora u UsersNavigation (to će kreirati zapis u MeetingUser tabeli)
            meeting.UsersNavigation = new List<User> { creator };

            Console.WriteLine($"[SERVICE] Added creator to UsersNavigation");

            // Sačuvaj sastanak
            var createdMeeting = await _repository.CreateAsync(meeting);

            Console.WriteLine($"[SERVICE] Meeting created with ID: {createdMeeting.Id}");

            return createdMeeting;
        }

        public async Task<bool> UpdateMeetingAsync(int id, MeetingUpdateDto dto)
        {
            var meeting = await _repository.GetByIdAsync(id);
            if (meeting == null) return false;

            meeting.Title = dto.Title;
            meeting.Gender = dto.Gender;
            meeting.TimeFrom = dto.TimeFrom;
            meeting.TimeTo = dto.TimeTo;
            meeting.Date = dto.Date;
            meeting.GroupType = dto.GroupType;
            meeting.ParticipantCount = dto.ParticipantCount;
            meeting.Type = dto.Type;

            if (dto.IsOnline)
            {
                meeting.Location = "";
            }
            else
            {
                if (string.IsNullOrWhiteSpace(dto.Location))
                    throw new InvalidOperationException("Lokacija je obavezna.");

                meeting.Location = dto.Location.Trim();
            }

            await _repository.UpdateAsync(meeting);
            return true;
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

        public async Task<List<MeetingParticipantDto>> GetParticipantsAsync(int meetingId)
        {
            var users = await _repository.GetParticipantsAsync(meetingId);
            return _mapper.Map<List<MeetingParticipantDto>>(users);
        }

        public async Task<bool> RemoveParticipantAsync(int meetingId, int userId)
        {
            return await _repository.RemoveParticipantAsync(meetingId, userId);
        }
    }
}