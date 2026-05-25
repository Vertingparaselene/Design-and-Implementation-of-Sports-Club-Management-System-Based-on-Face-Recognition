package com.club.controller;

import com.club.common.Result;
import com.club.entity.SportsVenue;
import com.club.repository.SportsVenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/venues")
@RequiredArgsConstructor
public class VenueController {

    private final SportsVenueRepository sportsVenueRepository;

    @GetMapping
    public Result<?> list() {
        return Result.success(sportsVenueRepository.findAll());
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return sportsVenueRepository.findById(id)
                .map(Result::success)
                .orElseGet(() -> Result.notFound("Venue not found"));
    }

    @PostMapping
    public Result<?> create(@RequestBody SportsVenue venue) {
        return Result.success(sportsVenueRepository.save(venue));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody SportsVenue venue) {
        if (!sportsVenueRepository.existsById(id)) {
            return Result.notFound("Venue not found");
        }
        venue.setId(id);
        return Result.success(sportsVenueRepository.save(venue));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        if (!sportsVenueRepository.existsById(id)) {
            return Result.notFound("Venue not found");
        }
        sportsVenueRepository.deleteById(id);
        return Result.success();
    }
}
