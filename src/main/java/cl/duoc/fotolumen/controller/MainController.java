package cl.duoc.fotolumen.controller;

import cl.duoc.fotolumen.dao.ReservaDAO;
import cl.duoc.fotolumen.dao.PersistenciaException;
import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.model.Producto;
import cl.duoc.fotolumen.model.Retrato;
import cl.duoc.fotolumen.model.Cliente;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;


import java.util.Locale;

public class MainController {
    private final ReservaDAO dao = new
            cl.duoc.fotolumen.dao.ReservaMySQLDAO();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");


}
