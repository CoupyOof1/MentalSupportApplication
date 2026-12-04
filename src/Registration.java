import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class Registration {
    private Stage stage;
    private String TypeRegister; // Determining if the register for signing up admin or client

    //      CONSTRUCTOR
    public Registration(Stage stage, String Type) {
        this.stage = stage;
        this.TypeRegister = Type;
    }

    //      GENERATING AUTOMATIC ID
    private String generateID() throws IOException {
        Path path = Paths.get("src/data.csv");

        int highestID = 0;

        if (Files.exists(path)) {
            List<String> lines = Files .readAllLines(path);

            for (int i = 1; i < lines.size(); i++) {
                String[] values = lines.get(i).split(",");

                if (values.length > 0) {
                    String id = values[0].trim();

                    if (id.startsWith("A")) {
                        try {
                            int number = Integer.parseInt(id.substring(1));
                            highestID = Math.max(highestID, number);
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        }
        return String.format("A%03d", highestID+1);
    }

    //      SAVING ACCOUNTS
    private void registerAccount(String username, String password) {
        Path path = Paths.get("src/data.csv");

        //      [CHECKING FOR DUPLICATE USERNAMES]
        try {
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path);

                for (int i = 1; i < lines.size(); i++) {
                    String[] values = lines.get(i).split(",");
                    if (values.length > 1 && values[1].trim().equalsIgnoreCase(username)) {
                        throw new IOException("Username already exist.");
                    }
                }
            }

            //      <GENERATING ID>
            String userID = generateID();

            //      <CREATING NEW ACCOUNT>
            String[] accountdata = {
                    userID, username,
                    password, TypeRegister
            };


            //      <SAVING TO CSV>
            boolean newFile = !Files.exists(path) || Files.size(path) == 0;

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {

                if (newFile) {
                    writer.write("ID,Username,Password,Profession");
                    writer.newLine();
                } else if (Files.size(path) > 0) {
                    // CHECK WHETHER THE FILE ENDS WITH A NEWLINE
                    byte[] content = Files.readAllBytes(path);

                    byte lastByte = content[content.length - 1];

                    if (lastByte != '\n' && lastByte != '\r') {
                        writer.newLine();
                    }
                }

                writer.write(String.join(",", accountdata));
                writer.newLine();
            }

            System.out.println("Account registered successfully!");
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    //      DISPLAY SCREEN
    public void Show_Screen() {
        VBox Layout = new VBox(10);
        Layout.setPadding(new Insets(20));

        Label RegisterLabel = new Label("Register an account with us");

        //      [INPUT FIELDS]
        //      <USERNAME FIELD>
        Label Username_lbL = new Label("Enter a username"); // Label
        TextField Username_Field = new TextField();            // Field

        //      <PASSWORD FIELD>
        Label Password_lbL = new Label("Enter Password"); // Label
        TextField Password_Field = new TextField();          // Field

        //      <CONFIRM PASSWORD FIELD>
        Label CONPassword_lbL = new Label("Confirm Password"); // Label
        TextField CONPassword_Field = new TextField();            // Field

        //      REGISTER BUTTON
        Button Registerbtn = new Button("CREATE");
        Label StatusLabel = new Label();

        Registerbtn.setOnAction(e -> {

            String username = Username_Field.getText().trim();
            String password = Password_Field.getText();
            String confirmPassword = CONPassword_Field.getText();

            // CHECK EMPTY FIELDS
            if (username.isEmpty() ||
                    password.isEmpty() ||
                    confirmPassword.isEmpty()) {

                StatusLabel.setText("Please complete all fields.");
                return;
            }

            // CHECK PASSWORDS MATCH
            if (!password.equals(confirmPassword)) {
                StatusLabel.setText("Passwords do not match!");
                return;
            }

            // SAVE ACCOUNT
            try {
                registerAccount(username, password);

                StatusLabel.setText("Account created successfully!");

                Username_Field.clear();
                Password_Field.clear();
                CONPassword_Field.clear();

            } catch (RuntimeException ex) {
                StatusLabel.setText(ex.getMessage());
            }
        });

        //      [ADDING ELEMENTS]
        Layout.getChildren().addAll(
                RegisterLabel,
                Username_lbL, Username_Field,
                Password_lbL, Password_Field,
                CONPassword_lbL, CONPassword_Field,
                Registerbtn,
                StatusLabel
        );                                                        // Adding all UI elements
        Scene RegisterScene = new Scene(Layout, 800, 500); // Determining layout

        stage.setScene(RegisterScene);
    }
}
