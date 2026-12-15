module com.example.motorsureft {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.motorsureft to javafx.fxml;
    exports com.example.motorsureft;
}