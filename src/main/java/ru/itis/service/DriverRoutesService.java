package ru.itis.service;

import ru.itis.entity.Route;
import ru.itis.repository.RouteRepository;

import java.sql.SQLException;
import java.util.List;

public class DriverRoutesService {

    private RouteRepository routeRepository;

    public DriverRoutesService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    public List<Route> findDriverRoutes(Long id) throws SQLException{
        return routeRepository.findDriverRoutes(id);
    }
}
