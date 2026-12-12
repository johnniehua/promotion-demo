package com.promotion.application.views.Unternehmen;

import com.promotion.application.DTOs.UnternehmenDTO;
import com.promotion.application.DTOs.AdresseDTO; // Import sicherstellen
import com.promotion.application.backend.Services.UnternehmenService;
import com.promotion.application.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;

@PermitAll
@Route(value = "unternehmen-details", layout = MainLayout.class)
@PageTitle("Unternehmens-Details")
public class UnternehmenDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final UnternehmenService unternehmenService;

    public UnternehmenDetailView(UnternehmenService unternehmenService) {
        this.unternehmenService = unternehmenService;

        // Layout-Basis
        setSizeFull();
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setPadding(true);
        getStyle().set("background-color", "var(--lumo-contrast-5pct)"); // Leichter Kontrast zum Hintergrund
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Long unternehmenId) {
        removeAll();

        if (unternehmenId == null) {
            add(new H2("Kein Unternehmen ausgewählt"));
            return;
        }

        UnternehmenDTO dto = unternehmenService.getById(unternehmenId);
        if (dto == null) {
            add(new H2("Unternehmen nicht gefunden"));
            return;
        }

        // --- Haupt-Card ---
        VerticalLayout card = new VerticalLayout();
        card.setMaxWidth("800px");
        card.setWidthFull();
        card.setPadding(true);
        card.setSpacing(true);

        // Styling für die Card (Schatten, Runde Ecken, Weißer Hintergrund)
        card.getStyle()
                .set("background-color", "var(--lumo-base-color)")
                .set("box-shadow", "var(--lumo-box-shadow-m)")
                .set("border-radius", "var(--lumo-border-radius-l)");

        // --- Header Bereich (Titel & Icon) ---
        H2 title = new H2(dto.getFirmenname());
        title.getStyle().set("margin", "0");

        Icon companyIcon = VaadinIcon.HOME.create();
        companyIcon.setSize("24px");
        companyIcon.setColor("var(--lumo-primary-color)");

        HorizontalLayout header = new HorizontalLayout(companyIcon, title);
        header.setAlignItems(Alignment.CENTER);
        header.setSpacing(true);

        // --- Form Layout für Daten ---
        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2) // Ab 500px zweispaltig
        );

        // Sektion 1: Basis & Kontakt
        formLayout.add(createSectionHeader(VaadinIcon.INFO_CIRCLE, "Allgemeine Informationen"), 2);
        formLayout.add(createReadOnlyField("Branche", dto.getBranche()));
        formLayout.add(createReadOnlyField("Rolle", dto.getRolle())); // Falls relevant für Anzeige

        formLayout.add(createSectionHeader(VaadinIcon.PHONE, "Kontakt"), 2);
        formLayout.add(createReadOnlyField("E-Mail", dto.getEmail()));
        formLayout.add(createReadOnlyField("Telefon", dto.getTelefonnummer()));

        // Sektion 2: Adresse
        formLayout.add(createSectionHeader(VaadinIcon.MAP_MARKER, "Anschrift"), 2);

        AdresseDTO adr = dto.getAdresse();
        if (adr != null) {
            formLayout.add(createReadOnlyField("Straße & Hausnummer", adr.getStrasse() + " " + adr.getHausnummer()));
            formLayout.add(createReadOnlyField("PLZ & Ort", adr.getPlz() + " " + adr.getStadt()));
        } else {
            formLayout.add(createReadOnlyField("Adresse", "Keine Daten vorhanden"), 2);
        }

        card.add(header, formLayout);

        // --- Footer / Actions ---
        Button backButton = new Button("Zurück zur Liste", VaadinIcon.ARROW_LEFT.create());
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        backButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("unternehmenssuche")));

        add(card, backButton);
    }

    // Hilfsmethode: Erstellt eine kleine Überschrift mit Icon für Sektionen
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

    // Hilfsmethode: Erstellt ein schreibgeschütztes Textfeld
    private TextField createReadOnlyField(String label, String value) {
        TextField field = new TextField(label);
        field.setValue(value != null ? value : "-");
        field.setReadOnly(true);
        field.setWidthFull();
        return field;
    }
}