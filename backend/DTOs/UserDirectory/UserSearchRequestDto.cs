namespace backend.DTOs.UserDirectory
{
    public class UserSearchRequestDto
    {
        public int CurrentUserId { get; set; }
        public string Query { get; set; }
        public RecommendedUserFilterDto? Filters { get; set; }
    }
}
