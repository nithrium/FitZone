package com.fitzone.service;

import com.fitzone.dto.AdminMemberFormRequest;
import com.fitzone.dto.MemberProfileRequest;
import com.fitzone.dto.RegistrationRequest;
import com.fitzone.model.Member;
import com.fitzone.model.User;

import java.util.List;

public interface UserService {
    Member registerMember(RegistrationRequest request);
    User findByEmail(String email);
    Member findMemberById(Long id);
    List<Member> findAllMembers();
    Member updateMemberProfile(Long memberId, MemberProfileRequest request);
    Member saveMemberByAdmin(AdminMemberFormRequest request);
    void deleteMemberById(Long memberId);
}
