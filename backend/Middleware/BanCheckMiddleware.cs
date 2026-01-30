using Microsoft.AspNetCore.Http;
using System.Security.Claims;
using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Middleware
{
    public class BanCheckMiddleware
    {
        private readonly RequestDelegate _next;

        public BanCheckMiddleware(RequestDelegate next)
        {
            _next = next;
        }

        public async Task InvokeAsync(HttpContext context, AppDbContext dbContext)
        {
            // Preskoci javne endpointe
            var path = context.Request.Path.Value?.ToLower();
            if (path != null && (
                path.Contains("/auth/login") ||
                path.Contains("/auth/register") ||
                path.Contains("/auth/check") ||
                path.Contains("/swagger") ||
                path.Contains("/auth/register-email")))
            {
                await _next(context);
                return;
            }

            // Dobij user ID iz JWT tokena
            var userId = context.User.FindFirst(ClaimTypes.NameIdentifier)?.Value;

            if (!string.IsNullOrEmpty(userId) && int.TryParse(userId, out int id))
            {
                // Proveri da li je korisnik banovan
                var user = await dbContext.Users
                    .AsNoTracking()
                    .FirstOrDefaultAsync(u => u.Id == id);

                if (user?.IsBanned == true)
                {
                    context.Response.StatusCode = 401;
                    context.Response.ContentType = "application/json";

                    var response = new
                    {
                        message = "Vaš nalog je banovan zbog kršenja pravila aplikacije.",
                        isBanned = true,
                        reportCount = user.ReportCount
                    };

                    await context.Response.WriteAsJsonAsync(response);
                    return;
                }
            }

            await _next(context);
        }
    }

    public static class BanCheckMiddlewareExtensions
    {
        public static IApplicationBuilder UseBanCheck(this IApplicationBuilder builder)
        {
            return builder.UseMiddleware<BanCheckMiddleware>();
        }
    }
}