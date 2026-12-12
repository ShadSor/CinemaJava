package ru.cinema.web;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.servlet.http.HttpServlet;
import org.apache.catalina.Context;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import org.apache.tomcat.util.scan.StandardJarScanner;
import ru.cinema.DemoData;
import ru.cinema.config.DatabaseConfig;
import ru.cinema.config.DatabaseMigration;
import ru.cinema.repository.HallRepository;
import ru.cinema.repository.MovieRepository;
import ru.cinema.repository.ScreeningRepository;
import ru.cinema.repository.TicketRepository;
import ru.cinema.repository.jdbc.JdbcHallRepository;
import ru.cinema.repository.jdbc.JdbcMovieRepository;
import ru.cinema.repository.jdbc.JdbcScreeningRepository;
import ru.cinema.repository.jdbc.JdbcTicketRepository;
import ru.cinema.service.HallService;
import ru.cinema.service.MovieService;
import ru.cinema.service.ScreeningService;
import ru.cinema.service.TicketService;
import ru.cinema.service.impl.HallServiceImpl;
import ru.cinema.service.impl.MovieServiceImpl;
import ru.cinema.service.impl.ScreeningServiceImpl;
import ru.cinema.service.impl.TicketServiceImpl;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;

public final class WebApp {

    private WebApp() {
    }

    public static void start(int port) {
        try {
            final DataSource dataSource = DatabaseConfig.createDataSource();
            DatabaseMigration.migrate(dataSource);

            final Clock clock = Clock.systemDefaultZone();
            final MovieRepository movies = new JdbcMovieRepository(dataSource);
            final HallRepository halls = new JdbcHallRepository(dataSource);
            final ScreeningRepository screenings = new JdbcScreeningRepository(dataSource, movies, halls);
            final TicketRepository tickets = new JdbcTicketRepository(dataSource, screenings);

            final MovieService movieService = new MovieServiceImpl(movies, screenings);
            final HallService hallService = new HallServiceImpl(halls, screenings);
            final ScreeningService screeningService =
                    new ScreeningServiceImpl(screenings, tickets, movieService, hallService, clock);
            final TicketService ticketService = new TicketServiceImpl(tickets, screeningService, clock);

            if (movieService.getAllMovies().isEmpty() && hallService.getAllHalls().isEmpty()) {
                DemoData.fill(movieService, hallService, screeningService, ticketService, clock);
            }

            final Tomcat tomcat = new Tomcat();
            tomcat.setBaseDir(Files.createTempDirectory("cinema-tomcat").toString());
            tomcat.setPort(port);
            tomcat.getConnector();

            final Context context = tomcat.addWebapp("", findWebapp().toAbsolutePath().toString());
            context.setParentClassLoader(WebApp.class.getClassLoader());
            final StandardJarScanner scanner = new StandardJarScanner();
            scanner.setScanClassPath(true);
            ((StandardContext) context).setJarScanner(scanner);

            registerFilter(context);
            registerServlets(context, movieService, hallService, screeningService, ticketService);

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    tomcat.stop();
                } catch (Exception ignored) {
                }
                if (dataSource instanceof HikariDataSource hikari) {
                    hikari.close();
                }
            }));

            tomcat.start();
            System.out.println("Веб-версия запущена: http://localhost:" + port);
            tomcat.getServer().await();
        } catch (Exception e) {
            System.out.println("Не удалось запустить веб-версию: " + e.getMessage());
        }
    }

    private static Path findWebapp() {
        Path path = Path.of("src/main/webapp");
        if (!Files.isDirectory(path)) {
            path = Path.of("webapp");
        }
        if (!Files.isDirectory(path)) {
            throw new IllegalStateException("Не найдена папка webapp");
        }
        return path;
    }

    private static void registerFilter(Context context) {
        final FilterDef definition = new FilterDef();
        definition.setFilterName("encoding");
        definition.setFilter(new EncodingFilter());
        context.addFilterDef(definition);

        final FilterMap mapping = new FilterMap();
        mapping.setFilterName("encoding");
        mapping.addURLPattern("/*");
        context.addFilterMap(mapping);
    }

    private static void registerServlets(
            Context context,
            MovieService movieService,
            HallService hallService,
            ScreeningService screeningService,
            TicketService ticketService) {
        add(context, "home", new HomeServlet(), "/");
        add(context, "movies", new MoviesServlet(movieService), "/movies");
        add(context, "movieForm", new MovieFormServlet(movieService), "/movies/new");
        add(context, "halls", new HallsServlet(hallService), "/halls");
        add(context, "hallForm", new HallFormServlet(hallService), "/halls/new");
        add(context, "screenings", new ScreeningsServlet(screeningService), "/screenings");
        add(context, "screeningForm",
                new ScreeningFormServlet(movieService, hallService, screeningService), "/screenings/new");
        add(context, "seats", new SeatsServlet(screeningService, ticketService), "/screenings/seats");
        add(context, "tickets", new TicketsServlet(ticketService), "/tickets");
    }

    private static void add(Context context, String name, HttpServlet servlet, String pattern) {
        Tomcat.addServlet(context, name, servlet);
        context.addServletMappingDecoded(pattern, name);
    }
}
