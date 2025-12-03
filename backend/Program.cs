using backend.Models;
using backend.Repository.InterestCategoryDirectory;
using backend.Repository.SubjectDirectory;
using backend.Repository.UserDirectory;
using backend.Services.SubjectDirectory;
using Microsoft.Extensions.DependencyInjection;
using backend.Profiles;
using AutoMapper;
using backend.Repository.StudyProgramDirectory;
using backend.Services.StudyProgramDirectory;
using backend.Services.UserDirectory;
using Microsoft.EntityFrameworkCore;
using System.Reflection;
using backend.Services.AuthDirectory;


var builder = WebApplication.CreateBuilder(args);

// Add services to the container.

builder.Services.AddControllers();
// Learn more about configuring Swagger/OpenAPI at https://aka.ms/aspnetcore/swashbuckle

builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseNpgsql(builder.Configuration.GetConnectionString("DefaultConnection")));

builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

builder.Services.AddAutoMapper(cfg => { }, Assembly.GetExecutingAssembly());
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
builder.Services.AddScoped<IAuthService, AuthService>();

var app = builder.Build();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseHttpsRedirection();

app.UseAuthorization();

app.MapControllers();

app.Run();