module com.example.motorsureft {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires org.slf4j;

    opens com.example.motorsureft to javafx.fxml;
    exports com.example.motorsureft;
}