package Final;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class Main extends Application {

    // --- UPDATE THESE to match your MySQL setup ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/company_db";
    private static final String DB_USER = "root"; // your MySQL username
    private static final String DB_PASS = "Happy@2022"; // your MySQL password

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("FAH Company - Employment Application");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setHgap(10);
        grid.setVgap(10);

        // Company Logo
        String imagePath = "file:/C:/Users/meghl/logo.png";
        Image logo = new Image(imagePath);
        ImageView logoView = new ImageView(logo);
        logoView.setFitHeight(80);
        logoView.setPreserveRatio(true);
        grid.add(logoView, 0, 0, 2, 1);

        // Labels and controls
        Label lblFullName = new Label("Full Name:");
        TextField tfFullName = new TextField();
        tfFullName.setPromptText("Enter full name");

        Label lblAddress = new Label("Current Address:");
        TextArea taAddress = new TextArea();
        taAddress.setPrefRowCount(2);

        Label lblContact = new Label("Contact Number:");
        TextField tfContact = new TextField();
        tfContact.setPromptText("10 digits only");

        Label lblEducation = new Label("Highest Education:");
        ComboBox<String> cbEducation = new ComboBox<>();
        cbEducation.getItems().addAll("Masters", "Bachelors", "College Diploma");

        Label lblEmail = new Label("Email Address:");
        TextField tfEmail = new TextField();

        Label lblGender = new Label("Gender:");
        ToggleGroup genderGroup = new ToggleGroup();
        RadioButton rbMale = new RadioButton("Male");
        rbMale.setToggleGroup(genderGroup);
        RadioButton rbFemale = new RadioButton("Female");
        rbFemale.setToggleGroup(genderGroup);
        RadioButton rbOther = new RadioButton("Other");
        rbOther.setToggleGroup(genderGroup);

        HBox genderBox = new HBox(10, rbMale, rbFemale, rbOther);

        Label lblDateAvailable = new Label("Date Available:");
        DatePicker dpDate = new DatePicker();

        Label lblDesiredPosition = new Label("Desired Position:");
        TextField tfPosition = new TextField();

        Label lblDesiredSalary = new Label("Desired Salary:");
        TextField tfSalary = new TextField();
        tfSalary.setPromptText("e.g. 12345678.50");

        Label lblLegallyAuthorized = new Label("Legally Authorized to Work?");
        ToggleGroup authGroup = new ToggleGroup();
        RadioButton rbAuthYes = new RadioButton("Yes");
        rbAuthYes.setToggleGroup(authGroup);
        RadioButton rbAuthNo = new RadioButton("No");
        rbAuthNo.setToggleGroup(authGroup);
        HBox authBox = new HBox(10, rbAuthYes, rbAuthNo);

        Label lblRelatives = new Label("Relatives Working Here?");
        ToggleGroup relGroup = new ToggleGroup();
        RadioButton rbRelYes = new RadioButton("Yes");
        rbRelYes.setToggleGroup(relGroup);
        RadioButton rbRelNo = new RadioButton("No");
        rbRelNo.setToggleGroup(relGroup);
        HBox relBox = new HBox(10, rbRelYes, rbRelNo);

        Label lblRelativesExplain = new Label("If yes, explain:");
        TextArea taRelExplain = new TextArea();
        taRelExplain.setPrefRowCount(2);
        taRelExplain.setDisable(true);

        // Enable explanation only if "Yes" selected
        rbRelYes.setOnAction(e -> taRelExplain.setDisable(false));
        rbRelNo.setOnAction(e -> {
            taRelExplain.setDisable(true);
            taRelExplain.clear();
        });

        // **New: Agreement Text**
        Label lblAgreement = new Label(
                "By submitting this application, you agree\n" +
                        "to adhere to company policies and provide accurate\n" +
                        "information throughout the employment process."
        );
        lblAgreement.setWrapText(true);

        // **New: Applicant's Signature**
        Label lblSignature = new Label("Applicant's Signature:");
        TextField tfSignature = new TextField();
        tfSignature.setPromptText("Type your full name as signature");

        Button btnSubmit = new Button("Submit Application");

        // Place nodes in grid
        int row = 1;
        grid.add(lblFullName, 0, row);
        grid.add(tfFullName, 1, row++);

        grid.add(lblAddress, 0, row);
        grid.add(taAddress, 1, row++);

        grid.add(lblContact, 0, row);
        grid.add(tfContact, 1, row++);

        grid.add(lblEducation, 0, row);
        grid.add(cbEducation, 1, row++);

        grid.add(lblEmail, 0, row);
        grid.add(tfEmail, 1, row++);

        grid.add(lblGender, 0, row);
        grid.add(genderBox, 1, row++);

        grid.add(lblDateAvailable, 0, row);
        grid.add(dpDate, 1, row++);

        grid.add(lblDesiredPosition, 0, row);
        grid.add(tfPosition, 1, row++);

        grid.add(lblDesiredSalary, 0, row);
        grid.add(tfSalary, 1, row++);

        grid.add(lblLegallyAuthorized, 0, row);
        grid.add(authBox, 1, row++);

        grid.add(lblRelatives, 0, row);
        grid.add(relBox, 1, row++);

        grid.add(lblRelativesExplain, 0, row);
        grid.add(taRelExplain, 1, row++);

        // Add agreement text, span 2 columns
        grid.add(lblAgreement, 0, row++, 2, 1);

        // Add signature label and text field
        grid.add(lblSignature, 0, row);
        grid.add(tfSignature, 1, row++);

        // Submit button
        grid.add(btnSubmit, 1, row);

        // Validation and Submit action
        btnSubmit.setOnAction(e -> {
            try {
                if (!validateForm(tfFullName, tfContact, cbEducation, dpDate, tfSalary, tfSignature)) {
                    return;
                }

                // Insert into DB
                insertApplication(
                        tfFullName.getText().trim(),
                        taAddress.getText().trim(),
                        tfContact.getText().trim(),
                        cbEducation.getValue(),
                        tfEmail.getText().trim(),
                        ((RadioButton)genderGroup.getSelectedToggle()).getText(),
                        rbAuthYes.isSelected(),
                        rbRelYes.isSelected(),
                        taRelExplain.getText().trim(),
                        dpDate.getValue(),
                        tfPosition.getText().trim(),
                        tfSalary.getText().trim(),
                        tfSignature.getText().trim()
                );

                Alert alert = new Alert(AlertType.INFORMATION, "Application submitted successfully!");
                alert.showAndWait();
                clearForm(tfFullName, taAddress, tfContact, cbEducation, tfEmail, genderGroup,
                        dpDate, tfPosition, tfSalary, authGroup, relGroup, taRelExplain, tfSignature);

            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(AlertType.ERROR, "Error: " + ex.getMessage());
                alert.showAndWait();
            }
        });

        Scene scene = new Scene(grid, 600, 740);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private boolean validateForm(TextField fullName, TextField contact, ComboBox<String> education,
                                 DatePicker dateAvailable, TextField salary, TextField signature) {
        String name = fullName.getText().trim();
        String phone = contact.getText().trim();
        String salaryStr = salary.getText().trim();
        String sign = signature.getText().trim();

        if (name.isEmpty() || !name.matches("[a-zA-Z\\s]{1,50}")) {
            showAlert("Full Name must be alphabetic and up to 50 characters.");
            return false;
        }

        if (!phone.matches("\\d{10}")) {
            showAlert("Contact Number must be exactly 10 digits.");
            return false;
        }

        if (education.getValue() == null) {
            showAlert("Please select Highest Education.");
            return false;
        }

        if (dateAvailable.getValue() == null || dateAvailable.getValue().isBefore(LocalDate.now())) {
            showAlert("Please select a valid Date Available (not in the past).");
            return false;
        }

        if (!salaryStr.matches("\\d{1,8}(\\.\\d{1,2})?")) {
            showAlert("Salary must be up to 8 digits followed by optional 2 decimal digits (e.g. 12345678.50).");
            return false;
        }

        if (sign.isEmpty() || !sign.matches("[a-zA-Z\\s]{1,50}")) {
            showAlert("Applicant's Signature must be alphabetic and up to 50 characters.");
            return false;
        }

        return true;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR, message);
        alert.showAndWait();
    }

    private void insertApplication(String fullname, String address, String contact, String education, String email,
                                   String gender, boolean legallyAuthorized, boolean hasRelatives, String relativesExplain,
                                   LocalDate dateAvailable, String desiredPosition, String desiredSalary,
                                   String signature) throws SQLException {

        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        conn.setAutoCommit(false);

        try {
            String insertApplicant = "INSERT INTO ApplicantTable "
                    + "(fullname, current_address, contact_number, highest_education, email, gender, legally_authorized, has_relatives, relatives_explanation) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement psApplicant = conn.prepareStatement(insertApplicant, Statement.RETURN_GENERATED_KEYS);
            psApplicant.setString(1, fullname);
            psApplicant.setString(2, address);
            psApplicant.setString(3, contact);
            psApplicant.setString(4, education);
            psApplicant.setString(5, email);
            psApplicant.setString(6, gender);
            psApplicant.setBoolean(7, legallyAuthorized);
            psApplicant.setBoolean(8, hasRelatives);
            psApplicant.setString(9, relativesExplain.isEmpty() ? null : relativesExplain);

            psApplicant.executeUpdate();

            ResultSet rs = psApplicant.getGeneratedKeys();
            int applicantId = -1;
            if (rs.next()) {
                applicantId = rs.getInt(1);
            }

            String insertEmployment = "INSERT INTO EmploymentTable (applicant_id, available_date, desired_position, desired_salary) "
                    + "VALUES (?, ?, ?, ?)";

            PreparedStatement psEmployment = conn.prepareStatement(insertEmployment);
            psEmployment.setInt(1, applicantId);
            psEmployment.setDate(2, Date.valueOf(dateAvailable));
            psEmployment.setString(3, desiredPosition);
            psEmployment.setBigDecimal(4, new java.math.BigDecimal(desiredSalary));

            psEmployment.executeUpdate();

            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.close();
        }
    }

    private void clearForm(TextField fullName, TextArea address, TextField contact, ComboBox<String> education,
                           TextField email, ToggleGroup genderGroup, DatePicker dateAvailable, TextField position,
                           TextField salary, ToggleGroup authGroup, ToggleGroup relGroup, TextArea relExplain,
                           TextField signature) {
        fullName.clear();
        address.clear();
        contact.clear();
        education.setValue(null);
        email.clear();
        genderGroup.selectToggle(null);
        dateAvailable.setValue(null);
        position.clear();
        salary.clear();
        authGroup.selectToggle(null);
        relGroup.selectToggle(null);
        relExplain.clear();
        relExplain.setDisable(true);
        signature.clear();
    }
}
