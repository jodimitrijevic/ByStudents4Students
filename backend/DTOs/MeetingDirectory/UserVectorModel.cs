namespace backend.DTOs.MeetingDirectory
{
    public class UserVectorModel
    {
        public int userId { get; set; } 
        public List<double> vector { get; set; } = new();
    }
}