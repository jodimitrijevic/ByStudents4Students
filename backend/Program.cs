using backend.Hubs;
using backend.Middleware;
using backend.Models;
using backend.Repository.ChatDirectory;
using backend.Repository.ChatUserReadDirectory;
using backend.Repository.CityDirectory;
using backend.Repository.FacultyDirectory;
using backend.Repository.InterestCategoryDirectory;
using backend.Repository.MeetingDirectory;
using backend.Repository.NotificationDirectory;
using backend.Repository.RatingDirectory;
using backend.Repository.StudyProgramDirectory;
using backend.Repository.SubjectDirectory;
using backend.Repository.UniveristyDirectory;
using backend.Repository.UserDirectory;
using backend.Repository.UserDirectory.ReportDirectory;
using backend.Services.AuthDirectory;
using backend.Services.ChatDirectory;
using backend.Services.ChatPresenceService;
using backend.Services.CityDirectory;
using backend.Services.EmailDirectory;
using backend.Services.FacultyDirectory;
using backend.Services.MeetingDirectory;
using backend.Services.NotificationDirectory;
using backend.Services.RatingDirectory;
using backend.Services.StudyProgramDirectory;
using backend.Services.SubjectDirectory;
using backend.Services.UniversityDirectory;
using backend.Services.UserDirectory;
using backend.Services.UserDirectory.ReportDirectory;
using FirebaseAdmin;
using Google.Apis.Auth.OAuth2;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.AspNetCore.StaticFiles;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using Microsoft.OpenApi.Models;
using System.Reflection;
using System.Text;


var builder = WebApplication.CreateBuilder(args);

FirebaseApp.Create(new AppOptions()
{
    Credential = GoogleCredential.FromFile("firebase-auth.json") 
});

builder.Services.AddControllers();

AppContext.SetSwitch("Npgsql.EnableLegacyTimestampBehavior", true);


builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseNpgsql(builder.Configuration.GetConnectionString("DefaultConnection")));

builder.Services.AddAuthentication(JwtBearerDefaults.AuthenticationScheme).AddJwtBearer(options =>
{

    options.TokenValidationParameters = new TokenValidationParameters
    {
        ValidateIssuer = true,
        ValidIssuer = builder.Configuration["AppSettings:Issuer"],
        ValidateAudience = true,
        ValidAudience = builder.Configuration["AppSettings:Audience"],
        ValidateLifetime = true,
        IssuerSigningKey = new SymmetricSecurityKey(
            Encoding.UTF8.GetBytes(builder.Configuration["AppSettings:Token"]!)),
        ValidateIssuerSigningKey = true,
        ClockSkew = TimeSpan.Zero
    };

});

builder.WebHost.ConfigureKestrel(options =>
{
    options.ListenAnyIP(5049); // Listen on port 5049 for any IP
});

//var allowedOrigins = builder.Configuration.GetSection("AllowedOrigins").Get<string[]>();

//builder.Services.AddCors(options =>
//{
//    options.AddPolicy("MyAppPolicy", policy =>
//    {
//        if (allowedOrigins != null && allowedOrigins.Length > 0)
//        {
//            policy.WithOrigins(allowedOrigins)
//                  .AllowAnyHeader()
//                  .AllowAnyMethod();
//        }
//    });
//});


builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen(c =>
{
    c.SwaggerDoc("v1", new OpenApiInfo { Title = "Tvoj API", Version = "v1" });

    
    c.AddSecurityDefinition("Bearer", new OpenApiSecurityScheme
    {
        Description = "JWT Authorization header",
        Name = "Authorization",
        In = ParameterLocation.Header,
        Type = SecuritySchemeType.ApiKey,
        Scheme = "Bearer"
    });

    
    c.AddSecurityRequirement(new OpenApiSecurityRequirement()
    {
        {
            new OpenApiSecurityScheme
            {
                Reference = new OpenApiReference
                {
                    Type = ReferenceType.SecurityScheme,
                    Id = "Bearer"
                },
                Scheme = "oauth2",
                Name = "Bearer",
                In = ParameterLocation.Header,
            },
            new List<string>()
        }
    });
});
builder.Services.AddAutoMapper(cfg => { }, Assembly.GetExecutingAssembly());

builder.Services.AddHttpContextAccessor();

builder.Services.AddScoped<ISubjectService, SubjectService>();
builder.Services.AddScoped<ISubjectRepository, SubjectRepository>();
builder.Services.AddScoped<IStudyProgramService, StudyProgramService>();
builder.Services.AddScoped<IStudyProgramRepository, StudyProgramRepository>();
builder.Services.AddScoped<IInterestCategoryService, InterestCategoryService>();
builder.Services.AddScoped<IInterestCategoryRepository, InterestCategoryRepository>();
builder.Services.AddScoped<IInterestService, InterestService>();
builder.Services.AddScoped<IInterestRepository, InterestRepository>();
builder.Services.AddScoped<IUserService, UserService>();
builder.Services.AddScoped<IUserRepository, UserRepository>();
builder.Services.AddScoped<IMeetingRepository, MeetingRepository>();
builder.Services.AddScoped<IMeetingService, MeetingService>();
builder.Services.AddScoped<IChatRepository, ChatRepository>();
builder.Services.AddScoped<IChatService, ChatService>();
builder.Services.AddScoped<ISubjectService, SubjectService>(); 
builder.Services.AddScoped<ISubjectRepository, SubjectRepository>();

builder.Services.AddScoped<IFacultyService, FacultyService>();
builder.Services.AddScoped<IFacultyRepository, FacultyRepository>();

builder.Services.AddScoped<ICityService, CityService>();
builder.Services.AddScoped<ICityRepository, CityRepository>();

builder.Services.AddScoped<IUniversityService, UniversityService>();
builder.Services.AddScoped<IUniversityRepository, UniversityRepository>();

builder.Services.AddScoped<IRatingRepository, RatingRepository>();
builder.Services.AddScoped<IRatingService, RatingService>();

builder.Services.AddAutoMapper(cfg => { }, Assembly.GetExecutingAssembly());
builder.Services.AddScoped<IAuthService, AuthService>();
builder.Services.AddScoped<IEmailService, EmailService>();

builder.Services.AddScoped<IRatingRepository, RatingRepository>();
builder.Services.AddScoped<IRatingService, RatingService>();
builder.Services.AddScoped<INotificationRepository, NotificationRepository>();
builder.Services.AddScoped<INotificationService, NotificationService>();

builder.Services.AddScoped<IUserReportRepository, UserReportRepository>();
builder.Services.AddScoped<IBlockedIdentityRepository, BlockedIdentityRepository>();
builder.Services.AddScoped<IUserReportService, UserReportService>();

builder.Services.AddScoped<IChatUserReadRepository, ChatUserReadRepository>();

builder.Services.AddSingleton<IChatPresenceService, ChatPresenceService>();

builder.Services.AddSignalR();
var aiBaseUrl = builder.Configuration["AiServiceSettings:BaseUrl"] ?? "http://127.0.0.1:8000/";

builder.Services.AddHttpClient("AiServiceClient", client =>
{
    client.BaseAddress = new Uri(aiBaseUrl);
});

var app = builder.Build();

// Configure the HTTP request pipeline.
//if (app.Environment.IsDevelopment())
//{
//    app.UseSwagger();
//    app.UseSwaggerUI();
//}

app.UseSwagger();
app.UseSwaggerUI();

//var provider = new FileExtensionContentTypeProvider();
//provider.Mappings[".apk"] = "application/vnd.android.package-archive";


app.UseHttpsRedirection();

app.UseStaticFiles();

//app.UseStaticFiles(new StaticFileOptions
//{
//    ContentTypeProvider = provider
//});

//app.UseCors("MyAppPolicy");

app.UseAuthentication();

app.UseBanCheck();

app.UseAuthorization();

app.MapControllers();

app.MapHub<ChatHub>("/chatHub");

app.Run();