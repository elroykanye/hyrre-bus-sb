package com.skye8.elroykanye.hyrrebus;

import com.skye8.elroykanye.hyrrebus.api.request.AgencyRequest;
import com.skye8.elroykanye.hyrrebus.business.service.AgencyService;
import com.skye8.elroykanye.hyrrebus.business.service.AgencyUserService;
import com.skye8.elroykanye.hyrrebus.business.service.AuthService;
import com.skye8.elroykanye.hyrrebus.business.service.BusSeatService;
import com.skye8.elroykanye.hyrrebus.business.service.BusService;
import com.skye8.elroykanye.hyrrebus.business.service.BusStopPointService;
import com.skye8.elroykanye.hyrrebus.business.service.CustomerService;
import com.skye8.elroykanye.hyrrebus.business.service.TravelRouteService;
import com.skye8.elroykanye.hyrrebus.business.service.TravelScheduleService;
import com.skye8.elroykanye.hyrrebus.business.service.TravelTicketService;
import com.skye8.elroykanye.hyrrebus.data.entity.Agency;
import com.skye8.elroykanye.hyrrebus.data.entity.AgencyAddress;
import com.skye8.elroykanye.hyrrebus.data.repository.AgencyRepository;
import com.skye8.elroykanye.hyrrebus.exception.EntityException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class HyrreBusApplicationTests {
    @Autowired private AgencyService agencies;
    @Autowired private AgencyRepository agencyRepository;
    @Autowired private EntityManager entityManager;
    @Autowired private ApplicationContext context;

    @Test
    void wiresExactlyOneImplementationOfEachServiceContract() {
        assertThat(context.getBeansOfType(AgencyService.class)).hasSize(1);
        assertThat(context.getBeansOfType(AgencyUserService.class)).hasSize(1);
        assertThat(context.getBeansOfType(AuthService.class)).hasSize(1);
        assertThat(context.getBeansOfType(BusSeatService.class)).hasSize(1);
        assertThat(context.getBeansOfType(BusService.class)).hasSize(1);
        assertThat(context.getBeansOfType(BusStopPointService.class)).hasSize(1);
        assertThat(context.getBeansOfType(CustomerService.class)).hasSize(1);
        assertThat(context.getBeansOfType(TravelRouteService.class)).hasSize(1);
        assertThat(context.getBeansOfType(TravelScheduleService.class)).hasSize(1);
        assertThat(context.getBeansOfType(TravelTicketService.class)).hasSize(1);
        assertThat(context.getBeansOfType(UserDetailsService.class)).hasSize(1);
    }

    @Test
    void registersAndPersistsTheAgencyWithItsAddress() {
        AgencyRequest request = new AgencyRequest("Test Transit", "Main Street", "Buea", "South West");

        assertThat(agencies.addAgency(request)).isEqualTo("Agency added successfully");
        entityManager.flush();
        entityManager.clear();

        Agency saved = agencyRepository.findByAgencyName("Test Transit").orElseThrow();
        assertThat(saved.getAgencyId()).isNotNull();
        assertThat(saved.getAgencyAddress().getStreet()).isEqualTo("Main Street");
        assertThat(saved.getAgencyAddress().getTown()).isEqualTo("Buea");
        assertThat(saved.getAgencyAddress().getRegion()).isEqualTo("South West");
        assertThat(saved.getAgencyAddress().getAgency().getAgencyId()).isEqualTo(saved.getAgencyId());
        assertThat(agencies.getAgencyByName("Test Transit").getBody()).isSameAs(saved);
        assertThat(agencies.getAllAgencies()).containsExactly(saved);

        assertThatThrownBy(() -> agencies.addAgency(request))
                .isInstanceOf(EntityException.EntityAlreadyExistsException.class)
                .hasMessageContaining("Test Transit");
    }

    @Test
    void updatesAnExistingAgencyAddressAndReportsMissingAgencies() {
        Agency agency = Agency.builder()
                .agencyName("Test Transit")
                .build();
        AgencyAddress address = AgencyAddress.builder()
                .street("Main Street").town("Buea").region("South West").agency(agency).build();
        agency.setAgencyAddress(address);
        agencyRepository.saveAndFlush(agency);
        entityManager.clear();

        assertThat(agencies.updateAgency(new AgencyRequest("Test Transit", "Market Road", "Limbe", "South West")))
                .isTrue();
        entityManager.flush();
        entityManager.clear();

        Agency updated = agencyRepository.findByAgencyName("Test Transit").orElseThrow();
        assertThat(updated.getAgencyAddress().getStreet()).isEqualTo("Market Road");
        assertThat(updated.getAgencyAddress().getTown()).isEqualTo("Limbe");
        assertThat(agencies.updateAgency(new AgencyRequest("Missing", "Any Road", "Buea", "South West")))
                .isFalse();
        assertThat(agencies.getAgencyByName("Missing").getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
