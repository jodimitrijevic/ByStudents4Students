using backend.Models;
using Microsoft.EntityFrameworkCore;
using backend.DTOs.UserDirectory;

namespace backend.Repository.UserDirectory
{
    public class UserRepository : IUserRepository
    {
        private readonly AppDbContext _context;

        public UserRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<List<User>> GetAllAsync()
        {
            return await _context.Users
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.University)
                .Include(u => u.Interests)
                .Include(u => u.StudyProgram)
                .ToListAsync();
        }

        public async Task<User?> GetByIdAsync(int id)
        {
            return await _context.Users
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.University)
                .Include(u => u.Interests)
                .Include(u => u.StudyProgram)
                .FirstOrDefaultAsync(u => u.Id == id);
        }

        public async Task<User> AddAsync(User user)
        {
            _context.Users.Add(user);
            await _context.SaveChangesAsync();
            return user;
        }

        public async Task<User> UpdateAsync(User user)
        {
            _context.Users.Update(user);
            await _context.SaveChangesAsync();
            return user;
        }

        public async Task<bool> DeleteAsync(int id)
        {
            var user = await _context.Users.FindAsync(id);
            if (user == null) return false;

            _context.Users.Remove(user);
            await _context.SaveChangesAsync();
            return true;
        }

        public async Task<List<User>> GetRecommendedCandidatesAsync(int currentUserId)
        {
            var current = await _context.Users
                .Include(u => u.Interests)
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.StudyProgram)
                .FirstOrDefaultAsync(u => u.Id == currentUserId);

            if (current == null)
                return new List<User>();

            var currentInterestIds = current.Interests
                .Select(i => i.Id)
                .ToList();

            return await _context.Users
                .Where(u => u.Id != currentUserId && u.Activated)
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.StudyProgram)
                .Include(u => u.Interests)
                .Where(u =>
                    u.Faculty.CityId == current.Faculty.CityId ||
                    u.FacultyId == current.FacultyId ||
                    u.StudyProgramId == current.StudyProgramId ||
                    u.Interests.Any(i => currentInterestIds.Contains(i.Id))
                )
                .ToListAsync();
        }

        public async Task<List<User>> GetFilteredRecommendedUsersAsync(int currentUserId, RecommendedUserFilterDto filters)
        {
            var query = _context.Users
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.University)
                .Include(u => u.StudyProgram)
                .Include(u => u.Interests)
                .Where(u => u.Id != currentUserId && u.Activated)
                .AsQueryable();

            var current = await _context.Users
                .Include(u => u.Interests)
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.StudyProgram)
                .FirstOrDefaultAsync(u => u.Id == currentUserId);

            if (current == null)
                return new List<User>();

            var currentInterestIds = current.Interests
                .Select(i => i.Id)
                .ToList();

            query = query.Where(u =>
                u.Faculty.CityId == current.Faculty.CityId ||
                u.FacultyId == current.FacultyId ||
                u.StudyProgramId == current.StudyProgramId ||
                u.Interests.Any(i => currentInterestIds.Contains(i.Id))
            );


            if (filters.CityId.HasValue)
                query = query.Where(u => u.Faculty.CityId == filters.CityId);

            if (filters.UniversityId.HasValue)
                query = query.Where(u => u.UniversityId == filters.UniversityId);

            if (filters.FacultyId.HasValue)
                query = query.Where(u => u.FacultyId == filters.FacultyId);

            if (filters.StudyProgramId.HasValue)
                query = query.Where(u => u.StudyProgramId == filters.StudyProgramId);

            if (!string.IsNullOrEmpty(filters.Gender))
                query = query.Where(u => u.Gender == filters.Gender);

            if (!string.IsNullOrEmpty(filters.StudyLevel))
                query = query.Where(u => u.StudyProgram.StudyLevel == filters.StudyLevel);

            if (filters.StudyYear.HasValue)
                query = query.Where(u => u.StudyYear == filters.StudyYear);

            if (filters.ActivityTypeInterestIds != null && filters.ActivityTypeInterestIds.Any())
            {
                query = query.Where(u =>
                    u.Interests.Any(i =>
                        filters.ActivityTypeInterestIds.Contains(i.Id)
                        && i.InterestCategoryId == 2
                    )
                );
            }

            if (filters.SubjectId.HasValue)
            {
                query = query.Where(u =>
                    u.StudyProgram.Subjects.Any(s =>
                        s.Id == filters.SubjectId.Value &&
                        s.StudyYear == u.StudyYear
                    )
                );
            }

            return await query.ToListAsync();
        }


        //public async Task<List<User>> GetBlockedUsersAsync(int blockerId)
        //{
        //    var blockedUserIds = await _context.BlockedUsers
        //        .Where(b => b.BlockerUserId == blockerId)
        //        .Select(b => b.BlockedUserId)
        //        .ToListAsync();

        //    return await _context.Users
        //        .Where(u => blockedUserIds.Contains(u.Id))
        //        .Include(u => u.Faculty)
        //            .ThenInclude(f => f.City)
        //        .Include(u => u.University)
        //        .Include(u => u.Interests)
        //        .Include(u => u.StudyProgram)
        //        .ToListAsync();
        //}

        //public async Task BlockUserAsync(int blockerId, int blockedId)
        //{
        //    var exists = await _context.BlockedUsers
        //        .AnyAsync(b =>
        //            b.BlockerUserId == blockerId &&
        //            b.BlockedUserId == blockedId);

        //    if (!exists)
        //    {
        //        _context.BlockedUsers.Add(new BlockedUser
        //        {
        //            BlockerUserId = blockerId,
        //            BlockedUserId = blockedId
        //        });

        //        await _context.SaveChangesAsync();
        //    }
        //}

        //public async Task UnblockUserAsync(int blockerId, int blockedId)
        //{
        //    var blockEntry = await _context.BlockedUsers
        //        .FirstOrDefaultAsync(b =>
        //            b.BlockerUserId == blockerId &&
        //            b.BlockedUserId == blockedId);

        //    if (blockEntry != null)
        //    {
        //        _context.BlockedUsers.Remove(blockEntry);
        //        await _context.SaveChangesAsync();
        //    }
        //}
    }
}
