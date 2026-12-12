package com.promotion.application.views.Unternehmen;

import com.promotion.application.DTOs.UnternehmenDTO;
import com.promotion.application.backend.Services.UnternehmenService;
import com.promotion.application.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;

import java.util.Collections;
import java.util.List;

@PermitAll
@Route(value = "unternehmenssuche", layout = MainLayout.class)
@PageTitle("Unternehmenssuche")
public class UnternehmenListView extends VerticalLayout implements BeforeEnterObserver {

    private final UnternehmenService unternehmenService;

    private Grid<UnternehmenDTO> grid = new Grid<>(UnternehmenDTO.class, false);
    private ListDataProvider<UnternehmenDTO> dataProvider;
    private List<UnternehmenDTO> alleUnternehmen;

    private TextField suche;
    private ComboBox<String> sortierung;

    public UnternehmenListView(UnternehmenService unternehmenService) {
        this.unternehmenService = unternehmenService;

        // 1. Grundlayout Styling (Hintergrund grau für Kontrast zur Tabelle)
        setSizeFull();
        setPadding(true);
        setSpacing(false); // Wir steuern Abstände manuell
        getStyle().set("background-color", "var(--lumo-contrast-5pct)");

        // 2. Header Bereich
        H2 title = new H2("Alle Unternehmen");
        title.getStyle().set("margin-top", "0");
        title.getStyle().set("margin-bottom", "var(--lumo-space-m)");

        // 3. Toolbar (Suche + Sortierung)
        HorizontalLayout toolbar = createToolbar();

        // 4. Grid Container (Die "Card")
        VerticalLayout gridContainer = new VerticalLayout();
        gridContainer.setSizeFull();
        gridContainer.setPadding(false);
        gridContainer.setSpacing(false);

        // Styling für den Container (Weiß, Schatten, Rund)
        gridContainer.getStyle()
                .set("background-color", "var(--lumo-base-color)")
                .set("box-shadow", "var(--lumo-box-shadow-s)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("overflow", "hidden"); // Damit Ecken auch beim Grid rund bleiben

        configureGrid();
        gridContainer.add(grid);

        // Daten initial laden
        updateList();

        add(title, toolbar, gridContainer);
    }

    private HorizontalLayout createToolbar() {
        // Suchfeld mit Icon
        suche = new TextField();
        suche.setPlaceholder("Name, Branche, Stadt...");
        suche.setPrefixComponent(VaadinIcon.SEARCH.create());
        suche.setClearButtonVisible(true);
        suche.setWidth("350px");

        // Sortierung
        sortierung = new ComboBox<>();
        sortierung.setPlaceholder("Sortieren nach...");
        sortierung.setItems("Firmenname (A-Z)", "Branche (A-Z)", "Ort (A-Z)");
        sortierung.setWidth("200px");

        // Event-Logik für Suche
        suche.addValueChangeListener(event -> filterList(event.getValue()));

        // Event-Logik für Sortierung
        sortierung.addValueChangeListener(event -> {
            if (event.isFromClient()) {
                sortList(event.getValue());
            }
        });

        HorizontalLayout toolbar = new HorizontalLayout(suche, sortierung);
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.getStyle().set("margin-bottom", "var(--lumo-space-m)");

        return toolbar;
    }

    // -------------------------------
    // Logik: Filtern & Sortieren
    // -------------------------------
    private void filterList(String suchwort) {
        if (dataProvider == null) return;
        dataProvider.setFilter(unternehmen -> {
            if (suchwort == null || suchwort.isBlank()) return true;
            String lowerFilter = suchwort.toLowerCase();

            boolean matchName = unternehmen.getFirmenname() != null &&
                    unternehmen.getFirmenname().toLowerCase().contains(lowerFilter);
            boolean matchBranche = unternehmen.getBranche() != null &&
                    unternehmen.getBranche().toLowerCase().contains(lowerFilter);
            boolean matchStadt = unternehmen.getAdresse() != null &&
                    unternehmen.getAdresse().getStadt() != null &&
                    unternehmen.getAdresse().getStadt().toLowerCase().contains(lowerFilter);

            return matchName || matchBranche || matchStadt;
        });
    }

    private void sortList(String sortValue) {
        if (sortValue == null) return;

        // Wir erstellen eine Liste mit Sortier-Anweisungen für das Grid
        List<GridSortOrder<UnternehmenDTO>> sortOrder = Collections.emptyList();

        switch (sortValue) {
            case "Firmenname (A-Z)":
                // Wir holen die Spalte über den Key "firmenname"
                // Und sagen: Sortiere diese Spalte aufsteigend (ASCENDING)
                if (grid.getColumnByKey("firmenname") != null) {
                    sortOrder = List.of(new GridSortOrder<>(grid.getColumnByKey("firmenname"), SortDirection.ASCENDING));
                }
                break;

            case "Branche (A-Z)":
                if (grid.getColumnByKey("branche") != null) {
                    sortOrder = List.of(new GridSortOrder<>(grid.getColumnByKey("branche"), SortDirection.ASCENDING));
                }
                break;

            case "Ort (A-Z)":
                if (grid.getColumnByKey("ort") != null) {
                    sortOrder = List.of(new GridSortOrder<>(grid.getColumnByKey("ort"), SortDirection.ASCENDING));
                }
                break;
        }

        // Dieser Befehl macht alles automatisch:
        // 1. Er setzt den Pfeil im Header
        // 2. Er sortiert die Daten (basierend auf dem Comparator, der in der Spalte definiert ist)
        grid.sort(sortOrder);
    }

    private int compareStrings(String s1, String s2) {
        if (s1 == null && s2 == null) return 0;
        if (s1 == null) return 1;
        if (s2 == null) return -1;
        return s1.compareToIgnoreCase(s2);
    }

    // -------------------------------
    // Grid Konfiguration
    // -------------------------------
    private void configureGrid() {
        grid.setSizeFull();
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);

        // Spalte 1: Firmenname (Fett gedruckt für bessere Lesbarkeit)
        grid.addColumn(new ComponentRenderer<>(dto -> {
                    Span name = new Span(dto.getFirmenname());
                    name.getStyle().set("font-weight", "bold");
                    return name;
                }))
                .setHeader("Unternehmen")
                .setSortable(true)
                .setAutoWidth(true)
                .setKey("firmenname")
                .setComparator((a, b) -> compareStrings(a.getFirmenname(), b.getFirmenname()));

        // Spalte 2: Branche
        grid.addColumn(UnternehmenDTO::getBranche)
                .setHeader("Branche")
                .setSortable(true)
                .setAutoWidth(true)
                .setKey("branche");

        // Spalte 3: Ort
        grid.addColumn(
                        unternehmen -> {
                            if (unternehmen.getAdresse() != null) {
                                return unternehmen.getAdresse().getStadt();
                            }
                            return "-";
                        })
                .setHeader("Ort")
                .setSortable(true)
                .setAutoWidth(true)
                .setKey("ort")
                .setComparator((a, b) -> {
                    String stadtA = (a.getAdresse() != null) ? a.getAdresse().getStadt() : "";
                    String stadtB = (b.getAdresse() != null) ? b.getAdresse().getStadt() : "";
                    return compareStrings(stadtA, stadtB);
                });

        // Spalte 4: Kontakt (Email)
        grid.addColumn(UnternehmenDTO::getEmail)
                .setHeader("E-Mail")
                .setAutoWidth(true);

        // Spalte 5: Aktionen (Rechtsbündiger Icon-Button)
        grid.addComponentColumn(dto -> {
            Button detailsBtn = new Button(new Icon(VaadinIcon.ARROW_RIGHT));
            detailsBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            detailsBtn.setTooltipText("Details anzeigen");

            detailsBtn.addClickListener(e ->
                    getUI().ifPresent(ui -> ui.navigate("unternehmen-details/" + dto.getId()))
            );
            return detailsBtn;
        }).setHeader("Details").setTextAlign(ColumnTextAlign.END).setWidth("100px").setFlexGrow(0);

        grid.addSortListener(event -> {
            // Wenn keine Sortierung aktiv ist oder event leer, nichts tun
            if (event.getSortOrder().isEmpty()) {
                return;
            }

            var order = event.getSortOrder().getFirst();
            String colKey = order.getSorted().getKey();

            // Passenden Wert in der ComboBox setzen
            if ("firmenname".equals(colKey)) {
                sortierung.setValue("Firmenname (A-Z)");
            } else if ("branche".equals(colKey)) {
                sortierung.setValue("Branche (A-Z)");
            } else if ("ort".equals(colKey)) {
                sortierung.setValue("Ort (A-Z)");
            }
        });
    }

    // -------------------------------
    // Daten laden
    // -------------------------------
    private void updateList() {
        alleUnternehmen = unternehmenService.findAll();
        dataProvider = new ListDataProvider<>(alleUnternehmen);
        grid.setDataProvider(dataProvider);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        QueryParameters queryParameters = event.getLocation().getQueryParameters();

        if (queryParameters.getParameters().containsKey("search")) {
            String searchTerm = queryParameters.getParameters().get("search").getFirst();

            // Setzt den Wert -> löst ValueChangeListener aus -> führt filterList() aus
            if (suche != null) {
                suche.setValue(searchTerm);
            }
        }
    }
}