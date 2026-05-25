package com.club.controller;

import com.club.common.Result;
import com.club.dto.MemberDto;
import com.club.service.ClubMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final ClubMemberService clubMemberService;

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword) {
        return clubMemberService.listMembers(page, size, keyword);
    }

    @GetMapping("/search")
    public Result<?> search(@RequestParam String keyword,
                            @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size) {
        return clubMemberService.listMembers(page, size, keyword);
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return clubMemberService.getMemberById(id);
    }

    @PostMapping
    public Result<?> create(@RequestBody MemberDto dto) {
        return clubMemberService.createMember(dto);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody MemberDto dto) {
        return clubMemberService.updateMember(id, dto);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        return clubMemberService.deleteMember(id);
    }
}
