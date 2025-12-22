using Microsoft.EntityFrameworkCore;

namespace backend.Models
{
    public partial class AppDbContext : DbContext
    {
        public AppDbContext()
        {
        }

        public AppDbContext(DbContextOptions<AppDbContext> options)
            : base(options)
        {
        }
        public DbSet<User> Users { get; set; } = null!;
        public DbSet<Faculty> Faculties { get; set; } = null!;
        public DbSet<University> Universities { get; set; } = null!;
        public DbSet<City> Cities { get; set; } = null!;
        public DbSet<Interest> Interests { get; set; } = null!;
        public DbSet<InterestCategory> InterestCategories { get; set; } = null!;
        public DbSet<StudyProgram> StudyPrograms { get; set; } = null!;
        public DbSet<Subject> Subjects { get; set; } = null!;
        public DbSet<Meeting> Meetings { get; set; } = null!;
        public DbSet<Chat> Chats { get; set; } = null!;
        public DbSet<Domain> Domains { get; set; } = null!;
        public DbSet<BlockedUser> BlockedUsers { get; set; } = null!;
        public DbSet<MeetingParticipant> MeetingParticipants { get; set; } = null!;

        protected override void OnConfiguring(DbContextOptionsBuilder optionsBuilder)
        {
            if (!optionsBuilder.IsConfigured)
            {
                optionsBuilder.UseNpgsql(
                    "Host=localhost;Port=5432;Database=ByStudents4Students;Username=postgres;Password=password"
                );
            }
        }

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            modelBuilder.Entity<City>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("City");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");
            });

            modelBuilder.Entity<University>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("University");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");
            });

            modelBuilder.Entity<Faculty>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("Faculty");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");

                entity.Property(e => e.CityId).HasColumnName("CityID");
                entity.Property(e => e.UniversityId).HasColumnName("UniversityID");

                entity.HasOne(d => d.City)
                    .WithMany(p => p.Faculties)
                    .HasForeignKey(d => d.CityId);

                entity.HasOne(d => d.University)
                    .WithMany(p => p.Faculties)
                    .HasForeignKey(d => d.UniversityId);
            });

            modelBuilder.Entity<StudyProgram>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("StudyProgram");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");

                entity.Property(e => e.FacultyId).HasColumnName("FacultyID");

                entity.HasOne(d => d.Faculty)
                    .WithMany(p => p.StudyPrograms)
                    .HasForeignKey(d => d.FacultyId);
            });

            modelBuilder.Entity<Subject>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("Subject");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");

                entity.Property(e => e.StudyProgramId).HasColumnName("StudyProgramID");

                entity.HasOne(d => d.StudyProgram)
                    .WithMany(p => p.Subjects)
                    .HasForeignKey(d => d.StudyProgramId);
            });

            modelBuilder.Entity<InterestCategory>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("InterestCategory");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");

                entity.Property(e => e.Name).HasMaxLength(255);
            });

            modelBuilder.Entity<Interest>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("Interest");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");

                entity.Property(e => e.InterestCategoryId).HasColumnName("InterestCategoryID");

                entity.HasOne(d => d.InterestCategory)
                    .WithMany(p => p.Interests)
                    .HasForeignKey(d => d.InterestCategoryId);
            });

            modelBuilder.Entity<User>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("User");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");

                entity.Property(e => e.Email).HasMaxLength(255);
                entity.Property(e => e.FirstName).HasMaxLength(255);
                entity.Property(e => e.LastName).HasMaxLength(255);
                entity.Property(e => e.PasswordHash).HasMaxLength(255);
                entity.Property(e => e.ProfileImage).HasMaxLength(500);
                entity.Property(e => e.Activated).HasDefaultValue(false);

                entity.Property(e => e.FacultyId).HasColumnName("FacultyID");
                entity.Property(e => e.UniversityId).HasColumnName("UniversityID");
                entity.Property(e => e.StudyProgramId).HasColumnName("StudyProgramID");

                entity.HasOne(d => d.Faculty)
                    .WithMany(p => p.Users)
                    .HasForeignKey(d => d.FacultyId);

                entity.HasOne(d => d.University)
                    .WithMany(p => p.Users)
                    .HasForeignKey(d => d.UniversityId);

                entity.HasOne(d => d.StudyProgram)
                    .WithMany(p => p.Users)
                    .HasForeignKey(d => d.StudyProgramId);

                entity.HasMany(d => d.Interests)
                    .WithMany(p => p.Users)
                    .UsingEntity<Dictionary<string, object>>(
                        "UserInterest",
                        r => r.HasOne<Interest>().WithMany().HasForeignKey("InterestID"),
                        l => l.HasOne<User>().WithMany().HasForeignKey("UserID"),
                        j =>
                        {
                            j.HasKey("UserID", "InterestID");
                            j.ToTable("UserInterest");
                        });
            });

            modelBuilder.Entity<BlockedUser>()
                .HasKey(b => new { b.BlockerUserId, b.BlockedUserId });

            modelBuilder.Entity<Meeting>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("Meeting");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");

                entity.Property(e => e.UserId).HasColumnName("UserID");
                entity.Property(e => e.SubjectId).HasColumnName("SubjectID");

                entity.HasOne(d => d.User)
                    .WithMany(p => p.OrganizedMeetings)
                    .HasForeignKey(d => d.UserId);

                entity.HasOne(d => d.Subject)
                    .WithMany(p => p.Meetings)
                    .HasForeignKey(d => d.SubjectId)
                    .OnDelete(DeleteBehavior.SetNull);
            });

            modelBuilder.Entity<Chat>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.ToTable("Chat");

                entity.Property(e => e.Id)
                    .UseIdentityAlwaysColumn()
                    .HasColumnName("ID");

                entity.Property(e => e.MeetingId).HasColumnName("MeetingID");
                entity.Property(e => e.UserId).HasColumnName("UserID");

                entity.HasOne(d => d.Meeting)
                    .WithMany(p => p.Chats)
                    .HasForeignKey(d => d.MeetingId);

                entity.HasOne(d => d.User)
                    .WithMany(p => p.Chats)
                    .HasForeignKey(d => d.UserId);
            });

            modelBuilder.Entity<MeetingParticipant>(entity =>
            {
                entity.HasKey(mp => new { mp.MeetingId, mp.UserId });

                entity.ToTable("MeetingParticipant");

                entity.HasOne(mp => mp.Meeting)
                    .WithMany(m => m.Participants)
                    .HasForeignKey(mp => mp.MeetingId);

                entity.HasOne(mp => mp.User)
                    .WithMany(u => u.MeetingParticipants)
                    .HasForeignKey(mp => mp.UserId);
            });

            OnModelCreatingPartial(modelBuilder);
        }

        partial void OnModelCreatingPartial(ModelBuilder modelBuilder);
    }
}