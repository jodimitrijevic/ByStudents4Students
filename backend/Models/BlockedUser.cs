using backend.Models;
using System;
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

public class BlockedUser
{
    public int BlockerUserId { get; set; }

    public int BlockedUserId { get; set; }

    [ForeignKey("BlockerUserId")]
    public User Blocker { get; set; } = null!;

    [ForeignKey("BlockedUserId")]
    public User Blocked { get; set; } = null!;
}