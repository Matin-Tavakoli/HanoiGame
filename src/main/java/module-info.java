module org.example.hanoigmaee {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.hanoigmaee to javafx.fxml;
    exports org.example.hanoigmaee;
}