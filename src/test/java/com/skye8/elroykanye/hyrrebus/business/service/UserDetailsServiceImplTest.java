package com.skye8.elroykanye.hyrrebus.business.service;

import com.skye8.elroykanye.hyrrebus.business.service.impl.UserDetailsServiceImpl;
import com.skye8.elroykanye.hyrrebus.data.entity.AgencyUser;
import com.skye8.elroykanye.hyrrebus.data.repository.AgencyUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {
    @Mock private AgencyUserRepository users;
    @InjectMocks private UserDetailsServiceImpl service;

    @Test
    void mapsTheStoredUserToSpringSecurityDetails() {
        AgencyUser user = new AgencyUser();
        user.setPassword("synthetic-encoded-password");
        when(users.findByUsername("test-user")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("test-user");

        assertThat(details.getUsername()).isEqualTo("test-user");
        assertThat(details.getPassword()).isEqualTo(user.getPassword());
        assertThat(details.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("USER");
        assertThat(details.isEnabled()).isTrue();
    }

    @Test
    void rejectsAnUnknownUser() {
        when(users.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("unknown"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
