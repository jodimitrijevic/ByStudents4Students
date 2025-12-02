using backend.DTOs.UserDirectory;
using backend.Models;
using backend.Repository.UserDirectory;

namespace backend.Services.UserDirectory
{
    public class UserService : IUserService
    {
        private readonly IUserRepository _repo;

        public UserService(IUserRepository repo)
        {
            _repo = repo;
        }

        public async Task<List<UserDTO>> GetAllAsync()
        {
            var users = await _repo.GetAllAsync();

            return users.Select(u => new UserDTO
            {
                Id = u.Id,
                FirstName = u.FirstName,
                LastName = u.LastName,
                Email = u.Email,
                FacultyName = u.Faculty.Name,
                UniversityName = u.University.Name,
                StudyLevel = u.StudyLevel,
                StudyYear = u.StudyYear,
                Gender = u.Gender,
                ProfileImage = u.ProfileImage,
                ReportCount = u.ReportCount,
                Rating1 = u.Rating1,
                Rating2 = u.Rating2,
                Rating3 = u.Rating3,
                Status = u.Status
            }).ToList();
        }

        public async Task<UserDTO?> GetByIdAsync(int id)
        {
            var u = await _repo.GetByIdAsync(id);
            if (u == null) return null;

            return new UserDTO
            {
                Id = u.Id,
                FirstName = u.FirstName,
                LastName = u.LastName,
                Email = u.Email,
                FacultyName = u.Faculty.Name,
                UniversityName = u.University.Name,
                StudyLevel = u.StudyLevel,
                StudyYear = u.StudyYear,
                Gender = u.Gender,
                ProfileImage = u.ProfileImage,
                ReportCount = u.ReportCount,
                Rating1 = u.Rating1,
                Rating2 = u.Rating2,
                Rating3 = u.Rating3,
                Status = u.Status,
            };
        }

        public async Task<UserDTO> CreateAsync(UserCreateDTO dto)
        {
            var user = new User
            {
                FirstName = dto.FirstName,
                LastName = dto.LastName,
                Email = dto.Email,
                Password = dto.Password,
                UniversityId = dto.UniversityId,
                FacultyId = dto.FacultyId,
                StudyLevel = dto.StudyLevel,
                StudyYear = dto.StudyYear,
                Gender = dto.Gender,
                ProfileImage = dto.ProfileImage,
                Status = "active",
                Rating1 = "0",
                Rating2 = "0",
                Rating3 = "0",
                ReportCount = 0
            };

            var created = await _repo.AddAsync(user);

            return await GetByIdAsync(created.Id) ?? throw new Exception("Create failed");
        }

        public async Task<UserDTO?> UpdateAsync(int id, UserUpdateDTO dto)
        {
            var user = await _repo.GetByIdAsync(id);
            if (user == null) return null;

            user.FirstName = dto.FirstName;
            user.LastName = dto.LastName;
            user.StudyLevel = dto.StudyLevel;
            user.StudyYear = dto.StudyYear;
            user.Gender = dto.Gender;
            user.ProfileImage = dto.ProfileImage;
            user.Status = dto.Status;

            await _repo.UpdateAsync(user);

            return await GetByIdAsync(id);
        }

        public async Task<bool> DeleteAsync(int id)
        {
            return await _repo.DeleteAsync(id);
        }
    }
}