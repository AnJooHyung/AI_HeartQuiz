package com.heartquiz.api.invite.entity;

public enum InviteStatus {
    PENDING,    // 초대 생성됨, 아직 수락 안됨
    ACCEPTED,   // B가 join하고 A가 승인함
    EXPIRED     // 만료됨
}
