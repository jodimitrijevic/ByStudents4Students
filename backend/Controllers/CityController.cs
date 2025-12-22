using backend.Models;
using backend.Services.FacultyDirectory;
using Microsoft.AspNetCore.Mvc;
using backend.DTOs.CityDirectory;
using backend.Services.CityDirectory;
using Microsoft.AspNetCore.Authorization;

namespace backend.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]

    public class CityController : ControllerBase
    {
        private readonly ICityService _service;

        public CityController(ICityService service)
        {
            _service = service;
        }

        [HttpGet]
        public async Task<ActionResult<List<CityDto>>> GetAll()
        {
            var cities = await _service.GetAllCityAsync();
            return Ok(cities);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<CityDto>> GetById(int id)
        {
            var city = await _service.GetCityByIdAsync(id);

            if(city == null)
            {
                return NotFound();
            }
            
            return Ok(city);
        }
    }
}