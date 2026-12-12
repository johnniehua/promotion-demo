package com.promotion.application.views.Stelle;

import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.backend.Services.StelleService;
import com.promotion.application.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;

@PermitAll
@Route(value = "stelle-details", layout = MainLayout.class)
@PageTitle("Stellen-Details")
public class StelleDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final StelleService stelleService;

    public StelleDetailView(StelleService stelleService) {
        this.stelleService = stelleService;

        // Layout-Basis (ähnlich UnternehmenDetailView)
        setSizeFull();
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setPadding(true);
        getStyle().set("background-color", "var(--lumo-contrast-5pct)");
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Long stelleId) {
        removeAll();

        if (stelleId == null) {
            add(new H2("Keine Stelle ausgewählt"));
            return;
        }

        StelleDTO dto = stelleService.getById(stelleId);
        if (dto == null) {
            add(new H2("Stelle nicht gefunden"));
            return;
        }

        // --- Haupt-Card ---
        VerticalLayout card = new VerticalLayout();
        card.setMaxWidth("900px"); // Etwas breiter als Unternehmen, wegen Texten
        card.setWidthFull();
        card.setPadding(true);
        card.setSpacing(true);

        // Styling für die Card
        card.getStyle()
                .set("background-color", "var(--lumo-base-color)")
                .set("box-shadow", "var(--lumo-box-shadow-m)")
                .set("border-radius", "var(--lumo-border-radius-l)");

        // --- Header Bereich (Icon & Titel) ---
        Icon jobIcon = VaadinIcon.BRIEFCASE.create();
        jobIcon.setSize("24px");
        jobIcon.setColor("var(--lumo-primary-color)");

        H2 title = new H2(dto.getBezeichnung());
        title.getStyle().set("margin", "0");

        HorizontalLayout header = new HorizontalLayout(jobIcon, title);
        header.setAlignItems(Alignment.CENTER);
        header.setSpacing(true);

        // --- Form Layout für Daten ---
        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        // Sektion 1: Eckdaten
        formLayout.add(createSectionHeader(VaadinIcon.INFO_CIRCLE, "Eckdaten"), 2);
        formLayout.add(createReadOnlyField("Unternehmen", dto.getUnternehmenName()));
        formLayout.add(createReadOnlyField("Arbeitszeit", dto.getArbeitszeit()));
        formLayout.add(createReadOnlyField("Gehalt", dto.getGehalt() + " €"));

        // Sektion 2: Ort
        formLayout.add(createSectionHeader(VaadinIcon.MAP_MARKER, "Einsatzort"), 2);
        String fullAddress = dto.getStrasse() + " " + dto.getHausnummer();
        String city = dto.getPlz() + " " + dto.getStadt();
        formLayout.add(createReadOnlyField("Straße & Nr.", fullAddress));
        formLayout.add(createReadOnlyField("PLZ & Ort", city));

        // Sektion 3: Details (Volle Breite)
        formLayout.add(createSectionHeader(VaadinIcon.FILE_TEXT, "Details zur Stelle"), 2);

        TextArea descField = createReadOnlyTextArea("Beschreibung", dto.getBeschreibung());
        formLayout.add(descField, 2);

        TextArea reqField = createReadOnlyTextArea("Anforderungen", dto.getAnforderungen());
        formLayout.add(reqField, 2);

        card.add(header, formLayout);

        // --- Footer / Actions ---
        Button backButton = new Button("Zurück zur Übersicht", VaadinIcon.ARROW_LEFT.create());
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        backButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("stellen")));

        add(card, backButton);
    }

    // Hilfsmethode: Überschriften mit Icon
    private Component createSectionHeader(VaadinIcon icon, String text) {
        Icon i = icon.create();
        i.setSize("16px");
        i.getStyle().set("color", "var(--lumo-tertiary-text-color)");

        H3 label = new H3(text);
        label.getStyle().set("font-size", "var(--lumo-font-size-m)")
                .set("color", "var(--lumo-tertiary-text-color)")
                .set("margin", "0");

        HorizontalLayout hl = new HorizontalLayout(i, label);
        hl.setAlignItems(Alignment.CENTER);
        hl.getStyle().set("margin-top", "var(--lumo-space-l)");
        hl.getStyle().set("border-bottom", "1px solid var(--lumo-contrast-10pct)");
        hl.setWidthFull();

        return hl;
    }

    // Hilfsmethode: Schreibgeschütztes Textfeld (Einzeilig)
    private TextField createReadOnlyField(String label, String value) {
        TextField field = new TextField(label);
        field.setValue(value != null ? value : "-");
        field.setReadOnly(true);
        field.setWidthFull();
        return field;
    }

    // Hilfsmethode: Schreibgeschütztes TextArea (Mehrzeilig)
    private TextArea createReadOnlyTextArea(String label, String value) {
        TextArea area = new TextArea(label);
        area.setValue(value != null ? value : "-");
        area.setReadOnly(true);
        area.setWidthFull();
        area.setMinHeight("100px"); // Mindesthöhe damit man Text sieht
        return area;
    }
}