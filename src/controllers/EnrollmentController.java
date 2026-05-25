package controllers;

import dao.EnrollmentDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Enrollment;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class EnrollmentController implements Initializable {

    @FXML private TableView<Enrollment> tableView;
    @FXML private TableColumn<Enrollment, Integer> colId;
    @FXML private TableColumn<Enrollment, Integer> colStudentId;
    @FXML private TableColumn<Enrollment, String> colStudentName;
    @FXML private TableColumn<Enrollment, Integer> colCourseId;
    @FXML private TableColumn<Enrollment, String> colCourseName;
    @FXML private TableColumn<Enrollment, LocalDate> colDate;
    
    @FXML private ComboBox<EnrollmentDAO.StudentItem> studentCombo;
    @FXML private ComboBox<EnrollmentDAO.CourseItem> courseCombo;
    @FXML private DatePicker datePicker;
    @FXML private TextField searchField;
    @FXML private Label statusLabel;
    
    private EnrollmentDAO dao;
    private ObservableList<Enrollment> enrollmentList;
    private Enrollment selectedEnrollment;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dao = new EnrollmentDAO();
        
        colId.setCellValueFactory(new PropertyValueFactory<>("enrollmentId"));
        colStudentId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        colStudentName.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        colCourseId.setCellValueFactory(new PropertyValueFactory<>("courseId"));
        colCourseName.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("enrollmentDate"));
        
        loadTableData();
        loadComboBoxes();
        
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                selectedEnrollment = selected;
                populateForm(selected);
            }
        });
    }
    
    private void loadTableData() {
        List<Enrollment> list = dao.findAll();
        enrollmentList = FXCollections.observableArrayList(list);
        tableView.setItems(enrollmentList);
        updateStatusLabel("Total: " + enrollmentList.size() + " enrollments", "#27ae60");
    }
    
    private void loadComboBoxes() {
        studentCombo.getItems().clear();
        courseCombo.getItems().clear();
        
        for (models.Student s : dao.getAllStudents()) {
            studentCombo.getItems().add(new EnrollmentDAO.StudentItem(s.getStudentId(), s.getName()));
        }
        
        for (models.Course c : dao.getAllCourses()) {
            courseCombo.getItems().add(new EnrollmentDAO.CourseItem(c.getCourseId(), c.getCourseName()));
        }
        
        datePicker.setValue(LocalDate.now());
    }
    
    private void populateForm(Enrollment e) {
        for (EnrollmentDAO.StudentItem s : studentCombo.getItems()) {
            if (s.getId() == e.getStudentId()) {
                studentCombo.setValue(s);
                break;
            }
        }
        for (EnrollmentDAO.CourseItem c : courseCombo.getItems()) {
            if (c.getId() == e.getCourseId()) {
                courseCombo.setValue(c);
                break;
            }
        }
        datePicker.setValue(e.getEnrollmentDate());
    }
    
    private void clearForm() {
        studentCombo.setValue(null);
        courseCombo.setValue(null);
        datePicker.setValue(LocalDate.now());
        selectedEnrollment = null;
        tableView.getSelectionModel().clearSelection();
    }
    
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void updateStatusLabel(String message, String color) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px;");
    }
    
    @FXML
    private void handleView(ActionEvent event) {
        loadTableData();
        updateStatusLabel("✅ All enrollments loaded.", "#27ae60");
    }
    
    @FXML
    private void handleAdd(ActionEvent event) {
        EnrollmentDAO.StudentItem student = studentCombo.getValue();
        EnrollmentDAO.CourseItem course = courseCombo.getValue();
        LocalDate date = datePicker.getValue();
        
        if (student == null || course == null || date == null) {
            showAlert("Validation Error", "Please fill all fields.", Alert.AlertType.ERROR);
            return;
        }
        
        if (dao.insert(student.getId(), course.getId(), date)) {
            loadTableData();
            clearForm();
            updateStatusLabel("✅ Enrollment added successfully!", "#27ae60");
            showAlert("Success", "Enrollment added successfully!", Alert.AlertType.INFORMATION);
        } else {
            updateStatusLabel("❌ Duplicate enrollment!", "#e74c3c");
            showAlert("Duplicate Error", "Student already enrolled in this course.", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleUpdate(ActionEvent event) {
        if (selectedEnrollment == null) {
            showAlert("No Selection", "Please select an enrollment to update.", Alert.AlertType.WARNING);
            return;
        }
        
        EnrollmentDAO.StudentItem student = studentCombo.getValue();
        EnrollmentDAO.CourseItem course = courseCombo.getValue();
        LocalDate date = datePicker.getValue();
        
        if (student == null || course == null || date == null) {
            showAlert("Validation Error", "Please fill all fields.", Alert.AlertType.ERROR);
            return;
        }
        
        if (dao.update(selectedEnrollment.getEnrollmentId(), student.getId(), course.getId(), date)) {
            loadTableData();
            clearForm();
            updateStatusLabel("✅ Enrollment updated successfully!", "#27ae60");
            showAlert("Success", "Enrollment updated successfully!", Alert.AlertType.INFORMATION);
        }
    }
    
    @FXML
    private void handleDelete(ActionEvent event) {
        if (selectedEnrollment == null) {
            showAlert("No Selection", "Please select an enrollment to delete.", Alert.AlertType.WARNING);
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Enrollment");
        confirm.setContentText("Are you sure?");
        Optional<ButtonType> result = confirm.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            dao.delete(selectedEnrollment.getEnrollmentId());
            loadTableData();
            clearForm();
            updateStatusLabel("🗑️ Enrollment deleted successfully!", "#e74c3c");
        }
    }
    
    @FXML
    private void handleClear(ActionEvent event) {
        clearForm();
        updateStatusLabel("Form cleared.", "#95a5a6");
    }
    @FXML
private void handleSearch(ActionEvent event) {
    String keyword = searchField.getText().trim().toLowerCase();
    
    if (keyword.isEmpty()) {
        loadTableData();
        updateStatusLabel("All enrollments loaded.", "#27ae60");
        return;
    }
    
    List<Enrollment> allEnrollments = dao.findAll();
    List<Enrollment> filtered = allEnrollments.stream()
            .filter(e -> e.getStudentName().toLowerCase().contains(keyword) ||
                         e.getCourseName().toLowerCase().contains(keyword))
            .collect(java.util.stream.Collectors.toList());
    
    tableView.setItems(FXCollections.observableArrayList(filtered));
    updateStatusLabel("🔍 Found " + filtered.size() + " results for '" + keyword + "'", "#3498db");
    
    if (filtered.isEmpty()) {
        updateStatusLabel("❌ No results found for '" + keyword + "'", "#e74c3c");
    }
}
}