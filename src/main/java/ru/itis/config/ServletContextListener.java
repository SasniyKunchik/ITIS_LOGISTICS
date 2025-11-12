package ru.itis.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.annotation.WebListener;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import ru.itis.repository.*;
import ru.itis.service.*;

@WebListener
public class ServletContextListener implements jakarta.servlet.ServletContextListener {

    private DatabaseConfigReader databaseConfigReader = DatabaseConfigReader.getInstance();

    private static final String DB_DRIVER = "org.postgresql.Driver";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext servletContext = sce.getServletContext();

        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(DB_DRIVER);
        dataSource.setUsername(databaseConfigReader.getProperty("db.username"));
        dataSource.setUrl(databaseConfigReader.getProperty("db.url"));
        dataSource.setPassword(databaseConfigReader.getProperty("db.password"));


        UserRepository userRepository = new UserRepositoryImpl(dataSource);
        ShipmentRepository shipmentRepository = new ShipmentRepositoryImpl(dataSource);
        RouteRepository routeRepository = new RouteRepositoryImpl(dataSource);
        DocumentRepository documentRepository = new DocumentRepositoryImpl(dataSource);
        NotificationRepository notificationRepository = new NotificationRepositoryImpl(dataSource);

        DocumentService documentService = new DocumentService(documentRepository);
        UserService userService = new UserService(userRepository);
        ShipmentService shipmentService = new ShipmentService(shipmentRepository);
        SignInService signInService = new SignInService(userRepository);
        SignUpService signUpService = new SignUpService(userRepository);
        UserDocumentsService userDocumentsService = new UserDocumentsService(documentRepository);
        ClientShipmentsService clientShipmentsService = new ClientShipmentsService(shipmentRepository);
        ShipmentDocumentsService shipmentDocumentsService = new ShipmentDocumentsService(documentRepository);
        DriverRoutesService driverRoutesService = new DriverRoutesService(routeRepository);
        NotificationService notificationService = new NotificationService(notificationRepository);
        RouteService routeService = new RouteService(routeRepository, dataSource, shipmentRepository, notificationService);
        AdminService adminService = new AdminService(userRepository, shipmentRepository, routeRepository, documentRepository, notificationService, dataSource);
        servletContext.setAttribute("userService", userService);
        servletContext.setAttribute("shipmentService", shipmentService);
        servletContext.setAttribute("routeService", routeService);
        servletContext.setAttribute("documentService", documentService);
        servletContext.setAttribute("signInService", signInService);
        servletContext.setAttribute("signUpService", signUpService);
        servletContext.setAttribute("userDocumentsService", userDocumentsService);
        servletContext.setAttribute("clientShipmentsService", clientShipmentsService);
        servletContext.setAttribute("shipmentDocumentsService", shipmentDocumentsService);
        servletContext.setAttribute("driverRoutesService", driverRoutesService);
        servletContext.setAttribute("adminService", adminService);
        servletContext.setAttribute("notificationService", notificationService);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        jakarta.servlet.ServletContextListener.super.contextDestroyed(sce);
    }
}
