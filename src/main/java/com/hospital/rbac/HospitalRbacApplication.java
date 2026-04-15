package com.hospital.rbac;

import com.hospital.rbac.util.SpringContext;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * HospitalRbacApplication — JavaFX Application entry point.
 *
 * Lifecycle:
 *   1. init()  → Bootstrap Spring Boot context silently
 *   2. start() → Load Login.fxml with Spring-managed controllers
 *   3. stop()  → Gracefully close Spring context on window close
 *
 * MVC Bridge: JavaFX controllers are Spring @Component beans, injected
 * via loader.setControllerFactory(springContext::getBean).
 */
public class HospitalRbacApplication extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        // Bootstrap Spring without a web server
        String[] args = getParameters().getRaw().toArray(new String[0]);
        springContext = SpringApplication.run(SpringConfig.class, args);
        SpringContext.setContext(springContext);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Login.fxml")
        );
        // Use Spring to instantiate FXML controllers (enables @Autowired injection)
        loader.setControllerFactory(springContext::getBean);

        Parent root = loader.load();
        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(
                getClass().getResource("/styles/styles.css").toExternalForm()
        );

        primaryStage.setTitle("Hospital RBAC System");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(550);
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (springContext != null) {
            springContext.close();
        }
    }
}
