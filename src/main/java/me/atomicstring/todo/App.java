package me.atomicstring.todo;

import com.zaxxer.hikari.HikariDataSource;
import gg.jte.CodeResolver;
import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.TemplateOutput;
import gg.jte.output.StringOutput;
import gg.jte.resolve.DirectoryCodeResolver;
import gg.jte.resolve.ResourceCodeResolver;
import io.javalin.Javalin;
import me.atomicstring.todo.dao.PostDao;
import me.atomicstring.todo.data.Post;
import org.jdbi.v3.core.ConnectionException;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Scanner;

public class App {

    public static Logger logger = LoggerFactory.getLogger(App.class);
    public static Jdbi jdbi;
    public static TemplateEngine templateEngine = TemplateEngine.createPrecompiled(ContentType.Html);

    public static void main(String[] args) {
        String username = System.getenv("POSTGRES_USR");
        String dbname = System.getenv("POSTGRES_DB");
        String password = System.getenv("POSTGRES_PSW");

        System.out.println(username);
        System.out.println(password);
        System.out.println(dbname);
        HikariDataSource ds = DataSourceFactory.createDataSource(username, password, dbname);

        jdbi = Jdbi.create(ds);
        jdbi.installPlugin(new SqlObjectPlugin());

        createDbTables();

        Javalin app = Javalin.create(config -> {
            config.staticFiles.enableWebjars();
            config.requestLogger.http((ctx, ms) -> {
				logger.info("{} took {}", ctx.path(), ms);
            });
        });

        handleRoutes(app, jdbi);
        handleExceptions(app);

        app.start(8000);
    }

    private static void createDbTables() {
		jdbi.useHandle(handle -> {
            try (Scanner scanner = new Scanner(App.class.getResourceAsStream("/schema.sql"), StandardCharsets.UTF_8.name())) {
                scanner.useDelimiter("\\A");
                if(!scanner.hasNext())
                    return;
                String schemaSql = scanner.next();
                for(String statement: schemaSql.split(";")) {
                    String trimmed = statement.trim();
                    if(!trimmed.isEmpty()) {
                        handle.execute(trimmed);
                    }
                }
            }
        });
	}

    private static void handleRoutes(Javalin app, Jdbi jdbi) {
        PostDao postDao = jdbi.onDemand(PostDao.class);
        app.get("/", ctx -> {
            TemplateOutput output = new StringOutput();
            templateEngine.render("index.jte", postDao.getAllPosts(), output);
            ctx.html(output.toString());
        });
        app.post("/", ctx -> {
           String user = ctx.formParam("user");
           String content = ctx.formParam("content");

           Post newPost = new Post();
           newPost.setUsername(user);
           newPost.setContent(content);

            postDao.insertPost(newPost);
            ctx.redirect("/");
        });
    }

    private static void handleExceptions(Javalin app) {
        app.exception(ConnectionException.class, (e, ctx) -> {
            ctx.status(500).result("Could not obtain connection");
        });
	}

}