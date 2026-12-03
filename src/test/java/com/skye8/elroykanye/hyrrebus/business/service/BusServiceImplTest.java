package com.skye8.elroykanye.hyrrebus.business.service;

import com.skye8.elroykanye.hyrrebus.api.request.BusRequest;
import com.skye8.elroykanye.hyrrebus.business.service.impl.BusServiceImpl;
import com.skye8.elroykanye.hyrrebus.data.entity.Agency;
import com.skye8.elroykanye.hyrrebus.data.entity.Bus;
import com.skye8.elroykanye.hyrrebus.data.entity.BusSeat;
import com.skye8.elroykanye.hyrrebus.data.entity.enums.BusType;
import com.skye8.elroykanye.hyrrebus.data.repository.AgencyRepository;
import com.skye8.elroykanye.hyrrebus.data.repository.BusRepository;
import com.skye8.elroykanye.hyrrebus.data.repository.BusSeatRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusServiceImplTest {
    private static final String AGENCY_NAME = "Test Transit";

    @Mock private AgencyRepository agencies;
    @Mock private BusRepository buses;
    @Mock private BusSeatRepository seats;
    @InjectMocks private BusServiceImpl service;

    @Test
    void registersABusAndCreatesOneSeatForEachPosition() {
        Agency agency = Agency.builder().agencyName(AGENCY_NAME).build();
        when(agencies.findByAgencyName(AGENCY_NAME)).thenReturn(Optional.of(agency));
        BusRequest request = new BusRequest("City shuttle", "TEST-PLATE", 12L, 2, 3, "standard");

        assertThat(service.addBus(request, AGENCY_NAME)).isTrue();

        ArgumentCaptor<Bus> bus = ArgumentCaptor.forClass(Bus.class);
        verify(buses).save(bus.capture());
        Bus saved = bus.getValue();
        assertThat(saved.getAgency()).isSameAs(agency);
        assertThat(saved.getBusName()).isEqualTo("City shuttle");
        assertThat(saved.getBusNumber()).isEqualTo(12L);
        assertThat(saved.getPlateNumber()).isEqualTo("TEST-PLATE");
        assertThat(saved.getBusCapacity()).isEqualTo(6);
        assertThat(saved.getNumberOfRows()).isEqualTo(2);
        assertThat(saved.getNumberOfColumns()).isEqualTo(3);
        assertThat(saved.getBusType()).isEqualTo(BusType.STANDARD);

        ArgumentCaptor<BusSeat> seat = ArgumentCaptor.forClass(BusSeat.class);
        verify(seats, times(6)).save(seat.capture());
        assertThat(seat.getAllValues()).allSatisfy(value -> assertThat(value.getBus()).isSameAs(saved));
        assertThat(seat.getAllValues()).extracting(BusSeat::getSeatLabel)
                .containsExactlyInAnyOrder("0-0", "0-1", "0-2", "1-0", "1-1", "1-2");
    }

    @Test
    void aMissingAgencyDoesNotCreateABusOrSeats() {
        when(agencies.findByAgencyName(AGENCY_NAME)).thenReturn(Optional.empty());

        assertThat(service.addBus(new BusRequest(), AGENCY_NAME)).isFalse();
        verifyNoInteractions(buses, seats);
    }

    @Test
    void listsOnlyTheBusesForARequestedAgency() {
        Bus bus = Bus.builder().busName("Agency shuttle").build();
        Agency agency = Agency.builder().agencyName(AGENCY_NAME).buses(List.of(bus)).build();
        when(agencies.findByAgencyName(AGENCY_NAME)).thenReturn(Optional.of(agency));
        when(agencies.findByAgencyName("Unknown")).thenReturn(Optional.empty());

        assertThat(service.getAllBusesByAgencyName(AGENCY_NAME)).containsExactly(bus);
        assertThat(service.getAllBusesByAgencyName("Unknown")).isEmpty();
        verifyNoInteractions(buses);
    }

    @Test
    void listsTheBusesFromTheRepository() {
        Bus bus = Bus.builder().busName("City shuttle").build();
        when(buses.findAll()).thenReturn(List.of(bus));

        assertThat(service.getAllBuses()).containsExactly(bus);
    }
}
