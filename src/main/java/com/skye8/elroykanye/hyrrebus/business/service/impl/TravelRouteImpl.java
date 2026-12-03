package com.skye8.elroykanye.hyrrebus.business.service.impl;

import com.skye8.elroykanye.hyrrebus.business.service.TravelRouteService;
import com.skye8.elroykanye.hyrrebus.data.repository.TravelRouteRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Tanju Brunostar
 * created on 06/11/21
 */
@Service
@AllArgsConstructor
public class TravelRouteImpl implements TravelRouteService {
    private final TravelRouteRepository travelRouteRepository;
}
