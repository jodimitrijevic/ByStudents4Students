using System;
using System.Collections.Generic;
using Microsoft.EntityFrameworkCore;

namespace backend.Models;

public partial class AppDbContext : DbContext
{
    public AppDbContext()
    {
    }

    public AppDbContext(DbContextOptions<AppDbContext> options)
        : base(options)
    {
    }

    public virtual DbSet<AppNotification> AppNotifications { get; set; }

    public virtual DbSet<BlockedIdentity> BlockedIdentities { get; set; }

    public virtual DbSet<Chat> Chats { get; set; }

    public virtual DbSet<ChatUserRead> ChatUserReads { get; set; }

    public virtual DbSet<City> Cities { get; set; }

    public virtual DbSet<Domain> Domains { get; set; }

    public virtual DbSet<Faculty> Faculties { get; set; }

    public virtual DbSet<Interest> Interests { get; set; }

    public virtual DbSet<InterestCategory> InterestCategories { get; set; }

    public virtual DbSet<Meeting> Meetings { get; set; }

    public virtual DbSet<StudyProgram> StudyPrograms { get; set; }

    public virtual DbSet<Subject> Subjects { get; set; }

    public virtual DbSet<University> Universities { get; set; }

    public virtual DbSet<User> Users { get; set; }

    public virtual DbSet<UserRating> UserRatings { get; set; }

    public virtual DbSet<UserReport> UserReports { get; set; }

//    protected override void OnConfiguring(DbContextOptionsBuilder optionsBuilder)
//#warning To protect potentially sensitive information in your connection string, you should move it out of source code. You can avoid scaffolding the connection string by using the Name= syntax to read it from configuration - see https://go.microsoft.com/fwlink/?linkid=2131148. For more guidance on storing connection strings, see https://go.microsoft.com/fwlink/?LinkId=723263.
//        => optionsBuilder.UseNpgsql("Host=localhost;Port=5432;Database=ByStudents4Students;Username=postgres;Password=password");

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<AppNotification>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("AppNotification_pkey");

            entity.ToTable("AppNotification");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.CreatedAt)
                .HasDefaultValueSql("CURRENT_TIMESTAMP")
                .HasColumnType("timestamp without time zone");
            entity.Property(e => e.IsActioned).HasDefaultValue(false);
            entity.Property(e => e.IsRead).HasDefaultValue(false);
            entity.Property(e => e.MeetingId).HasColumnName("MeetingID");
            entity.Property(e => e.ReceiverId).HasColumnName("ReceiverID");
            entity.Property(e => e.SenderId).HasColumnName("SenderID");
            entity.Property(e => e.Title).HasMaxLength(255);
            entity.Property(e => e.Type).HasMaxLength(50);

            entity.HasOne(d => d.Meeting).WithMany(p => p.AppNotifications)
                .HasForeignKey(d => d.MeetingId)
                .OnDelete(DeleteBehavior.Cascade)
                .HasConstraintName("fk_notification_meeting");

            entity.HasOne(d => d.Receiver).WithMany(p => p.AppNotificationReceivers)
                .HasForeignKey(d => d.ReceiverId)
                .HasConstraintName("fk_notification_receiver");

            entity.HasOne(d => d.Sender).WithMany(p => p.AppNotificationSenders)
                .HasForeignKey(d => d.SenderId)
                .OnDelete(DeleteBehavior.SetNull)
                .HasConstraintName("fk_notification_sender");
        });

        modelBuilder.Entity<BlockedIdentity>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("BlockedIdentity_pkey");

            entity.ToTable("BlockedIdentity");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.BlockedAt)
                .HasDefaultValueSql("CURRENT_TIMESTAMP")
                .HasColumnType("timestamp without time zone");
            entity.Property(e => e.Email).HasMaxLength(255);
            entity.Property(e => e.EmailDomain).HasMaxLength(255);
            entity.Property(e => e.Reason).HasMaxLength(255);
            entity.Property(e => e.UserId).HasColumnName("UserID");
        });

        modelBuilder.Entity<Chat>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("Chat_pkey");

            entity.ToTable("Chat");

            entity.HasIndex(e => new { e.MeetingId, e.Timestamp }, "idx_chat_meeting");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.IsDeleted).HasDefaultValue(false);
            entity.Property(e => e.MeetingId).HasColumnName("MeetingID");
            entity.Property(e => e.Timestamp)
                .HasDefaultValueSql("CURRENT_TIMESTAMP")
                .HasColumnType("timestamp without time zone");
            entity.Property(e => e.UserId).HasColumnName("UserID");

            entity.HasOne(d => d.Meeting).WithMany(p => p.Chats)
                .HasForeignKey(d => d.MeetingId)
                .HasConstraintName("fk_chat_meeting");

            entity.HasOne(d => d.User).WithMany(p => p.Chats)
                .HasForeignKey(d => d.UserId)
                .HasConstraintName("fk_chat_user");
        });

        modelBuilder.Entity<ChatUserRead>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("ChatUserRead_pkey");

            entity.ToTable("ChatUserRead");

            entity.HasIndex(e => e.MeetingId, "idx_chatuserread_meeting");

            entity.HasIndex(e => new { e.UserId, e.MeetingId }, "idx_chatuserread_user_meeting");

            entity.HasIndex(e => new { e.UserId, e.MeetingId }, "uq_chatuserread_user_meeting").IsUnique();

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.LastReadAt)
                .HasDefaultValueSql("CURRENT_TIMESTAMP")
                .HasColumnType("timestamp without time zone");
            entity.Property(e => e.LastReadMessageId).HasColumnName("LastReadMessageID");
            entity.Property(e => e.MeetingId).HasColumnName("MeetingID");
            entity.Property(e => e.UserId).HasColumnName("UserID");

            entity.HasOne(d => d.LastReadMessage).WithMany(p => p.ChatUserReads)
                .HasForeignKey(d => d.LastReadMessageId)
                .HasConstraintName("fk_chatuserread_message");

            entity.HasOne(d => d.Meeting).WithMany(p => p.ChatUserReads)
                .HasForeignKey(d => d.MeetingId)
                .HasConstraintName("fk_chatuserread_meeting");

            entity.HasOne(d => d.User).WithMany(p => p.ChatUserReads)
                .HasForeignKey(d => d.UserId)
                .HasConstraintName("fk_chatuserread_user");
        });

        modelBuilder.Entity<City>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("City_pkey");

            entity.ToTable("City");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
        });

        modelBuilder.Entity<Domain>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("Domain_pkey");

            entity.ToTable("Domain");

            entity.Property(e => e.Id).UseIdentityAlwaysColumn();
            entity.Property(e => e.Name).HasMaxLength(255);

            entity.HasOne(d => d.Faculty).WithMany(p => p.Domains)
                .HasForeignKey(d => d.FacultyId)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_domain_faculty");
        });

        modelBuilder.Entity<Faculty>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("Faculty_pkey");

            entity.ToTable("Faculty");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.CityId).HasColumnName("CityID");
            entity.Property(e => e.UniversityId).HasColumnName("UniversityID");

            entity.HasOne(d => d.City).WithMany(p => p.Faculties)
                .HasForeignKey(d => d.CityId)
                .HasConstraintName("fk_faculty_cityid");

            entity.HasOne(d => d.University).WithMany(p => p.Faculties)
                .HasForeignKey(d => d.UniversityId)
                .HasConstraintName("fk_faculty_universityid");
        });

        modelBuilder.Entity<Interest>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("Interest_pkey");

            entity.ToTable("Interest");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.InterestCategoryId).HasColumnName("InterestCategoryID");
            entity.Property(e => e.Name).HasMaxLength(255);

            entity.HasOne(d => d.InterestCategory).WithMany(p => p.Interests)
                .HasForeignKey(d => d.InterestCategoryId)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("fk_interest_category");
        });

        modelBuilder.Entity<InterestCategory>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("InterestCategory_pkey");

            entity.ToTable("InterestCategory");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.Name).HasMaxLength(255);
        });

        modelBuilder.Entity<Meeting>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("Meeting_pkey");

            entity.ToTable("Meeting");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.ActivityTypeId).HasColumnName("ActivityTypeID");
            entity.Property(e => e.Gender).HasMaxLength(50);
            entity.Property(e => e.GroupType).HasMaxLength(50);
            entity.Property(e => e.Location).HasMaxLength(255);
            entity.Property(e => e.SubjectId).HasColumnName("SubjectID");
            entity.Property(e => e.Title).HasMaxLength(255);
            entity.Property(e => e.Type).HasMaxLength(50);
            entity.Property(e => e.UserId).HasColumnName("UserID");

            entity.HasOne(d => d.Subject).WithMany(p => p.Meetings)
                .HasForeignKey(d => d.SubjectId)
                .OnDelete(DeleteBehavior.SetNull)
                .HasConstraintName("fk_meeting_subject");

            entity.HasOne(d => d.User).WithMany(p => p.Meetings)
                .HasForeignKey(d => d.UserId)
                .HasConstraintName("fk_meeting_user");

            entity.HasMany(d => d.Users).WithMany(p => p.MeetingsNavigation)
                .UsingEntity<Dictionary<string, object>>(
                    "MeetingRequestUser",
                    r => r.HasOne<User>().WithMany()
                        .HasForeignKey("UserId")
                        .HasConstraintName("fk_mru_user"),
                    l => l.HasOne<Meeting>().WithMany()
                        .HasForeignKey("MeetingId")
                        .HasConstraintName("fk_mru_meeting"),
                    j =>
                    {
                        j.HasKey("MeetingId", "UserId").HasName("MeetingRequestUser_pkey");
                        j.ToTable("MeetingRequestUser");
                        j.IndexerProperty<int>("MeetingId").HasColumnName("MeetingID");
                        j.IndexerProperty<int>("UserId").HasColumnName("UserID");
                    });

            entity.HasMany(d => d.UsersNavigation).WithMany(p => p.Meetings1)
                .UsingEntity<Dictionary<string, object>>(
                    "MeetingUser",
                    r => r.HasOne<User>().WithMany()
                        .HasForeignKey("UserId")
                        .HasConstraintName("fk_mu_user"),
                    l => l.HasOne<Meeting>().WithMany()
                        .HasForeignKey("MeetingId")
                        .HasConstraintName("fk_mu_meeting"),
                    j =>
                    {
                        j.HasKey("MeetingId", "UserId").HasName("MeetingUser_pkey");
                        j.ToTable("MeetingUser");
                        j.IndexerProperty<int>("MeetingId").HasColumnName("MeetingID");
                        j.IndexerProperty<int>("UserId").HasColumnName("UserID");
                    });
        });

        modelBuilder.Entity<StudyProgram>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("StudyProgram_pkey");

            entity.ToTable("StudyProgram");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.FacultyId).HasColumnName("FacultyID");

            entity.HasOne(d => d.Faculty).WithMany(p => p.StudyPrograms)
                .HasForeignKey(d => d.FacultyId)
                .HasConstraintName("fk_studyprogram_facultyid");
        });

        modelBuilder.Entity<Subject>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("Subject_pkey");

            entity.ToTable("Subject");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.StudyProgramId).HasColumnName("StudyProgramID");

            entity.HasOne(d => d.StudyProgram).WithMany(p => p.Subjects)
                .HasForeignKey(d => d.StudyProgramId)
                .HasConstraintName("fk_subject_studyprogramid");
        });

        modelBuilder.Entity<University>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("University_pkey");

            entity.ToTable("University");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
        });

        modelBuilder.Entity<User>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("User_pkey");

            entity.ToTable("User");

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.Activated).HasDefaultValue(false);
            entity.Property(e => e.Email).HasMaxLength(255);
            entity.Property(e => e.FacultyId).HasColumnName("FacultyID");
            entity.Property(e => e.FcmToken).HasMaxLength(500);
            entity.Property(e => e.FirstName).HasMaxLength(255);
            entity.Property(e => e.Gender).HasMaxLength(50);
            entity.Property(e => e.IsBanned).HasDefaultValue(false);
            entity.Property(e => e.LastName).HasMaxLength(255);
            entity.Property(e => e.PasswordHash).HasMaxLength(255);
            entity.Property(e => e.ProfileImage).HasMaxLength(500);
            entity.Property(e => e.RefreshToken).HasMaxLength(500);
            entity.Property(e => e.RefreshTokenExpiryTime).HasColumnType("timestamp without time zone");
            entity.Property(e => e.ReportCount).HasDefaultValue(0);
            entity.Property(e => e.Status).HasMaxLength(100);
            entity.Property(e => e.StudyLevel).HasMaxLength(255);
            entity.Property(e => e.StudyProgramId).HasColumnName("StudyProgramID");
            entity.Property(e => e.TotalRatings).HasDefaultValue(0);
            entity.Property(e => e.UniversityId).HasColumnName("UniversityID");

            entity.HasOne(d => d.Faculty).WithMany(p => p.Users)
                .HasForeignKey(d => d.FacultyId)
                .HasConstraintName("fk_user_faculty");

            entity.HasOne(d => d.StudyProgram).WithMany(p => p.Users)
                .HasForeignKey(d => d.StudyProgramId)
                .HasConstraintName("fk_user_studyprogram");

            entity.HasOne(d => d.University).WithMany(p => p.Users)
                .HasForeignKey(d => d.UniversityId)
                .HasConstraintName("fk_user_university");

            entity.HasMany(d => d.BlockedUsers).WithMany(p => p.BlockerUsers)
                .UsingEntity<Dictionary<string, object>>(
                    "BlockedUser",
                    r => r.HasOne<User>().WithMany()
                        .HasForeignKey("BlockedUserId")
                        .HasConstraintName("FK_BlockedUsers_Blocked"),
                    l => l.HasOne<User>().WithMany()
                        .HasForeignKey("BlockerUserId")
                        .HasConstraintName("fk_blockedusers_blocker"),
                    j =>
                    {
                        j.HasKey("BlockerUserId", "BlockedUserId").HasName("pk_blockedusers");
                        j.ToTable("BlockedUsers");
                    });

            entity.HasMany(d => d.BlockerUsers).WithMany(p => p.BlockedUsers)
                .UsingEntity<Dictionary<string, object>>(
                    "BlockedUser",
                    r => r.HasOne<User>().WithMany()
                        .HasForeignKey("BlockerUserId")
                        .HasConstraintName("fk_blockedusers_blocker"),
                    l => l.HasOne<User>().WithMany()
                        .HasForeignKey("BlockedUserId")
                        .HasConstraintName("FK_BlockedUsers_Blocked"),
                    j =>
                    {
                        j.HasKey("BlockerUserId", "BlockedUserId").HasName("pk_blockedusers");
                        j.ToTable("BlockedUsers");
                    });

            entity.HasMany(d => d.Interests).WithMany(p => p.Users)
                .UsingEntity<Dictionary<string, object>>(
                    "UserInterest",
                    r => r.HasOne<Interest>().WithMany()
                        .HasForeignKey("InterestId")
                        .HasConstraintName("fk_ui_interest"),
                    l => l.HasOne<User>().WithMany()
                        .HasForeignKey("UserId")
                        .HasConstraintName("fk_ui_user"),
                    j =>
                    {
                        j.HasKey("UserId", "InterestId").HasName("UserInterest_pkey");
                        j.ToTable("UserInterest");
                        j.IndexerProperty<int>("UserId").HasColumnName("UserID");
                        j.IndexerProperty<int>("InterestId").HasColumnName("InterestID");
                    });
        });

        modelBuilder.Entity<UserRating>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("UserRating_pkey");

            entity.ToTable("UserRating");

            entity.HasIndex(e => new { e.MeetingId, e.RatedUserId, e.RaterUserId }, "UQ_UserRating_MeetingUserPair").IsUnique();

            entity.Property(e => e.CreatedAt)
                .HasDefaultValueSql("CURRENT_TIMESTAMP")
                .HasColumnType("timestamp without time zone");

            entity.HasOne(d => d.Meeting).WithMany(p => p.UserRatings)
                .HasForeignKey(d => d.MeetingId)
                .HasConstraintName("FK_UserRating_Meeting");

            entity.HasOne(d => d.RatedUser).WithMany(p => p.UserRatingRatedUsers)
                .HasForeignKey(d => d.RatedUserId)
                .OnDelete(DeleteBehavior.Restrict)
                .HasConstraintName("FK_UserRating_RatedUser");

            entity.HasOne(d => d.RaterUser).WithMany(p => p.UserRatingRaterUsers)
                .HasForeignKey(d => d.RaterUserId)
                .OnDelete(DeleteBehavior.Restrict)
                .HasConstraintName("FK_UserRating_RaterUser");
        });

        modelBuilder.Entity<UserReport>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("UserReport_pkey");

            entity.ToTable("UserReport");

            entity.HasIndex(e => new { e.ReporterUserId, e.ReportedUserId }, "uq_unique_report").IsUnique();

            entity.Property(e => e.Id)
                .UseIdentityAlwaysColumn()
                .HasColumnName("ID");
            entity.Property(e => e.CreatedAt)
                .HasDefaultValueSql("CURRENT_TIMESTAMP")
                .HasColumnType("timestamp without time zone");
            entity.Property(e => e.Reason).HasMaxLength(255);
            entity.Property(e => e.ReportedUserId).HasColumnName("ReportedUserID");
            entity.Property(e => e.ReporterUserId).HasColumnName("ReporterUserID");

            entity.HasOne(d => d.ReportedUser).WithMany(p => p.UserReportReportedUsers)
                .HasForeignKey(d => d.ReportedUserId)
                .HasConstraintName("fk_reported_user");

            entity.HasOne(d => d.ReporterUser).WithMany(p => p.UserReportReporterUsers)
                .HasForeignKey(d => d.ReporterUserId)
                .HasConstraintName("fk_reporter_user");
        });

        OnModelCreatingPartial(modelBuilder);
    }

    partial void OnModelCreatingPartial(ModelBuilder modelBuilder);
}
