import UI.Console.ApplicationUI;
import bootstrap.Bootstrap;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Main application class that handles data loading and validation.
 */
public class Main {
    
    /**
     * The entry point of application.
     *
     * @param args the input arguments
     */
    public static void main(String[] args) throws SQLException, IOException {
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.run();

        ApplicationUI appUI = new ApplicationUI();
        appUI.run();
    }
}