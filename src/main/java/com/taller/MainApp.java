package com.taller;

import com.taller.model.Vehiculo;
import com.taller.model.Repuesto;
import com.taller.repository.VehiculoRepository;
import com.taller.repository.RepuestoRepository; // Asegúrate de crear esta clase
import com.taller.repository.databaseManager;
import com.taller.service.TallerService;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    private BorderPane root;
    private TallerService tallerService = new TallerService();
    private VehiculoRepository vehiculoRepo = new VehiculoRepository();
    private RepuestoRepository repuestoRepo = new RepuestoRepository();

    @Override
    public void start(Stage stage) {
        stage.setTitle("GreenGlam DMS v1.0 - Gestión Integral de Taller");

        root = new BorderPane();

        // --- 1. MENÚ LATERAL (SIDEBAR) ---
        VBox sideMenu = new VBox(15);
        sideMenu.setPadding(new Insets(25, 15, 25, 15));
        sideMenu.setPrefWidth(260);
        sideMenu.setStyle("-fx-background-color: #2c3e50;");

        Label lblLogo = new Label("GREENGLAM\n  AUTOMOTRIZ");
        lblLogo.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 0 0 30 0;");

        Button btnNuevaOrden = new Button("📝 NUEVA ORDEN");
        Button btnVehiculos = new Button("🚗 VEHÍCULOS / CLIENTES");
        Button btnStock = new Button("📦 STOCK DE REPUESTOS");

        // Estilo para botones del menú
        String btnStyle = "-fx-background-color: transparent; -fx-text-fill: white; -fx-alignment: CENTER_LEFT; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 10;";
        for (Button b : new Button[]{btnNuevaOrden, btnVehiculos, btnStock}) {
            b.setStyle(btnStyle);
            b.setMaxWidth(Double.MAX_VALUE);
        }

        sideMenu.getChildren().addAll(lblLogo, btnNuevaOrden, btnVehiculos, btnStock);
        root.setLeft(sideMenu);

        // --- 2. LÓGICA DE NAVEGACIÓN ---
        btnNuevaOrden.setOnAction(e -> root.setCenter(vistaNuevaOrden()));
        btnVehiculos.setOnAction(e -> root.setCenter(vistaGestionVehiculos()));
        btnStock.setOnAction(e -> root.setCenter(vistaStockRepuestos()));

        // Vista inicial por defecto
        root.setCenter(vistaNuevaOrden());

        Scene scene = new Scene(root, 1250, 850);
        try {
            scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("⚠️ Nota: style.css no encontrado.");
        }

        stage.setScene(scene);
        stage.show();
    }

    // --- VISTA: NUEVA ORDEN DE TRABAJO ---
    private ScrollPane vistaNuevaOrden() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(30));

        // Encabezado del Taller
        VBox header = new VBox(5);
        header.setAlignment(Pos.CENTER);
        Label tNombre = new Label("GREENGLAM AUTOMOTRIZ");
        tNombre.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
        Label tInfo = new Label("Río Cuarto, Córdoba | Tel: 358-4567890 | CUIT: 20-XXXXXXXX-1");
        header.getChildren().addAll(tNombre, tInfo, new Separator());

        // Datos del Cliente (DNI, Teléfono, Correo)
        GridPane gridC = new GridPane();
        gridC.setHgap(15); gridC.setVgap(10);
        TextField txtNom = new TextField(); TextField txtApe = new TextField();
        TextField txtDni = new TextField(); TextField txtCel = new TextField();
        gridC.addRow(0, new Label("Nombre:"), txtNom, new Label("Apellido:"), txtApe);
        gridC.addRow(1, new Label("DNI:"), txtDni, new Label("Celular/Tel:"), txtCel);
        TitledPane tpC = new TitledPane("INFORMACIÓN DEL CLIENTE", gridC); tpC.setCollapsible(false);

        // Datos del Vehículo
        GridPane gridV = new GridPane();
        gridV.setHgap(15); gridV.setVgap(10);
        TextField txtPat = new TextField(); TextField txtMod = new TextField(); TextField txtKm = new TextField();
        gridV.addRow(0, new Label("Patente:"), txtPat, new Label("Modelo:"), txtMod);
        gridV.addRow(1, new Label("KM actual:"), txtKm);
        TitledPane tpV = new TitledPane("INFORMACIÓN DEL VEHÍCULO", gridV); tpV.setCollapsible(false);

        // Trabajo y Diagnóstico
        VBox vbTrabajo = new VBox(10);
        TextArea txtServicio = new TextArea(); txtServicio.setPromptText("Descripción del servicio solicitado...");
        txtServicio.setPrefHeight(80);
        vbTrabajo.getChildren().addAll(new Label("Intervenciones / Solicitud del Cliente:"), txtServicio);
        TitledPane tpS = new TitledPane("DETALLE DEL SERVICIO", vbTrabajo); tpS.setCollapsible(false);

        // Cláusulas de Autorización
        Label lblClausulas = new Label(
                "AUTORIZACIÓN Y CLÁUSULAS: El cliente autoriza la revisión y reparación detallada del vehículo. " +
                        "El taller no se responsabiliza por objetos dejados en el vehículo. Los trabajos poseen garantía según lo acordado. " +
                        "El vehículo podrá ser probado para verificación del trabajo realizado. Declaro que los datos son correctos."
        );
        lblClausulas.setWrapText(true);
        lblClausulas.setStyle("-fx-font-size: 11px; -fx-text-fill: #636e72; -fx-border-color: #dfe6e9; -fx-padding: 10;");

        Button btnGuardar = new Button("💾 GENERAR ORDEN DE SERVICIO");
        btnGuardar.setId("btn-orden");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setPadding(new Insets(12));

        btnGuardar.setOnAction(e -> {
            try {
                tallerService.generarOrdenCompleta(txtNom.getText(), txtApe.getText(), txtCel.getText(),
                        txtPat.getText(), txtMod.getText(), Integer.parseInt(txtKm.getText()), txtServicio.getText());
                mostrarAlerta("Éxito", "Orden de Trabajo generada correctamente.");
            } catch (Exception ex) {
                mostrarAlerta("Error", "Verifique los datos (Kilometraje debe ser un número).");
            }
        });

        container.getChildren().addAll(header, tpC, tpV, tpS, lblClausulas, btnGuardar);
        ScrollPane sp = new ScrollPane(container);
        sp.setFitToWidth(true);
        return sp;
    }

    // --- VISTA: GESTIÓN DE VEHÍCULOS ---
    private VBox vistaGestionVehiculos() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));

        Label title = new Label("🚗 VEHÍCULOS Y CLIENTES REGISTRADOS");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        HBox buscador = new HBox(10);
        TextField txtFiltro = new TextField(); txtFiltro.setPromptText("Buscar por Patente, Modelo o Dueño...");
        txtFiltro.setPrefWidth(400);
        Button btnBuscar = new Button("🔍 Buscar");
        buscador.getChildren().addAll(txtFiltro, btnBuscar);

        TableView<Vehiculo> tabla = new TableView<>();
        TableColumn<Vehiculo, String> colPat = new TableColumn<>("Patente");
        colPat.setCellValueFactory(new PropertyValueFactory<>("patente"));
        TableColumn<Vehiculo, String> colMod = new TableColumn<>("Modelo");
        colMod.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        TableColumn<Vehiculo, String> colDue = new TableColumn<>("Dueño");
        colDue.setCellValueFactory(new PropertyValueFactory<>("nombreDuenio"));

        tabla.getColumns().addAll(colPat, colMod, colDue);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        btnBuscar.setOnAction(e -> tabla.setItems(FXCollections.observableArrayList(vehiculoRepo.buscarAvanzado(txtFiltro.getText()))));
        tabla.setItems(FXCollections.observableArrayList(vehiculoRepo.buscarAvanzado("")));

        layout.getChildren().addAll(title, buscador, tabla);
        return layout;
    }

    // --- VISTA: STOCK DE REPUESTOS ---
    private VBox vistaStockRepuestos() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));

        Label title = new Label("📦 CONTROL DE STOCK Y REPUESTOS");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TableView<Repuesto> tabla = new TableView<>();
        TableColumn<Repuesto, String> colNom = new TableColumn<>("Repuesto");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        TableColumn<Repuesto, String> colMar = new TableColumn<>("Marca");
        colMar.setCellValueFactory(new PropertyValueFactory<>("marca"));
        TableColumn<Repuesto, Integer> colStk = new TableColumn<>("Cantidad");
        colStk.setCellValueFactory(new PropertyValueFactory<>("stock"));

        tabla.getColumns().addAll(colNom, colMar, colStk);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        layout.getChildren().addAll(title, tabla);
        return layout;
    }

    private void mostrarAlerta(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t); a.setHeaderText(null); a.setContentText(m);
        a.showAndWait();
    }

    public static void main(String[] args) {
        databaseManager.inicializarDB();
        launch(args);
    }
}