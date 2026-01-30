namespace backend.DTOs.UserDirectory;
public class RecommendedUsersResponseDto
{
    public List<RecommendedUserDto> Users { get; set; } = new();
    public int AvailableSlots { get; set; }
}