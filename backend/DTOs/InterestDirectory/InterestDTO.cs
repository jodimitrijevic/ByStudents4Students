namespace backend.DTOs.InterestDirectory
{
    public class InterestDTO
    {
        public int Id { get; set; }
        public string Name { get; set; } = null!;
        public int InterestCategoryId { get; set; }
        public string InterestCategoryName { get; set; } = null!;
    }
}