import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main extends Application {

    // Helper method to read vertical "Key, Value" CSVs into a Map
    public static Map<String, String> readKeyValueCsv(String fileName) {
        Map<String, String> data = new HashMap<>();
        Path path = Paths.get(fileName);

        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                if (line.contains(",")) {
                    String[] parts = line.split(",", 2);
                    // trim() removes any accidental spaces like " Tom"
                    data.put(parts[0].trim(), parts[1].trim());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return data;
    }

    public static void saveToCsv(String fileName, String[] rowData) {
        Path path = Paths.get(fileName);
        String line = String.join(",", rowData);

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Account Login");

        //      LOGIN SCREEN
        VBox loginLayout = new VBox(10);
        loginLayout.setPadding(new Insets(20));

        Label userLabel = new Label("Username:");
        TextField userField = new TextField();

        Label passLabel = new Label("Password:");
        PasswordField passField = new PasswordField();

        Button loginBtn = new Button("Login");
        Label statusLabel = new Label();

        loginLayout.getChildren().addAll(userLabel, userField, passLabel, passField, loginBtn, statusLabel);
        Scene loginScene = new Scene(loginLayout, 800, 500);

        //      LOGIN BUTTON LOGIC
        loginBtn.setOnAction(e -> {
            Map<String, String> userData = readKeyValueCsv("src/data.csv");

            String savedUser = userData.get("Username");
            String savedPass = userData.get("Password");
            String userId = userData.get("ID");
            String profession = userData.get("Profession");

            if (userField.getText().equals(savedUser) && passField.getText().equals(savedPass)) {
                // Move to security questions screen if login succeeds
                showSecurityQuestions(stage, userId, profession, savedUser);
            } else {
                statusLabel.setText("Invalid username or password.");
            }
        });

        stage.setScene(loginScene);
        stage.show();
    }

    //      SECURITY QUESTIONS SCREEN
    private void showSecurityQuestions(Stage stage, String userId, String profession, String username) {
        VBox questionLayout = new VBox(10);
        questionLayout.setPadding(new Insets(20));

        Label welcomeLabel = new Label("Welcome! ID: " + userId + " (" + profession + ")");
        Label q1Label = new Label("Question 1: What (town/city) did you spend most of your youth in?");
        TextField q1Field = new TextField();

        Label q2Label = new Label("Question 2: What is your favourite movie?");
        TextField q2Field = new TextField();

        Label q3Label = new Label("Question 3: What is your pet's name?");
        TextField q3Field = new TextField();

        Button verifyBtn = new Button("VERIFY");
        Label resultLabel = new Label();

        verifyBtn.setOnAction(e -> {
            Map<String, String> answerData = readKeyValueCsv("src/valid_db.csv");

            // Check that the User_ID matches and all 3 answers match
            boolean idMatches = userId.equals(answerData.get("User_ID"));
            boolean a1Matches = q1Field.getText().equalsIgnoreCase(answerData.get("Answer_1"));
            boolean a2Matches = q2Field.getText().equalsIgnoreCase(answerData.get("Answer_2"));
            boolean a3Matches = q3Field.getText().equalsIgnoreCase(answerData.get("Answer_3"));

            if (idMatches && a1Matches && a2Matches && a3Matches) {
                ForumScreen forum = new ForumScreen(stage,userId,username);

                forum.Show_Forum();
            } else {
                resultLabel.setText("One or more answers are incorrect.");
            }
        });

        questionLayout.getChildren().addAll(
                welcomeLabel, q1Label, q1Field, q2Label, q2Field, q3Label, q3Field, verifyBtn, resultLabel
        );

        Scene questionScene = new Scene(questionLayout, 800, 500);
        stage.setScene(questionScene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
