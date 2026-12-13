package com.heartquiz.api.session;

import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import com.heartquiz.api.session.service.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// 세션 참여자(A=1, B=2)만 접근 가능하고, 제3자(3)는 막히는지 확인
class SessionAuthorizationTest {

    private final SessionRepository repo = mock(SessionRepository.class);
    private final SessionService service = new SessionService(null, null, repo);

    @Test
    void onlyCreatorAndPartnerCanAccess() {
        Session s = Session.builder().creatorUserId(1L).partnerUserId(2L).build();
        when(repo.findById(10L)).thenReturn(Optional.of(s));

        service.requireParticipant(10L, 1L);
        service.requireParticipant(10L, 2L);
        assertThatThrownBy(() -> service.requireParticipant(10L, 3L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void strangerBlockedBeforePartnerJoins() {
        Session s = Session.builder().creatorUserId(1L).build(); // 파트너 아직 없음
        when(repo.findById(11L)).thenReturn(Optional.of(s));

        service.requireParticipant(11L, 1L);
        assertThatThrownBy(() -> service.requireParticipant(11L, 3L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
