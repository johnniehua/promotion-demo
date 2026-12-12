package com.promotion.application.views.Stelle;

import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.backend.Services.StelleService;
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
@Route(value = "stellen", layout = MainLayout.class)
@PageTitle("Stellenanzeigen")
public class StelleListView extends VerticalLayout implements BeforeEnterObserver {

    private final StelleService stelleService;

    private Grid<StelleDTO> grid = new Grid<>(StelleDTO.class, false);
    private ListDataProvider<StelleDTO> dataProvider;
    private List<StelleDTO> alleStellen;

    private TextField suche;
    private ComboBox<String> sortierung;

    public StelleListView(StelleService stelleService) {
        this.stelleService = stelleService;

        // 1. Grundlayout Styling (Grauer Hintergrund für Kontrast)
        setSizeFull();
        setPadding(true);
        setSpacing(false);
        getStyle().set("background-color", "var(--lumo-contrast-5pct)");

        // 2. Header Bereich
        H2 title = new H2("Alle Stellenausschreibungen");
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
                .set("overflow", "hidden");

        configureGrid();
        gridContainer.add(grid);

        // Daten initial laden
        updateList();

        add(title, toolbar, gridContainer);
    }

    private HorizontalLayout createToolbar() {
        // Suchfeld
        suche = new TextField();
        suche.setPlaceholder("Bezeichnung, Unternehmen, Stadt...");
        suche.setPrefixComponent(VaadinIcon.SEARCH.create());
        suche.setClearButtonVisible(true);
        suche.setWidth("350px");

        // Sortierung
        sortierung = new ComboBox<>();
        sortierung.setPlaceholder("Sortieren nach...");
        sortierung.setItems("Bezeichnung (A-Z)", "Unternehmen (A-Z)", "Ort (A-Z)");
        sortierung.setWidth("220px");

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
        dataProvider.setFilter(stelle -> {
            if (suchwort == null || suchwort.isBlank()) {
                return true;
            }
            String lowerFilter = suchwort.toLowerCase();

            boolean matchBezeichnung = stelle.getBezeichnung() != null &&
                    stelle.getBezeichnung().toLowerCase().contains(lowerFilter);
            boolean matchUnternehmen = stelle.getUnternehmenName() != null &&
                    stelle.getUnternehmenName().toLowerCase().contains(lowerFilter);
            boolean matchStadt = stelle.getStadt() != null &&
                    stelle.getStadt().toLowerCase().contains(lowerFilter);

            return matchBezeichnung || matchUnternehmen || matchStadt;
        });
    }

    private void sortList(String sortValue) {
        if (sortValue == null) return;

        List<GridSortOrder<StelleDTO>> sortOrder = Collections.emptyList();

        switch (sortValue) {
            case "Bezeichnung (A-Z)":
                if (grid.getColumnByKey("bezeichnung") != null) {
                    sortOrder = List.of(new GridSortOrder<>(grid.getColumnByKey("bezeichnung"), SortDirection.ASCENDING));
                }
                break;
            case "Unternehmen (A-Z)":
                if (grid.getColumnByKey("unternehmen") != null) {
                    sortOrder = List.of(new GridSortOrder<>(grid.getColumnByKey("unternehmen"), SortDirection.ASCENDING));
                }
                break;
            case "Ort (A-Z)":
                if (grid.getColumnByKey("ort") != null) {
                    sortOrder = List.of(new GridSortOrder<>(grid.getColumnByKey("ort"), SortDirection.ASCENDING));
                }
                break;
        }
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

        // Spalte 1: Bezeichnung (Fett)
        grid.addColumn(new ComponentRenderer<>(dto -> {
                    Span title = new Span(dto.getBezeichnung());
                    title.getStyle().set("font-weight", "bold");
                    return title;
                }))
                .setHeader("Stellenbezeichnung")
                .setSortable(true)
                .setAutoWidth(true)
                .setKey("bezeichnung")
                .setComparator((a, b) -> compareStrings(a.getBezeichnung(), b.getBezeichnung()));

        // Spalte 2: Unternehmen
        grid.addColumn(StelleDTO::getUnternehmenName)
                .setHeader("Unternehmen")
                .setSortable(true)
                .setAutoWidth(true)
                .setKey("unternehmen")
                .setComparator((a, b) -> compareStrings(a.getUnternehmenName(), b.getUnternehmenName()));

        // Spalte 3: Ort
        grid.addColumn(StelleDTO::getStadt)
                .setHeader("Ort")
                .setSortable(true)
                .setAutoWidth(true)
                .setKey("ort")
                .setComparator((a, b) -> compareStrings(a.getStadt(), b.getStadt()));

        // Spalte 4: Arbeitszeit
        grid.addColumn(StelleDTO::getArbeitszeit)
                .setHeader("Arbeitszeit")
                .setAutoWidth(true);

        // Spalte 5: Aktionen
        grid.addComponentColumn(dto -> {
            Button detailsBtn = new Button(new Icon(VaadinIcon.ARROW_RIGHT));
            detailsBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            detailsBtn.setTooltipText("Details anzeigen");

            detailsBtn.addClickListener(e ->
                    getUI().ifPresent(ui ->
                            ui.navigate("stelle-details/" + dto.getId())
                    )
            );
            return detailsBtn;
        }).setHeader("Details").setTextAlign(ColumnTextAlign.END).setWidth("100px").setFlexGrow(0);

        // Listener für Sortier-Pfeile im Header -> Combobox updaten
        grid.addSortListener(event -> {
            if (event.getSortOrder().isEmpty()) return;
            String colKey = event.getSortOrder().getFirst().getSorted().getKey();

            if ("bezeichnung".equals(colKey)) sortierung.setValue("Bezeichnung (A-Z)");
            else if ("unternehmen".equals(colKey)) sortierung.setValue("Unternehmen (A-Z)");
            else if ("ort".equals(colKey)) sortierung.setValue("Ort (A-Z)");
        });
    }

    // -------------------------------
    // Daten laden
    // -------------------------------
    private void updateList() {
        alleStellen = stelleService.findAll();
        dataProvider = new ListDataProvider<>(alleStellen);
        grid.setDataProvider(dataProvider);
    }

    // -------------------------------
    // Search Bar Funktionalität aus MainLayout
    // -------------------------------
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        QueryParameters queryParameters = event.getLocation().getQueryParameters();

        if (queryParameters.getParameters().containsKey("search")) {
            String searchTerm = queryParameters.getParameters().get("search").getFirst();

            // Setzt den Wert im Suchfeld -> löst ValueChangeListener aus -> filterList()
            if (suche != null) {
                suche.setValue(searchTerm);
            }
        }
    }
}