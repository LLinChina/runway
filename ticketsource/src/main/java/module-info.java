module edu.bupt.ticketos {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;

    exports edu.bupt.ticketos.ticketsource;
    opens edu.bupt.ticketos.ticketsource.ui to javafx.fxml;
    opens edu.bupt.ticketos.model to javafx.base;
}
