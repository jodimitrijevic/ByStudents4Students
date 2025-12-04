using System;
using System.Collections.Generic;
using System.ComponentModel.DataAnnotations;

namespace backend.DTOs
{
    public class MeetingCreateUpdateDto
    {
        [Required]
        public string Title { get; set; } = null!;

        [Required]
        public int ActivityTypeId { get; set; }

        // Subject je nullable, pa ga ostavljamo kao string?
        public string? Subject { get; set; }

        [Required]
        public string Gender { get; set; } = null!;

        [Required]
        public TimeOnly TimeFrom { get; set; }

        [Required]
        public TimeOnly TimeTo { get; set; }

        [Required]
        public DateOnly Date { get; set; }

        [Required]
        public string Location { get; set; } = null!;

        [Required]
        public int ParticipantCount { get; set; }

        [Required]
        public string Type { get; set; } = null!;

        // UserId je ID korisnika koji kreira sastanak
        [Required]
        public int UserId { get; set; }
    }
}