using AutoMapper;
using backend.DTOs.UserDirectory;
using backend.Models;
using backend.Repository.UserDirectory;
using Microsoft.EntityFrameworkCore;

namespace backend.Services.UserDirectory
{
    public class UserService : IUserService
    {
        private readonly IUserRepository _repository;
        private readonly IMapper _mapper;
        private readonly AppDbContext _context;

        public UserService(IUserRepository repository, IMapper mapper, AppDbContext context)
        {
            _repository = repository;
            _mapper = mapper;
            _context = context;
        }

        public async Task<List<UserDTO>> GetAllAsync()
        {
            var users = await _repository.GetAllAsync();
            return _mapper.Map<List<UserDTO>>(users);
        }

        public async Task<UserDTO?> GetByIdAsync(int id)
        {
            var user = await _repository.GetByIdAsync(id);
            if (user == null) return null;

            return _mapper.Map<UserDTO>(user);
        }

        public async Task<UserDTO> CreateAsync(UserCreateDTO dto)
        {
            var user = _mapper.Map<User>(dto);
            user.Rating1 = 3;
            user.Rating2 = 3;
            user.Rating3 = 3;

            if (dto.InterestIds.Any())
            {
                user.Interests = await _context.Interests
                    .Where(i => dto.InterestIds.Contains(i.Id))
                    .ToListAsync();
            }

            var created = await _repository.AddAsync(user);

            return _mapper.Map<UserDTO>(created);
        }

        public async Task<UserDTO?> UpdateAsync(int id, UserUpdateDTO dto)
        {
            var user = await _repository.GetByIdAsync(id);
            if (user == null) return null;

            _mapper.Map(dto, user);

            if (dto.InterestIds != null)
            {
                user.Interests.Clear();

                var interests = await _context.Interests
                    .Where(i => dto.InterestIds.Contains(i.Id))
                    .ToListAsync();

                foreach (var interest in interests)
                {
                    user.Interests.Add(interest);
                }
            }

            await _repository.UpdateAsync(user);

            return _mapper.Map<UserDTO>(user);
        }

        public async Task<string?> SaveProfileImageAsync(int userId, IFormFile image)
        {
            var user = await _repository.GetByIdAsync(userId);
            if (user == null)
                return null;

            var uploadsFolder = Path.Combine(Directory.GetCurrentDirectory(), "wwwroot", "uploads", "profile-images");
            if (!Directory.Exists(uploadsFolder))
                Directory.CreateDirectory(uploadsFolder);


            var fileExtension = Path.GetExtension(image.FileName);
            var fileName = $"{Guid.NewGuid()}{fileExtension}";
            var filePath = Path.Combine(uploadsFolder, fileName);

            using (var stream = new FileStream(filePath, FileMode.Create))
            {
                await image.CopyToAsync(stream);
            }

            var imageUrl = $"/uploads/profile-images/{fileName}";

            user.ProfileImage = imageUrl;
            await _repository.UpdateAsync(user);

            return imageUrl;
        }

        public async Task<bool> DeleteAsync(int id)
        {
            return await _repository.DeleteAsync(id);
        }
    }
}