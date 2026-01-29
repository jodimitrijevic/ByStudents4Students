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
                .Where(u => !u.IsBanned)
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
            var currentUser = await _context.Users
                .Include(u => u.BlockedUsers)
                .Include(u => u.BlockerUsers)
                .FirstOrDefaultAsync(u => u.Id == currentUserId);

            if (currentUser == null) return new List<User>();

            var idsToExclude = currentUser.BlockedUsers.Select(b => b.Id)
                .Concat(currentUser.BlockerUsers.Select(b => b.Id))
                .ToList();
            
            idsToExclude.Add(currentUserId);
            
            return await _context.Users
                .Include(u => u.Interests)
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.StudyProgram)
                .Include(u => u.Meetings)
                .Where(u =>
                    u.Activated && 
                    !u.IsBanned && 
                    !idsToExclude.Contains(u.Id) &&
                    !string.IsNullOrWhiteSpace(u.FirstName) &&
                    !string.IsNullOrWhiteSpace(u.LastName)) 
                .ToListAsync();
        }


        public async Task<List<User>> GetFilteredUsersAsync(int currentUserId, RecommendedUserFilterDto filters)
        {
            var currentUser = await _context.Users
                .Include(u => u.BlockedUsers)
                .Include(u => u.BlockerUsers)
                .FirstOrDefaultAsync(u => u.Id == currentUserId);

            if (currentUser == null)
                return new List<User>();

            var idsToExclude = currentUser.BlockedUsers.Select(b => b.Id)
                .Concat(currentUser.BlockerUsers.Select(b => b.Id))
                .ToList();

            idsToExclude.Add(currentUserId); 

            var query = _context.Users
                .Include(u => u.Faculty).ThenInclude(f => f.City)
                .Include(u => u.University)
                .Include(u => u.StudyProgram)
                .Include(u => u.Interests)
                .Where(u => u.Activated && !u.IsBanned && !idsToExclude.Contains(u.Id))
                .AsQueryable();

            if (filters.CityId.HasValue)
            {
                query = query.Where(u => u.Faculty.CityId == filters.CityId.Value);
            }

            if (filters.UniversityId.HasValue)
            {
                query = query.Where(u => u.UniversityId == filters.UniversityId.Value);
            }

            if (filters.FacultyId.HasValue)
            {
                query = query.Where(u => u.FacultyId == filters.FacultyId.Value);
            }

            if (filters.StudyProgramId.HasValue)
            {
                query = query.Where(u => u.StudyProgramId == filters.StudyProgramId.Value);
            }

            if (!string.IsNullOrWhiteSpace(filters.StudyLevel))
            {
                query = query.Where(u => u.StudyProgram.StudyLevel == filters.StudyLevel);
            }

            if (filters.StudyYear.HasValue)
            {
                query = query.Where(u => u.StudyYear == filters.StudyYear.Value);
            }

            if (!string.IsNullOrWhiteSpace(filters.Gender) && filters.Gender != "Nije bitno")
            {
                query = query.Where(u => u.Gender == filters.Gender);
            }

            if (!string.IsNullOrWhiteSpace(filters.Status))
            {
                var status = filters.Status.Trim();
                query = query.Where(u => u.Status != null && u.Status == status);
            }

            if (filters.ActivityTypeInterestIds != null && filters.ActivityTypeInterestIds.Count > 0)
            {
                Console.WriteLine("Filtering by ActivityTypeInterestIds:");
                Console.WriteLine(string.Join(", ", filters.ActivityTypeInterestIds));

                query = query.Where(u =>
                    u.Interests.Any(i =>
                        filters.ActivityTypeInterestIds.Contains(i.Id)));
            }

            return await query.ToListAsync();
        }

        public async Task<List<User>> GetBlockedUsersAsync(int userId)
        {
            var user = await _context.Users
                .Include(u => u.BlockedUsers.Where(bu => !bu.IsBanned))
                    .ThenInclude(bu => bu.Faculty)
                .Include(u => u.BlockedUsers.Where(bu => !bu.IsBanned))
                    .ThenInclude(bu => bu.University)
                .FirstOrDefaultAsync(u => u.Id == userId);

            return user?.BlockedUsers.ToList() ?? new List<User>();
        }

        public async Task<List<User>> GetBlockerUsersAsync(int userId)
        {
            var user = await _context.Users
                .Include(u => u.BlockerUsers.Where(bu => !bu.IsBanned))
                    .ThenInclude(bu => bu.Faculty)
                .Include(u => u.BlockerUsers.Where(bu => !bu.IsBanned))
                    .ThenInclude(bu => bu.University)
                .FirstOrDefaultAsync(u => u.Id == userId);

            return user?.BlockerUsers.ToList() ?? new List<User>();
        }

        public async Task<List<User>> GetBlockedWithBannedUsersAsync(int userId)
        {
            var user = await _context.Users
                .Include(u => u.BlockedUsers)
                    .ThenInclude(bu => bu.Faculty)
                .Include(u => u.BlockedUsers)
                    .ThenInclude(bu => bu.University)
                .FirstOrDefaultAsync(u => u.Id == userId);

            return user?.BlockedUsers.ToList() ?? new List<User>();
        }

        public async Task<List<User>> GetBlockerWithBannedUsersAsync(int userId)
        {
            var user = await _context.Users
                .Include(u => u.BlockerUsers)
                    .ThenInclude(bu => bu.Faculty)
                .Include(u => u.BlockerUsers)
                    .ThenInclude(bu => bu.University)
                .FirstOrDefaultAsync(u => u.Id == userId);

            return user?.BlockerUsers.ToList() ?? new List<User>();
        }

        public async Task<bool> UnblockUserAsync(int userId, int blockedUserId)
        {
            var user = await _context.Users
                .Include(u => u.BlockedUsers)
                .FirstOrDefaultAsync(u => u.Id == userId);

            if (user == null)
                return false;

            var blockedUser = user.BlockedUsers.FirstOrDefault(u => u.Id == blockedUserId);
            if (blockedUser == null)
                return false;

            user.BlockedUsers.Remove(blockedUser);
            await _context.SaveChangesAsync();

            return true;
        }

        public async Task<bool> BlockUserAsync(int userId, int blockedUserId)
        {
            var user = await _context.Users.Include(u => u.BlockedUsers)
                                           .FirstOrDefaultAsync(u => u.Id == userId);
            var blockedUser = await _context.Users.FindAsync(blockedUserId);

            if (user == null || blockedUser == null)
                return false;

            if (user.BlockedUsers.Any(u => u.Id == blockedUserId))
                return true;

            user.BlockedUsers.Add(blockedUser);

            await _context.SaveChangesAsync();

            return true;
        }
        public async Task<bool> UpdateUserLocationAsync(int userId, double latitude, double longitude)
        {
            var user = await _context.Users.FindAsync(userId);
            if (user == null)
                return false;

            user.Latitude = latitude;
            user.Longitude = longitude;

            await _context.SaveChangesAsync();
            return true;
        }

        public async Task<List<User>> GetUsersInRadiusAsync(
        int currentUserId,
        double latitude,
        double longitude,
        double radiusKm,
        RecommendedUserFilterDto? filters)
        {
            var current = await _context.Users
                .Include(u => u.Interests)
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.StudyProgram)
                .Include(u => u.BlockedUsers)      
                .Include(u => u.BlockerUsers)      
                .FirstOrDefaultAsync(u => u.Id == currentUserId);

            if (current == null)
                return new List<User>();

            var idsToExclude = current.BlockedUsers.Select(b => b.Id)
                .Concat(current.BlockerUsers.Select(b => b.Id))
                .ToList();

            idsToExclude.Add(currentUserId);

            var query = _context.Users
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.University)
                .Include(u => u.StudyProgram)
                .Include(u => u.Interests)
                .Where(u => u.Activated && !u.IsBanned && !idsToExclude.Contains(u.Id))
                .Where(u => u.Latitude != null && u.Longitude != null)
                .AsQueryable();

            if (filters != null)
            {
                var currentInterestIds = current.Interests.Select(i => i.Id).ToList();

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
                            filters.ActivityTypeInterestIds.Contains(i.Id) &&
                            i.InterestCategoryId == 2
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
            }

            return await query.ToListAsync();
        }
        public async Task<List<User>> SearchUsersByNameAsync(int currentUserId,string query, RecommendedUserFilterDto? filters = null)
        {
            var currentUser = await _context.Users
                .Include(u => u.BlockedUsers)
                .Include(u => u.BlockerUsers)
                .FirstOrDefaultAsync(u => u.Id == currentUserId);

            if (currentUser == null)
                return new List<User>();

            var idsToExclude = currentUser.BlockedUsers.Select(b => b.Id)
                .Concat(currentUser.BlockerUsers.Select(b => b.Id))
                .ToList();

            idsToExclude.Add(currentUserId);

            var normalizedQuery = query.Trim().ToLower();

            var queryable = _context.Users
                .Include(u => u.Interests)
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.University)
                .Include(u => u.StudyProgram)
                .Where(u => u.Activated && !u.IsBanned && !idsToExclude.Contains(u.Id))
                .Where(u =>
                    (u.FirstName != null && u.FirstName.ToLower().Contains(normalizedQuery)) ||
                    (u.LastName != null && u.LastName.ToLower().Contains(normalizedQuery)) ||
                    (u.FirstName != null && u.LastName != null &&
                     (u.FirstName + " " + u.LastName).ToLower().Contains(normalizedQuery))
                )
                .AsQueryable();

            if (filters != null)
            {
                if (filters.CityId.HasValue)
                    queryable = queryable.Where(u => u.Faculty.CityId == filters.CityId.Value);

                if (filters.UniversityId.HasValue)
                    queryable = queryable.Where(u => u.UniversityId == filters.UniversityId.Value);

                if (filters.FacultyId.HasValue)
                    queryable = queryable.Where(u => u.FacultyId == filters.FacultyId.Value);

                if (filters.StudyProgramId.HasValue)
                    queryable = queryable.Where(u => u.StudyProgramId == filters.StudyProgramId.Value);

                if (!string.IsNullOrWhiteSpace(filters.StudyLevel))
                    queryable = queryable.Where(u => u.StudyProgram.StudyLevel == filters.StudyLevel);

                if (filters.StudyYear.HasValue)
                    queryable = queryable.Where(u => u.StudyYear == filters.StudyYear.Value);

                if (!string.IsNullOrWhiteSpace(filters.Gender) && filters.Gender != "Nije bitno")
                    queryable = queryable.Where(u => u.Gender == filters.Gender);

                if (!string.IsNullOrWhiteSpace(filters.Status))
                    queryable = queryable.Where(u => u.Status != null && u.Status == filters.Status.Trim());

                if (filters.ActivityTypeInterestIds != null && filters.ActivityTypeInterestIds.Count > 0)
                    queryable = queryable.Where(u =>
                        u.Interests.Any(i => filters.ActivityTypeInterestIds.Contains(i.Id)));
            }

            return await queryable.ToListAsync();
        }

        public async Task<HashSet<int>> GetBlockedUserIdsAsync(int userId)
        {
            var blockedIds = await _context.Users
                .Where(u => u.Id == userId)
                .SelectMany(u => u.BlockedUsers.Select(bu => bu.Id))
                .ToListAsync();

            return blockedIds.ToHashSet();
        }

        public async Task<HashSet<int>> GetBlockerUserIdsAsync(int userId)
        {
            var blockerIds = await _context.Users
                .Where(u => u.Id == userId)
                .SelectMany(u => u.BlockerUsers.Select(bu => bu.Id))
                .ToListAsync();

            return blockerIds.ToHashSet();
        }

        public async Task<bool> CheckIfBlockedAsync(int userId1, int userId2)
        {
            return await _context.Users
                .AnyAsync(u =>
                    (u.Id == userId1 && u.BlockedUsers.Any(bu => bu.Id == userId2)) ||
                    (u.Id == userId2 && u.BlockedUsers.Any(bu => bu.Id == userId1))
                );
        }

        public async Task<bool> IsUserBannedAsync(int userId)
        {
            return await _context.Users
                .Where(u => u.Id == userId)
                .Select(u => u.IsBanned)
                .FirstOrDefaultAsync();
        }
    }
}
