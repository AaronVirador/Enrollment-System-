package app;

import com.sun.net.httpserver.HttpServer;
import config.AppConfig;
import dao.DataSeeder;
import dao.UserDao;
import model.Role;
import web.AuthHandlers;
import web.DashboardHandlers;
import web.Router;
import web.Sessions;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/** Starts the server. Add a new page by adding one router line below. */
public final class Main {
    public static void main(String[] args) throws Exception {
        DataSeeder.run();

        Sessions sessions = new Sessions();
        UserDao users = new UserDao();
        AuthHandlers auth = new AuthHandlers(users, sessions);
        DashboardHandlers dash = new DashboardHandlers();

        Router router = new Router(sessions);
        router.get("/", dash::root);
        router.get("/login", auth::loginPage);
        router.post("/login", auth::loginSubmit);
        router.post("/logout", auth::logout);

        router.get("/enrollee", dash::enrollee); // public: enrollees do not log in
        router.post("/enrollee/submit", dash::enrolleeSubmit); // public, same as the form
        router.get("/admin", dash::admin, Role.ADMIN);
        router.get("/admin/advisers", dash::adminAdvisers, Role.ADMIN);
        router.post("/admin/assign", dash::assignAdviser, Role.ADMIN);
        router.get("/admin/enrollees", dash::adminEnrollees, Role.ADMIN);
        router.post("/admin/sections", dash::createSection, Role.ADMIN);
        router.post("/admin/sections/remove", dash::removeSection, Role.ADMIN);
        router.get("/admin/record", dash::printRecord, Role.ADMIN);
        router.get("/adviser/student", dash::adviserStudent, Role.ADVISER);
        router.post("/adviser/student/add", dash::addDocument, Role.ADVISER);
        router.post("/adviser/student/upload", dash::uploadDocument, Role.ADVISER);
        router.post("/adviser/student/link", dash::linkDocument, Role.ADVISER);
        router.post("/adviser/student/rename", dash::renameDocument, Role.ADVISER);
        router.post("/adviser/student/delete", dash::deleteDocument, Role.ADVISER);
        router.get("/adviser/document", dash::viewDocument, Role.ADVISER);
        router.get("/adviser", dash::adviser, Role.ADVISER);
        router.get("/adviser/section", dash::adviserSection, Role.ADVISER);
        router.get("/registrar", dash::registrar, Role.REGISTRAR);
        router.post("/registrar/check", dash::checkRequirements, Role.REGISTRAR);
        router.get("/registrar/sections", dash::registrarSections, Role.REGISTRAR);
        router.get("/registrar/section", dash::registrarSection, Role.REGISTRAR);
        router.get("/registrar/documents", dash::registrarDocuments, Role.REGISTRAR);
        router.get("/registrar/document", dash::viewDocument, Role.REGISTRAR);

        // 127.0.0.1 = localhost only, so other computers on the network cannot connect
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", AppConfig.PORT), 0);
        server.createContext("/", router);
        server.setExecutor(Executors.newFixedThreadPool(AppConfig.THREADS));
        server.start();

        System.out.println("Enrollment system running at http://localhost:" + AppConfig.PORT);
    }
}
