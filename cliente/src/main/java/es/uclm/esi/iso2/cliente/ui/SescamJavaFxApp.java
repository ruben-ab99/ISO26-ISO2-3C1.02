package es.uclm.esi.iso2.cliente.ui;

import es.uclm.esi.iso2.cliente.admin.AdminSistemaControlador;
import es.uclm.esi.iso2.cliente.admision.AdmisionCitasControlador;
import es.uclm.esi.iso2.cliente.medico.MedicoClinicoControlador;
import es.uclm.esi.iso2.cliente.paciente.PortalPacienteCitasControlador;
import es.uclm.esi.iso2.cliente.paciente.PortalPacienteServiciosControlador;
import es.uclm.sescam.contratos.agendas.AgendaDiariaDTO;
import es.uclm.sescam.contratos.agendas.IGestorAgendasService;
import es.uclm.sescam.contratos.agendas.TramoHorarioDTO;
import es.uclm.sescam.contratos.analitica.EstadisticasGlobalesDTO;
import es.uclm.sescam.contratos.analitica.EstadisticasSolicitudesDTO;
import es.uclm.sescam.contratos.analitica.IEstadisticasGlobalesService;
import es.uclm.sescam.contratos.analitica.IEstadisticasSolicitudesService;
import es.uclm.sescam.contratos.analitica.IInformesOperativosService;
import es.uclm.sescam.contratos.analitica.InformeOperativoDTO;
import es.uclm.sescam.contratos.catalogo.ICatalogoPruebasService;
import es.uclm.sescam.contratos.catalogo.IConfiguracionSistemaService;
import es.uclm.sescam.contratos.catalogo.ParametroSistemaDTO;
import es.uclm.sescam.contratos.catalogo.TipoPruebaDTO;
import es.uclm.sescam.contratos.citacion.CitaDTO;
import es.uclm.sescam.contratos.citacion.IGestionCitasService;
import es.uclm.sescam.contratos.citacion.IGestorCitasPacienteService;
import es.uclm.sescam.contratos.citacion.INotificacionesService;
import es.uclm.sescam.contratos.citacion.NotificacionDTO;
import es.uclm.sescam.contratos.historial.HistorialPruebaDTO;
import es.uclm.sescam.contratos.historial.IHistorialPruebasService;
import es.uclm.sescam.contratos.informes.EstudioImagenDTO;
import es.uclm.sescam.contratos.informes.IInformesImagenesService;
import es.uclm.sescam.contratos.informes.IRegistroPruebaService;
import es.uclm.sescam.contratos.informes.InformeDTO;
import es.uclm.sescam.contratos.informes.RegistroPruebaDTO;
import es.uclm.sescam.contratos.portal.EncuestaSatisfaccionDTO;
import es.uclm.sescam.contratos.portal.IComunicacionPacienteService;
import es.uclm.sescam.contratos.portal.IncidenciaPacienteDTO;
import es.uclm.sescam.contratos.prescripciones.IPrescripcionSeguimientoService;
import es.uclm.sescam.contratos.prescripciones.ISolicitudPruebaService;
import es.uclm.sescam.contratos.prescripciones.PrescripcionSeguimientoDTO;
import es.uclm.sescam.contratos.prescripciones.SolicitudPruebaDTO;
import es.uclm.sescam.contratos.security.AuditLogDTO;
import es.uclm.sescam.contratos.security.IGestorAuditoriaService;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SescamJavaFxApp extends Application {

    private final ObservableList<CitaDTO> citasObservable = FXCollections.observableArrayList();
    private final ObservableList<SolicitudPruebaDTO> solicitudesObservable = FXCollections.observableArrayList();
    private final ObservableList<IncidenciaPacienteDTO> incidenciasObservable = FXCollections.observableArrayList();
    private final ObservableList<ParametroSistemaDTO> parametrosObservable = FXCollections.observableArrayList();

    private PortalPacienteCitasControlador pacienteCitasCtrl;
    private PortalPacienteServiciosControlador pacienteServiciosCtrl;
    private MedicoClinicoControlador medicoCtrl;
    private AdmisionCitasControlador admisionCtrl;
    private AdminSistemaControlador adminCtrl;

    private StackPane contentArea;
    private Label lblFooterStatus;
    private final List<Button> navButtons = new ArrayList<>();

    private Node vistaPaciente;
    private Node vistaMedico;
    private Node vistaAdmision;
    private Node vistaAdmin;

    // KPIs dinámicos
    private Label kpiPacCitas;
    private Label kpiPacIncidencias;
    private Label kpiMedSolicitudes;
    private Label kpiMedUrgentes;
    private Label kpiMedEspera;
    private Label kpiAdmOcupacion;
    private Label kpiAdmEspera;
    private Label kpiAdmCitas;
    private Label kpiAdminParams;

    @Override
    public void start(Stage primaryStage) {
        inicializarControladoresConContratos();

        vistaPaciente = construirVistaPaciente();
        vistaMedico = construirVistaMedico();
        vistaAdmision = construirVistaAdmision();
        vistaAdmin = construirVistaAdministrador();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        // 1. Cabecera corporativa SESCAM
        root.setTop(construirHeader());

        // 2. Barra lateral de navegación por perfil
        root.setLeft(construirSidebar());

        // 3. Área central de contenido
        contentArea = new StackPane(vistaPaciente);
        contentArea.setPadding(new Insets(20));
        root.setCenter(contentArea);

        // 4. Barra de estado inferior
        root.setBottom(construirFooter());

        Scene scene = new Scene(root, 1180, 740);
        scene.getStylesheets().add(generarHojaEstilosDataUri());

        primaryStage.setTitle("SESCAM · Plataforma de Gestión de Radiodiagnóstico (v1.0.0)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox construirHeader() {
        Label badgeLogo = new Label("SESCAM");
        badgeLogo.getStyleClass().add("header-logo-badge");

        Label titulo = new Label("Servicio de Radiodiagnóstico");
        titulo.getStyleClass().add("header-title");

        Label subtitulo = new Label("Plataforma Clínica RIS / PACS · Arquitectura Desacoplada");
        subtitulo.getStyleClass().add("header-subtitle");

        VBox brandBox = new VBox(2, titulo, subtitulo);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblPerfil = new Label("Perfil SSO:");
        lblPerfil.getStyleClass().add("header-label");

        ComboBox<String> selectorRol = new ComboBox<>();
        selectorRol.getItems().addAll(
                "PACIENTE (PAC-01)",
                "MÉDICO (MED-01)",
                "ADMISIÓN (ADM-01)",
                "ADMINISTRADOR (ADMIN-01)"
        );
        selectorRol.getSelectionModel().selectFirst();
        selectorRol.getStyleClass().add("header-combo");

        Label pillSso = new Label("● SSO Activo");
        pillSso.getStyleClass().add("sso-pill");

        selectorRol.setOnAction(e -> {
            int idx = selectorRol.getSelectionModel().getSelectedIndex();
            cambiarVista(idx);
            notificarEstado("Sesión SSO conmutada a " + selectorRol.getValue(), false);
        });

        HBox header = new HBox(14, badgeLogo, brandBox, spacer, lblPerfil, selectorRol, pillSso);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 22, 14, 22));
        header.getStyleClass().add("top-header");
        return header;
    }

    private VBox construirSidebar() {
        Label secMenu = new Label("MÓDULOS ASISTENCIALES");
        secMenu.getStyleClass().add("sidebar-section");

        Button btnPac = crearBotonMenu("Portal del Paciente", "Citas, catálogo e incidencias", 0);
        Button btnMed = crearBotonMenu("Área Médica", "Prescripción y estadísticas", 1);
        Button btnAdm = crearBotonMenu("Admisión y Agendas", "Citación e informes operativos", 2);
        Button btnAdmin = crearBotonMenu("Administración", "Parámetros SLA y exportación", 3);

        navButtons.addAll(List.of(btnPac, btnMed, btnAdm, btnAdmin));
        seleccionarBotonMenu(0);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox infoCard = new VBox(4,
                new Label("Release v1.0.0 · ItN"),
                new Label("Contratos: es.uclm.sescam"),
                new Label("Acoplamiento servidor: 0%")
        );
        infoCard.getStyleClass().add("sidebar-info-card");
        infoCard.getChildren().forEach(n -> n.getStyleClass().add("sidebar-info-text"));

        VBox sidebar = new VBox(10, secMenu, btnPac, btnMed, btnAdm, btnAdmin, spacer, infoCard);
        sidebar.setPrefWidth(245);
        sidebar.setPadding(new Insets(20, 14, 18, 14));
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private Button crearBotonMenu(String titulo, String subtitulo, int index) {
        Label lblT = new Label(titulo);
        lblT.getStyleClass().add("nav-title");
        Label lblS = new Label(subtitulo);
        lblS.getStyleClass().add("nav-sub");

        VBox content = new VBox(2, lblT, lblS);
        Button btn = new Button();
        btn.setGraphic(content);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-btn");
        btn.setOnAction(e -> cambiarVista(index));
        return btn;
    }

    private void cambiarVista(int index) {
        seleccionarBotonMenu(index);
        switch (index) {
            case 0 -> contentArea.getChildren().setAll(vistaPaciente);
            case 1 -> contentArea.getChildren().setAll(vistaMedico);
            case 2 -> contentArea.getChildren().setAll(vistaAdmision);
            case 3 -> contentArea.getChildren().setAll(vistaAdmin);
            default -> { }
        }
    }

    private void seleccionarBotonMenu(int activeIndex) {
        for (int i = 0; i < navButtons.size(); i++) {
            Button b = navButtons.get(i);
            b.getStyleClass().remove("nav-btn-active");
            if (i == activeIndex) {
                b.getStyleClass().add("nav-btn-active");
            }
        }
    }

    private HBox construirFooter() {
        lblFooterStatus = new Label("Sistema listo · Conectado a controladores desacoplados del módulo cliente.");
        lblFooterStatus.getStyleClass().add("footer-text");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblHospital = new Label("SESCAM · Castilla-La Mancha · ISO-II");
        lblHospital.getStyleClass().add("footer-right");

        HBox footer = new HBox(10, lblFooterStatus, spacer, lblHospital);
        footer.setPadding(new Insets(8, 20, 8, 20));
        footer.getStyleClass().add("footer-bar");
        return footer;
    }

    private void notificarEstado(String mensaje, boolean esError) {
        lblFooterStatus.setText((esError ? "⚠ " : "✓ ") + mensaje);
        lblFooterStatus.setStyle(esError
                ? "-fx-text-fill: #DC2626; -fx-font-weight: bold;"
                : "-fx-text-fill: #005F6B; -fx-font-weight: bold;");
    }

    // =========================================================================
    // VISTA 1: PORTAL DEL PACIENTE
    // =========================================================================
    private Node construirVistaPaciente() {
        kpiPacCitas = new Label(String.valueOf(citasObservable.size()));
        Label kpiCatalogo = new Label(String.valueOf(pacienteServiciosCtrl.consultarCatalogoActivo().size()));
        kpiPacIncidencias = new Label(String.valueOf(incidenciasObservable.size()));

        HBox kpiRow = new HBox(16,
                crearKpiCard("CITAS PROGRAMADAS", kpiPacCitas, "Próximas citas en agenda", "#006B6E"),
                crearKpiCard("CATÁLOGO ACTIVO", kpiCatalogo, "Pruebas diagnósticas SESCAM", "#0284C7"),
                crearKpiCard("INCIDENCIAS ABIERTAS", kpiPacIncidencias, "Comunicaciones registradas", "#D97706")
        );

        // Tabla de citas
        TableView<CitaDTO> tablaCitas = new TableView<>(citasObservable);
        tablaCitas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablaCitas.setPrefHeight(200);

        TableColumn<CitaDTO, String> colId = new TableColumn<>("ID Cita");
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCitaId()));

        TableColumn<CitaDTO, String> colPrueba = new TableColumn<>("Prueba");
        colPrueba.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoPrueba()));

        TableColumn<CitaDTO, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getFecha())));

        TableColumn<CitaDTO, String> colFranja = new TableColumn<>("Franja Horaria");
        colFranja.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFranjaHoraria()));

        TableColumn<CitaDTO, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colEstado.setCellFactory(col -> crearBadgeCell("#DCFCE7", "#166534"));

        tablaCitas.getColumns().addAll(List.of(colId, colPrueba, colFecha, colFranja, colEstado));

        Button btnRefrescarCitas = new Button("Actualizar Citas (CU-01)");
        btnRefrescarCitas.getStyleClass().add("btn-secondary");
        btnRefrescarCitas.setOnAction(e -> {
            tablaCitas.refresh();
            notificarEstado("Resumen de citas actualizado (" + citasObservable.size() + " citas activas)", false);
        });

        HBox headerCitas = crearCabeceraCard("Mis Citas Programadas (CU-01)", btnRefrescarCitas);
        VBox cardCitas = crearCard(headerCitas, tablaCitas);
        HBox.setHgrow(cardCitas, Priority.ALWAYS);

        // Tabla catálogo de pruebas
        ObservableList<TipoPruebaDTO> catalogoData = FXCollections.observableArrayList(
                pacienteServiciosCtrl.consultarCatalogoActivo()
        );
        TableView<TipoPruebaDTO> tablaCatalogo = new TableView<>(catalogoData);
        tablaCatalogo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablaCatalogo.setPrefHeight(200);

        TableColumn<TipoPruebaDTO, String> colCod = new TableColumn<>("Código");
        colCod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoPrueba()));

        TableColumn<TipoPruebaDTO, String> colNom = new TableColumn<>("Nombre Prueba");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));

        TableColumn<TipoPruebaDTO, String> colMod = new TableColumn<>("Modalidad");
        colMod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getModalidad()));
        colMod.setCellFactory(col -> crearBadgeCell("#E0F2FE", "#075985"));

        TableColumn<TipoPruebaDTO, String> colDur = new TableColumn<>("Duración");
        colDur.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDuracionEstimadaMinutos() + " min"));

        tablaCatalogo.getColumns().addAll(List.of(colCod, colNom, colMod, colDur));
        VBox cardCatalogo = crearCard(crearCabeceraCard("Catálogo de Pruebas Diagnósticas (CU-24)", null), tablaCatalogo);
        HBox.setHgrow(cardCatalogo, Priority.ALWAYS);

        HBox tablasRow = new HBox(16, cardCitas, cardCatalogo);

        // Tarjeta inferior: Comunicar Incidencia (CU-04)
        TextField txtIncidencia = new TextField();
        txtIncidencia.setPromptText("Ej. Necesito confirmar si debo acudir en ayunas para la prueba CIT-001...");
        HBox.setHgrow(txtIncidencia, Priority.ALWAYS);

        Button btnEnviarInc = new Button("Comunicar Incidencia (CU-04)");
        btnEnviarInc.getStyleClass().add("btn-primary");
        btnEnviarInc.setOnAction(e -> {
            try {
                IncidenciaPacienteDTO inc = pacienteServiciosCtrl.comunicarIncidencia(
                        "CIT-001", "CITA", txtIncidencia.getText()
                );
                kpiPacIncidencias.setText(String.valueOf(incidenciasObservable.size()));
                txtIncidencia.clear();
                notificarEstado("Incidencia " + inc.getIncidenciaId() + " registrada en estado " + inc.getEstado(), false);
            } catch (Exception ex) {
                notificarEstado(ex.getMessage(), true);
            }
        });

        HBox formInc = new HBox(12, txtIncidencia, btnEnviarInc);
        formInc.setAlignment(Pos.CENTER_LEFT);
        VBox cardIncidencia = crearCard(crearCabeceraCard("Atención al Paciente · Comunicar Incidencia (CU-04)", null), formInc);

        return new VBox(18, crearTituloSeccion("Portal del Paciente", "Consulta tus citas programadas, prepara tus pruebas y comunica incidencias"),
                kpiRow, tablasRow, cardIncidencia);
    }

    // =========================================================================
    // VISTA 2: ÁREA MÉDICA
    // =========================================================================
    private Node construirVistaMedico() {
        kpiMedSolicitudes = new Label(String.valueOf(solicitudesObservable.size()));
        kpiMedUrgentes = new Label("0");
        kpiMedEspera = new Label("2,5 días");

        HBox kpiRow = new HBox(16,
                crearKpiCard("SOLICITUDES EMITIDAS", kpiMedSolicitudes, "Peticiones clínicas registradas", "#006B6E"),
                crearKpiCard("PRIORIDAD URGENTE", kpiMedUrgentes, "Nivel 1-2 (< 24h SLA)", "#DC2626"),
                crearKpiCard("ESPERA MEDIA", kpiMedEspera, "Indicador estadístico CU-11", "#0284C7")
        );

        // Formulario prescripción
        TextField txtPaciente = new TextField("PAC-01");
        ComboBox<String> cmbPrueba = new ComboBox<>(FXCollections.observableArrayList("TAC-ABDO", "RX-TORAX", "RM-CEREB", "ECO-ABDO"));
        cmbPrueba.getSelectionModel().selectFirst();
        cmbPrueba.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> cmbPrioridad = new ComboBox<>(FXCollections.observableArrayList(
                "1 - Urgente (< 24h)",
                "2 - Preferente (< 7 días)",
                "3 - Ordinaria (< 30 días)"
        ));
        cmbPrioridad.getSelectionModel().selectFirst();
        cmbPrioridad.setMaxWidth(Double.MAX_VALUE);

        TextField txtJustificacion = new TextField("Dolor abdominal agudo en fosa ilíaca derecha, descartar patología");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        grid.add(crearCampoForm("ID Paciente (HCE)", txtPaciente), 0, 0);
        grid.add(crearCampoForm("Prueba Diagnóstica", cmbPrueba), 1, 0);
        grid.add(crearCampoForm("Nivel de Prioridad", cmbPrioridad), 2, 0);
        grid.add(crearCampoForm("Justificación Clínica", txtJustificacion), 0, 1, 3, 1);

        Button btnSolicitar = new Button("Emitir Solicitud Diagnóstica (CU-06)");
        btnSolicitar.getStyleClass().add("btn-primary");

        Button btnStats = new Button("Recalcular Estadísticas (CU-11)");
        btnStats.getStyleClass().add("btn-secondary");

        btnSolicitar.setOnAction(e -> {
            try {
                int prio = cmbPrioridad.getSelectionModel().getSelectedIndex() + 1;
                SolicitudPruebaDTO sol = medicoCtrl.solicitarPruebaDiagnostica(
                        txtPaciente.getText(), cmbPrueba.getValue(), prio, txtJustificacion.getText()
                );
                actualizarKpisMedico();
                notificarEstado("Solicitud " + sol.getSolicitudId() + " emitida con prioridad " + sol.getNivelPrioridad(), false);
            } catch (Exception ex) {
                notificarEstado(ex.getMessage(), true);
            }
        });

        btnStats.setOnAction(e -> {
            EstadisticasSolicitudesDTO st = medicoCtrl.consultarMisEstadisticas(LocalDate.now().minusDays(30), LocalDate.now());
            kpiMedEspera.setText(String.format("%.1f días", st.getTiempoMedioEsperaCitaDias()));
            actualizarKpisMedico();
            notificarEstado("Estadísticas clínicas actualizadas: " + st.getTotalSolicitudes() + " solicitudes totales", false);
        });

        HBox acciones = new HBox(12, btnSolicitar, btnStats);
        VBox cardForm = crearCard(crearCabeceraCard("Nueva Prescripción Radiológica (CU-06)", null), grid, acciones);

        // Tabla solicitudes
        TableView<SolicitudPruebaDTO> tablaSolicitudes = new TableView<>(solicitudesObservable);
        tablaSolicitudes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablaSolicitudes.setPrefHeight(220);

        TableColumn<SolicitudPruebaDTO, String> colSolId = new TableColumn<>("ID Solicitud");
        colSolId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSolicitudId()));

        TableColumn<SolicitudPruebaDTO, String> colSolPac = new TableColumn<>("Paciente");
        colSolPac.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPacienteId()));

        TableColumn<SolicitudPruebaDTO, String> colSolPrueba = new TableColumn<>("Prueba");
        colSolPrueba.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoPrueba()));

        TableColumn<SolicitudPruebaDTO, String> colSolPrio = new TableColumn<>("Prioridad");
        colSolPrio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNivelPrioridad()));
        colSolPrio.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    boolean urg = "URGENTE".equalsIgnoreCase(item);
                    badge.setStyle(urg
                            ? "-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-padding: 3 10; -fx-background-radius: 12; -fx-font-weight: bold;"
                            : "-fx-background-color: #E0F2FE; -fx-text-fill: #075985; -fx-padding: 3 10; -fx-background-radius: 12; -fx-font-weight: bold;");
                    setGraphic(badge);
                }
            }
        });

        tablaSolicitudes.getColumns().addAll(List.of(colSolId, colSolPac, colSolPrueba, colSolPrio));
        VBox cardTabla = crearCard(crearCabeceraCard("Solicitudes Clínicas Registradas", null), tablaSolicitudes);

        return new VBox(18, crearTituloSeccion("Área Médica · Facultativo Radiólogo", "Prescripción de pruebas diagnósticas con prioridad clínica y seguimiento"),
                kpiRow, cardForm, cardTabla);
    }

    private void actualizarKpisMedico() {
        kpiMedSolicitudes.setText(String.valueOf(solicitudesObservable.size()));
        long urgentes = solicitudesObservable.stream()
                .filter(s -> "URGENTE".equalsIgnoreCase(s.getNivelPrioridad()))
                .count();
        kpiMedUrgentes.setText(String.valueOf(urgentes));
    }

    // =========================================================================
    // VISTA 3: ADMISIÓN Y AGENDAS
    // =========================================================================
    private Node construirVistaAdmision() {
        kpiAdmOcupacion = new Label("75,0 %");
        kpiAdmEspera = new Label(String.valueOf(solicitudesObservable.size()));
        kpiAdmCitas = new Label(String.valueOf(citasObservable.size()));

        HBox kpiRow = new HBox(16,
                crearKpiCard("OCUPACIÓN DE SALAS", kpiAdmOcupacion, "Índice operativo CU-16", "#006B6E"),
                crearKpiCard("SOLICITUDES EN ESPERA", kpiAdmEspera, "Pendientes de citación", "#D97706"),
                crearKpiCard("CITAS ASIGNADAS", kpiAdmCitas, "Total agendado en sistema", "#0284C7")
        );

        TextField txtPac = new TextField("PAC-01");
        TextField txtMed = new TextField("MED-01");
        ComboBox<String> cmbPrueba = new ComboBox<>(FXCollections.observableArrayList("RX-TORAX", "TAC-ABDO", "RM-CEREB", "ECO-ABDO"));
        cmbPrueba.getSelectionModel().selectFirst();
        ComboBox<String> cmbFranja = new ComboBox<>(FXCollections.observableArrayList("09:30-09:45", "10:00-10:15", "11:15-11:30", "12:30-12:45"));
        cmbFranja.getSelectionModel().select(1);

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        grid.add(crearCampoForm("ID Paciente", txtPac), 0, 0);
        grid.add(crearCampoForm("Facultativo Asignado", txtMed), 1, 0);
        grid.add(crearCampoForm("Tipo de Prueba", cmbPrueba), 2, 0);
        grid.add(crearCampoForm("Tramo Horario (+2 días)", cmbFranja), 3, 0);

        Button btnCitar = new Button("Asignar Cita en Agenda (CU-13)");
        btnCitar.getStyleClass().add("btn-primary");
        btnCitar.setOnAction(e -> {
            CitaDTO c = admisionCtrl.asignarCita(
                    txtPac.getText(), txtMed.getText(), cmbPrueba.getValue(), LocalDate.now().plusDays(2), cmbFranja.getValue()
            );
            kpiPacCitas.setText(String.valueOf(citasObservable.size()));
            kpiAdmCitas.setText(String.valueOf(citasObservable.size()));
            notificarEstado("Cita " + c.getCitaId() + " programada para " + c.getFecha() + " (" + c.getFranjaHoraria() + ")", false);
        });

        Button btnInforme = new Button("Generar Informe Operativo (CU-16)");
        btnInforme.getStyleClass().add("btn-secondary");
        btnInforme.setOnAction(e -> {
            InformeOperativoDTO inf = admisionCtrl.generarInformeOperativo(LocalDate.now().minusDays(7), LocalDate.now().plusDays(7));
            kpiAdmOcupacion.setText(String.format("%.1f %%", inf.getPorcentajeOcupacion()));
            kpiAdmEspera.setText(String.valueOf(inf.getSolicitudesEnEspera()));
            notificarEstado(String.format("Informe CU-16: Ocupación %.1f%% · En espera: %d · Cancelación: %.1f%%",
                    inf.getPorcentajeOcupacion(), inf.getSolicitudesEnEspera(), inf.getPorcentajeCancelacion()), false);
        });

        HBox acciones = new HBox(12, btnCitar, btnInforme);
        VBox cardAsignar = crearCard(crearCabeceraCard("Gestión Centralizada de Citación (CU-13)", null), grid, acciones);

        TableView<CitaDTO> tablaAgenda = new TableView<>(citasObservable);
        tablaAgenda.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablaAgenda.setPrefHeight(220);

        TableColumn<CitaDTO, String> colCId = new TableColumn<>("ID Cita");
        colCId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCitaId()));

        TableColumn<CitaDTO, String> colCPac = new TableColumn<>("Paciente");
        colCPac.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPacienteId()));

        TableColumn<CitaDTO, String> colCMed = new TableColumn<>("Médico");
        colCMed.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicoId()));

        TableColumn<CitaDTO, String> colCPrueba = new TableColumn<>("Prueba");
        colCPrueba.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoPrueba()));

        TableColumn<CitaDTO, String> colCFecha = new TableColumn<>("Fecha y Tramo");
        colCFecha.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFecha() + " · " + d.getValue().getFranjaHoraria()));

        TableColumn<CitaDTO, String> colCEstado = new TableColumn<>("Estado");
        colCEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colCEstado.setCellFactory(col -> crearBadgeCell("#DCFCE7", "#166534"));

        tablaAgenda.getColumns().addAll(List.of(colCId, colCPac, colCMed, colCPrueba, colCFecha, colCEstado));
        VBox cardAgenda = crearCard(crearCabeceraCard("Agenda Global de Salas Radiológicas", null), tablaAgenda);

        return new VBox(18, crearTituloSeccion("Admisión y Gestión de Agendas", "Asignación de huecos disponibles e indicadores operativos de servicio"),
                kpiRow, cardAsignar, cardAgenda);
    }

    // =========================================================================
    // VISTA 4: ADMINISTRACIÓN DEL SISTEMA
    // =========================================================================
    private Node construirVistaAdministrador() {
        kpiAdminParams = new Label(String.valueOf(parametrosObservable.size()));
        Label kpiSla = new Label("24 h");
        Label kpiAudit = new Label("ACTIVA");

        HBox kpiRow = new HBox(16,
                crearKpiCard("PARÁMETROS CONFIGURADOS", kpiAdminParams, "Políticas del sistema CU-17", "#006B6E"),
                crearKpiCard("SLA PRIORIDAD URGENTE", kpiSla, "Tiempo máximo de respuesta", "#0284C7"),
                crearKpiCard("AUDITORÍA Y TRAZAS", kpiAudit, "Registro de accesos clínicos", "#16A34A")
        );

        TextField txtClave = new TextField("SLA_URGENTE_HORAS");
        TextField txtValor = new TextField("24");
        ComboBox<String> cmbCat = new ComboBox<>(FXCollections.observableArrayList("PRIORIDADES", "AGENDAS", "SEGURIDAD_SSO"));
        cmbCat.getSelectionModel().selectFirst();

        HBox formParams = new HBox(12,
                crearCampoForm("Clave Parámetro", txtClave),
                crearCampoForm("Valor", txtValor),
                crearCampoForm("Categoría", cmbCat)
        );

        Button btnGuardar = new Button("Guardar Parámetro (CU-17)");
        btnGuardar.getStyleClass().add("btn-primary");
        btnGuardar.setOnAction(e -> {
            ParametroSistemaDTO p = adminCtrl.actualizarParametro(txtClave.getText(), txtValor.getText(), cmbCat.getValue());
            kpiAdminParams.setText(String.valueOf(parametrosObservable.size()));
            if ("SLA_URGENTE_HORAS".equalsIgnoreCase(p.getClave())) {
                kpiSla.setText(p.getValor() + " h");
            }
            notificarEstado("Parámetro " + p.getClave() + " = " + p.getValor() + " guardado correctamente", false);
        });

        TableView<ParametroSistemaDTO> tablaParams = new TableView<>(parametrosObservable);
        tablaParams.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablaParams.setPrefHeight(150);

        TableColumn<ParametroSistemaDTO, String> colPClave = new TableColumn<>("Clave");
        colPClave.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClave()));

        TableColumn<ParametroSistemaDTO, String> colPValor = new TableColumn<>("Valor");
        colPValor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValor()));

        tablaParams.getColumns().addAll(List.of(colPClave, colPValor));

        VBox cardConfig = crearCard(crearCabeceraCard("Configuración de Parámetros del Sistema (CU-17)", btnGuardar), formParams, tablaParams);

        TextArea areaCsv = new TextArea();
        areaCsv.setEditable(false);
        areaCsv.setPrefRowCount(5);
        areaCsv.getStyleClass().add("csv-console");
        areaCsv.setPromptText("Pulsa 'Exportar Estadísticas Globales CSV' para generar el informe de uso...");

        Button btnCsv = new Button("Exportar Estadísticas Globales CSV (CU-21)");
        btnCsv.getStyleClass().add("btn-secondary");
        btnCsv.setOnAction(e -> {
            String csv = adminCtrl.exportarEstadisticasCsv(LocalDate.now().minusDays(30), LocalDate.now());
            areaCsv.setText(csv);
            notificarEstado("Informe estadístico global exportado en formato CSV (CU-21)", false);
        });

        VBox cardExport = crearCard(crearCabeceraCard("Analítica Global y Exportación de Datos (CU-21)", btnCsv), areaCsv);

        return new VBox(18, crearTituloSeccion("Administración del Sistema", "Gobernanza de políticas de citación, auditoría y analítica global"),
                kpiRow, cardConfig, cardExport);
    }

    // =========================================================================
    // COMPONENTES VISUALES REUTILIZABLES
    // =========================================================================
    private VBox crearTituloSeccion(String titulo, String subtitulo) {
        Label lblT = new Label(titulo);
        lblT.getStyleClass().add("page-title");
        Label lblS = new Label(subtitulo);
        lblS.getStyleClass().add("page-subtitle");
        return new VBox(3, lblT, lblS);
    }

    private VBox crearKpiCard(String titulo, Label valorLabel, String pie, String accentColor) {
        Label lblT = new Label(titulo);
        lblT.getStyleClass().add("kpi-title");

        valorLabel.getStyleClass().add("kpi-value");
        valorLabel.setStyle("-fx-text-fill: " + accentColor + ";");

        Label lblPie = new Label(pie);
        lblPie.getStyleClass().add("kpi-footer");

        VBox card = new VBox(6, lblT, valorLabel, lblPie);
        card.getStyleClass().add("kpi-card");
        card.setStyle("-fx-border-color: #E2E8F0 #E2E8F0 #E2E8F0 " + accentColor + "; -fx-border-width: 1 1 1 4;");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private HBox crearCabeceraCard(String titulo, Button accionDerecha) {
        Label lbl = new Label(titulo);
        lbl.getStyleClass().add("card-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox box = new HBox(10, lbl, spacer);
        if (accionDerecha != null) {
            box.getChildren().add(accionDerecha);
        }
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private VBox crearCard(Node... children) {
        VBox card = new VBox(12);
        card.getChildren().addAll(children);
        card.getStyleClass().add("surface-card");
        return card;
    }

    private VBox crearCampoForm(String etiqueta, Node control) {
        Label lbl = new Label(etiqueta);
        lbl.getStyleClass().add("field-label");
        VBox box = new VBox(4, lbl, control);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private <T> TableCell<T, String> crearBadgeCell(String bg, String fg) {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(item);

                    badge.setStyle(
                        "-fx-background-color: " + bg + ";" +
                        "-fx-text-fill: " + fg + ";" +
                        "-fx-padding: 3 10;" +
                        "-fx-background-radius: 12;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 11px;"
                    );

                    setGraphic(badge);
                    setText(null);
                }
            }
        };
    }

    private String generarHojaEstilosDataUri() {
        String css = """
                .app-root {
                    -fx-background-color: #F1F5F9;
                    -fx-font-family: "Segoe UI", "Inter", system-ui, sans-serif;
                }
                .top-header {
                    -fx-background-color: linear-gradient(to right, #004D56, #006B6E);
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 8, 0, 0, 2);
                }
                .header-logo-badge {
                    -fx-background-color: #FFFFFF;
                    -fx-text-fill: #005F6B;
                    -fx-font-weight: bold;
                    -fx-font-size: 14px;
                    -fx-padding: 6 12;
                    -fx-background-radius: 6;
                }
                .header-title {
                    -fx-text-fill: #FFFFFF;
                    -fx-font-size: 17px;
                    -fx-font-weight: bold;
                }
                .header-subtitle {
                    -fx-text-fill: #CCFBF1;
                    -fx-font-size: 12px;
                }
                .header-label {
                    -fx-text-fill: #E2E8F0;
                    -fx-font-size: 12px;
                    -fx-font-weight: bold;
                }
                .header-combo {
                    -fx-background-color: #FFFFFF;
                    -fx-background-radius: 6;
                    -fx-font-weight: bold;
                }
                .sso-pill {
                    -fx-background-color: #10B981;
                    -fx-text-fill: #FFFFFF;
                    -fx-font-size: 11px;
                    -fx-font-weight: bold;
                    -fx-padding: 5 11;
                    -fx-background-radius: 14;
                }
                .sidebar {
                    -fx-background-color: #0F172A;
                }
                .sidebar-section {
                    -fx-text-fill: #64748B;
                    -fx-font-size: 11px;
                    -fx-font-weight: bold;
                    -fx-padding: 0 0 4 6;
                }
                .nav-btn {
                    -fx-background-color: transparent;
                    -fx-background-radius: 8;
                    -fx-padding: 10 12;
                    -fx-alignment: CENTER_LEFT;
                    -fx-cursor: hand;
                }
                .nav-btn:hover {
                    -fx-background-color: #1E293B;
                }
                .nav-btn-active {
                    -fx-background-color: #006B6E;
                }
                .nav-btn-active:hover {
                    -fx-background-color: #007A7E;
                }
                .nav-title {
                    -fx-text-fill: #F8FAFC;
                    -fx-font-size: 13px;
                    -fx-font-weight: bold;
                }
                .nav-sub {
                    -fx-text-fill: #94A3B8;
                    -fx-font-size: 11px;
                }
                .nav-btn-active .nav-sub {
                    -fx-text-fill: #CCFBF1;
                }
                .sidebar-info-card {
                    -fx-background-color: #1E293B;
                    -fx-padding: 12;
                    -fx-background-radius: 8;
                }
                .sidebar-info-text {
                    -fx-text-fill: #94A3B8;
                    -fx-font-size: 11px;
                }
                .page-title {
                    -fx-text-fill: #0F172A;
                    -fx-font-size: 21px;
                    -fx-font-weight: bold;
                }
                .page-subtitle {
                    -fx-text-fill: #64748B;
                    -fx-font-size: 13px;
                }
                .kpi-card {
                    -fx-background-color: #FFFFFF;
                    -fx-background-radius: 10;
                    -fx-border-radius: 10;
                    -fx-padding: 14 18;
                    -fx-effect: dropshadow(three-pass-box, rgba(15,23,42,0.05), 6, 0, 0, 2);
                }
                .kpi-title {
                    -fx-text-fill: #64748B;
                    -fx-font-size: 11px;
                    -fx-font-weight: bold;
                }
                .kpi-value {
                    -fx-font-size: 24px;
                    -fx-font-weight: bold;
                }
                .kpi-footer {
                    -fx-text-fill: #94A3B8;
                    -fx-font-size: 11px;
                }
                .surface-card {
                    -fx-background-color: #FFFFFF;
                    -fx-background-radius: 10;
                    -fx-border-color: #E2E8F0;
                    -fx-border-radius: 10;
                    -fx-padding: 16;
                    -fx-effect: dropshadow(three-pass-box, rgba(15,23,42,0.04), 6, 0, 0, 2);
                }
                .card-title {
                    -fx-text-fill: #1E293B;
                    -fx-font-size: 14px;
                    -fx-font-weight: bold;
                }
                .field-label {
                    -fx-text-fill: #475569;
                    -fx-font-size: 12px;
                    -fx-font-weight: bold;
                }
                .text-field, .combo-box {
                    -fx-background-color: #F8FAFC;
                    -fx-border-color: #CBD5E1;
                    -fx-border-radius: 6;
                    -fx-background-radius: 6;
                    -fx-padding: 6 10;
                }
                .text-field:focused, .combo-box:focused {
                    -fx-border-color: #006B6E;
                    -fx-background-color: #FFFFFF;
                }
                .btn-primary {
                    -fx-background-color: #006B6E;
                    -fx-text-fill: #FFFFFF;
                    -fx-font-weight: bold;
                    -fx-padding: 8 16;
                    -fx-background-radius: 6;
                    -fx-cursor: hand;
                }
                .btn-primary:hover {
                    -fx-background-color: #005356;
                }
                .btn-secondary {
                    -fx-background-color: #E2E8F0;
                    -fx-text-fill: #1E293B;
                    -fx-font-weight: bold;
                    -fx-padding: 8 14;
                    -fx-background-radius: 6;
                    -fx-cursor: hand;
                }
                .btn-secondary:hover {
                    -fx-background-color: #CBD5E1;
                }
                .table-view {
                    -fx-background-color: #FFFFFF;
                    -fx-border-color: #E2E8F0;
                    -fx-border-radius: 6;
                }
                .table-view .column-header-background {
                    -fx-background-color: #F8FAFC;
                }
                .table-view .column-header .label {
                    -fx-text-fill: #475569;
                    -fx-font-weight: bold;
                    -fx-font-size: 12px;
                }
                .csv-console {
                    -fx-control-inner-background: #0F172A;
                    -fx-text-fill: #38BDF8;
                    -fx-font-family: "Consolas", "Courier New", monospace;
                    -fx-font-size: 12px;
                }
                .footer-bar {
                    -fx-background-color: #FFFFFF;
                    -fx-border-color: #E2E8F0 transparent transparent transparent;
                }
                .footer-text {
                    -fx-font-size: 12px;
                    -fx-text-fill: #005F6B;
                }
                .footer-right {
                    -fx-font-size: 11px;
                    -fx-text-fill: #94A3B8;
                }
                """;
        String base64 = Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
        return "data:text/css;base64," + base64;
    }

    // =========================================================================
    // CONEXIÓN CON CONTROLADORES Y CONTRATOS DESACOPLADOS
    // =========================================================================
    private void inicializarControladoresConContratos() {
        citasObservable.add(new CitaDTO("CIT-001", "PAC-01", "MED-01", "RX-TORAX",
                LocalDate.now().plusDays(3), "09:30-09:45", "PROGRAMADA", null, LocalDateTime.now()));
        parametrosObservable.add(new ParametroSistemaDTO("SLA_URGENTE_HORAS", "24", "PRIORIDADES", "ADMIN-01", LocalDateTime.now()));

        IGestionCitasService citasContrato = new IGestionCitasService() {
            @Override
            public CitaDTO programarCita(String pacienteId, String medicoId, String codigoPrueba, LocalDate fecha, String franjaHoraria) {
                CitaDTO nueva = new CitaDTO("CIT-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase(),
                        pacienteId, medicoId, codigoPrueba, fecha, franjaHoraria, "PROGRAMADA", null, LocalDateTime.now());
                citasObservable.add(nueva);
                return nueva;
            }
            @Override public CitaDTO consultarCita(String citaId) { return citasObservable.get(0); }
            @Override public List<CitaDTO> listarCitasPaciente(String pacienteId) { return new ArrayList<>(citasObservable); }
            @Override public CitaDTO reprogramarCita(String citaId, LocalDate nuevaFecha, String nuevaFranja) { return citasObservable.get(0); }
            @Override public CitaDTO cancelarCita(String citaId, String motivo) { return citasObservable.get(0); }
        };

        IGestorCitasPacienteService citasPacienteContrato = new IGestorCitasPacienteService() {
            @Override public List<CitaDTO> consultarMisCitas(String pacienteId, String filtroEstado, String tokenSSO) { return new ArrayList<>(citasObservable); }
            @Override public CitaDTO consultarDetalleCitaPropia(String pacienteId, String citaId, String tokenSSO) { return citasObservable.get(0); }
            @Override public List<TramoHorarioDTO> consultarHuecosDisponiblesCambio(String medicoId, LocalDate fecha, String tokenSSO) { return List.of(); }
            @Override public CitaDTO reprogramarCitaPropia(String pacienteId, String citaId, LocalDate nuevaFecha, String nuevaFranja, String tokenSSO) { return citasObservable.get(0); }
            @Override public CitaDTO cancelarCitaPropia(String pacienteId, String citaId, String motivo, String tokenSSO) { return citasObservable.get(0); }
        };

        INotificacionesService notifContrato = new INotificacionesService() {
            @Override public NotificacionDTO enviarNotificacion(String p, String t, String ti, String m, String r) { return new NotificacionDTO(); }
            @Override public List<NotificacionDTO> listarNotificacionesPaciente(String p) { return List.of(); }
            @Override public NotificacionDTO marcarComoLeida(String id, String p) { return new NotificacionDTO(); }
        };

        IHistorialPruebasService historialContrato = new IHistorialPruebasService() {
            @Override public List<HistorialPruebaDTO> consultarHistorial(String p) { return List.of(); }
            @Override public List<HistorialPruebaDTO> consultarHistorialPorTipo(String p, String t) { return List.of(); }
            @Override public List<HistorialPruebaDTO> consultarHistorialPorFechas(String p, LocalDate d, LocalDate h) { return List.of(); }
            @Override public HistorialPruebaDTO consultarDetallePrueba(String r, String p) { return new HistorialPruebaDTO(); }
        };

        IComunicacionPacienteService comContrato = new IComunicacionPacienteService() {
            @Override
            public IncidenciaPacienteDTO registrarIncidencia(String pacienteId, String refId, String cat, String desc) {
                if (desc == null || desc.isBlank()) {
                    throw new IllegalArgumentException("Escribe una descripción antes de enviar la incidencia");
                }
                IncidenciaPacienteDTO inc = new IncidenciaPacienteDTO("INC-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase(),
                        pacienteId, refId, cat, desc, "ABIERTA", LocalDateTime.now());
                incidenciasObservable.add(inc);
                return inc;
            }
            @Override public List<IncidenciaPacienteDTO> listarMisIncidencias(String p) { return new ArrayList<>(incidenciasObservable); }
            @Override public EncuestaSatisfaccionDTO responderEncuesta(String p, String c, int g, int a, String com) { return new EncuestaSatisfaccionDTO(); }
            @Override public List<EncuestaSatisfaccionDTO> listarMisEncuestas(String p) { return List.of(); }
        };

        ISolicitudPruebaService solicitudContrato = new ISolicitudPruebaService() {
            @Override
            public SolicitudPruebaDTO crearSolicitudPrueba(String p, String m, String cod, int prio, String just) {
                SolicitudPruebaDTO s = new SolicitudPruebaDTO("SOL-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase(),
                        p, m, cod, cod, prio, prio <= 2 ? "URGENTE" : "ORDINARIA", just, "PENDIENTE", null, LocalDateTime.now());
                solicitudesObservable.add(s);
                return s;
            }
            @Override public SolicitudPruebaDTO consultarSolicitud(String id) { return solicitudesObservable.get(0); }
            @Override public List<SolicitudPruebaDTO> listarSolicitudesPaciente(String p) { return new ArrayList<>(solicitudesObservable); }
            @Override public SolicitudPruebaDTO cancelarSolicitud(String id, String m) { return solicitudesObservable.get(0); }
        };

        IPrescripcionSeguimientoService segContrato = new IPrescripcionSeguimientoService() {
            @Override public PrescripcionSeguimientoDTO prescribirSeguimiento(String p, String m, String c, int per, int rev, LocalDate f, String ind) { return new PrescripcionSeguimientoDTO(); }
            @Override public PrescripcionSeguimientoDTO consultarSeguimiento(String id) { return new PrescripcionSeguimientoDTO(); }
            @Override public List<PrescripcionSeguimientoDTO> listarSeguimientosPaciente(String p) { return List.of(); }
            @Override public PrescripcionSeguimientoDTO cancelarSeguimiento(String id, String m) { return new PrescripcionSeguimientoDTO(); }
        };

        ICatalogoPruebasService catalogoContrato = new ICatalogoPruebasService() {
            @Override
            public List<TipoPruebaDTO> listarCatalogoPruebas() {
                return List.of(
                        new TipoPruebaDTO("RX-TORAX", "Radiografía de Tórax", "RX", "Sala RX-01", 15, "Sin objetos metálicos", false, false, "Estándar", true),
                        new TipoPruebaDTO("TAC-ABDO", "TAC Abdominal con Contraste", "TAC", "Sala TAC-02", 30, "Ayuno 6h", true, true, "Contraste IV", true),
                        new TipoPruebaDTO("RM-CEREB", "Resonancia Magnética Cerebral", "RM", "Sala RM-01", 45, "Cuestionario seguridad", true, false, "Sin contraste", true),
                        new TipoPruebaDTO("ECO-ABDO", "Ecografía Abdominal Completa", "US", "Sala ECO-03", 20, "Ayuno 4h", false, false, "Estándar", true)
                );
            }
            @Override public TipoPruebaDTO consultarDetallePrueba(String cod) { return listarCatalogoPruebas().get(0); }
            @Override public List<TipoPruebaDTO> filtrarPorModalidad(String mod) { return listarCatalogoPruebas(); }
        };

        IInformesImagenesService infContrato = new IInformesImagenesService() {
            @Override public InformeDTO crearInforme(String s, String p, String m, String c) { return new InformeDTO(); }
            @Override public InformeDTO consultarInforme(String i, String u) { return new InformeDTO(); }
            @Override public List<EstudioImagenDTO> listarEstudiosPaciente(String p) { return List.of(); }
        };

        IRegistroPruebaService regContrato = new IRegistroPruebaService() {
            @Override public RegistroPruebaDTO registrarRealizacionPrueba(String c, String p, String m, String t, String o, String i) { return new RegistroPruebaDTO(); }
            @Override public RegistroPruebaDTO consultarRegistroPrueba(String r) { return new RegistroPruebaDTO(); }
            @Override public List<RegistroPruebaDTO> listarRegistrosPaciente(String p) { return List.of(); }
        };

        IEstadisticasSolicitudesService statsMedContrato = (med, d, h, tok) -> new EstadisticasSolicitudesDTO(
                med, d, h, solicitudesObservable.size(), solicitudesObservable.size(), 0,
                citasObservable.size(), 0, 2.5, 0.0, Map.of("TAC-ABDO", 1), Map.of("URGENTE", 1),
                0, 0, 0, 100.0
        );

        IGestorAgendasService agendasContrato = new IGestorAgendasService() {
            @Override public AgendaDiariaDTO configurarAgendaDiaria(String m, LocalDate f, LocalTime i, LocalTime fin, int d, String t) { return new AgendaDiariaDTO(); }
            @Override public AgendaDiariaDTO consultarAgendaMedico(String m, LocalDate f, String t) { return new AgendaDiariaDTO(); }
            @Override public boolean bloquearTramoAgenda(String a, LocalTime i, LocalTime fin, String m, String t) { return true; }
            @Override public boolean cerrarAgendaDiaria(String a, String t) { return true; }
        };

        IInformesOperativosService infOpContrato = (d, h, u, t) -> {
            InformeOperativoDTO dto = new InformeOperativoDTO();
            dto.setDesde(d);
            dto.setHasta(h);
            dto.setPorcentajeOcupacion(75.0);
            dto.setSolicitudesEnEspera(solicitudesObservable.size());
            dto.setPorcentajeCancelacion(0.0);
            return dto;
        };

        IConfiguracionSistemaService configContrato = new IConfiguracionSistemaService() {
            @Override
            public ParametroSistemaDTO guardarParametro(String clave, String valor, String cat, String admin) {
                ParametroSistemaDTO p = new ParametroSistemaDTO(clave, valor, cat, admin, LocalDateTime.now());
                parametrosObservable.add(p);
                return p;
            }
            @Override public ParametroSistemaDTO consultarParametro(String clave) { return parametrosObservable.get(0); }
            @Override public List<ParametroSistemaDTO> listarParametrosPorCategoria(String cat) { return new ArrayList<>(parametrosObservable); }
            @Override public TipoPruebaDTO guardarOActualizarTipoPrueba(TipoPruebaDTO tp, String admin) { return tp; }
        };

        IGestorAuditoriaService auditContrato = new IGestorAuditoriaService() {
            @Override public void registrarActividad(String u, String a, boolean e, String ip, String t) { }
            @Override public List<AuditLogDTO> consultarHistorialCompleto(String t) { return List.of(); }
            @Override public List<AuditLogDTO> buscarTrazas(String u, String a, Boolean s, LocalDateTime d, LocalDateTime h, String t) { return List.of(); }
            @Override public List<AuditLogDTO> consultarIntentosFallidos(String t) { return List.of(); }
        };

        IEstadisticasGlobalesService statsGlobContrato = new IEstadisticasGlobalesService() {
            @Override public EstadisticasGlobalesDTO generarEstadisticasGlobales(LocalDate d, LocalDate h, String a, String t) { return new EstadisticasGlobalesDTO(); }
            @Override public String exportarInformeUsoCsv(LocalDate d, LocalDate h, String a, String t) {
                return "seccion;indicador;valor;periodo\n"
                        + "RESUMEN;citas_programadas;" + citasObservable.size() + ";" + d + ".." + h + "\n"
                        + "RESUMEN;solicitudes_clinicas;" + solicitudesObservable.size() + ";" + d + ".." + h + "\n"
                        + "RESUMEN;incidencias_pacientes;" + incidenciasObservable.size() + ";" + d + ".." + h + "\n"
                        + "SISTEMA;parametros_activos;" + parametrosObservable.size() + ";" + d + ".." + h;
            }
        };

        this.pacienteCitasCtrl = new PortalPacienteCitasControlador(citasPacienteContrato, "PAC-01", "sso-pac-01");
        this.pacienteServiciosCtrl = new PortalPacienteServiciosControlador(
                notifContrato, historialContrato, comContrato, segContrato, catalogoContrato, "PAC-01");
        this.medicoCtrl = new MedicoClinicoControlador(
                solicitudContrato, segContrato, infContrato, regContrato, statsMedContrato, "MED-01", "sso-med-01");
        this.admisionCtrl = new AdmisionCitasControlador(
                citasContrato, agendasContrato, infOpContrato, "ADM-01", "sso-adm-01");
        this.adminCtrl = new AdminSistemaControlador(
                configContrato, auditContrato, statsGlobContrato, "ADMIN-01", "sso-admin-01");
    }

    public static void main(String[] args) {
        launch(args);
    }
}