namespace backend.DTOs.ChatDirectory
{
    // ChatReadDto.cs
    public class ChatReadDto
    {
        public int Id { get; set; }
        public string Text { get; set; }
        public DateTime Timestamp { get; set; }
        public int UserId { get; set; } // Zadržite samo FK, ne ceo User objekat
                                          // Po želji, možete dodati npr. string SenderName
    }
}
