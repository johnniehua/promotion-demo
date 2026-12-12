package com.promotion.application.views.Stelle;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.backend.Services.StelleService;
import com.promotion.application.views.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.converter.StringToDoubleConverter;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Autowired;

@RolesAllowed("UNTERNEHMEN") // Angepasst an StelleView (vorher UNTERNEHMER?)
@PageTitle("Stelle bearbeiten")
@Route(value = "stelle-bearbeiten/:id", layout = MainLayout.class)
public class StelleEditView extends VerticalLayout implements BeforeEnterObserver {

    private final StelleService stelleService;
    private StelleDTO dto;

    // Binder für automatische Validierung und Datentransfer
    private final Binder<StelleDTO> binder = new Binder<>(StelleDTO.class);

    // UI-Komponenten als Klassen-Attribute
    private TextField bezeichnung;
    private ComboBox<String> arbeitszeit;
    private TextField gehalt;
    private TextArea beschreibung;
    private TextArea anforderungen;

    private TextField strasse;
    private TextField hausnummer;
    private TextField plz;
    private TextField stadt;

    @Autowired
    public StelleEditView(StelleService stelleService) {
        this.stelleService = stelleService;

        // --- 1. Grundlegendes Layout-Setup ---
        setWidthFull();
        getStyle().set("flex-grow", "1");
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setPadding(true);
        getStyle().set("background-color", "var(--lumo-contrast-5pct)");

        // --- 2. Card Container erstellen ---
        Div card = new Div();
        card.getStyle()
                .set("background-color", "white")
                .set("padding", "40px")
                .set("border-radius", "12px")
                .set("box-shadow", "0 2px 10px rgba(0,0,0,0.05)")
                .set("max-width", "900px")
                .set("width", "100%");

        H2 title = new H2("Stelle bearbeiten");
        title.getStyle().set("margin-top", "0").set("margin-bottom", "30px").set("text-align", "center");

        // --- 3. Komponenten initialisieren ---
        initComponents();

        // --- 4. Form Layout zusammenbauen ---
        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        // Sektion: Details
        H4 sectionDetails = createSectionHeader("Stellendaten");
        formLayout.add(sectionDetails, 2);
        formLayout.add(bezeichnung, 2);
        formLayout.add(arbeitszeit, 1);
        formLayout.add(gehalt, 1);
        formLayout.add(beschreibung, 2);
        formLayout.add(anforderungen, 2);

        // Sektion: Standort
        H4 sectionAddress = createSectionHeader("Einsatzort");
        sectionAddress.getStyle().set("margin-top", "30px");

        formLayout.add(sectionAddress, 2);
        formLayout.add(strasse, 1);
        formLayout.add(hausnummer, 1);
        formLayout.add(plz, 1);
        formLayout.add(stadt, 1);

        // --- 5. Validierung & Binding konfigurieren ---
        configureBindings();

        // --- 6. Buttons ---
        Button speichern = new Button("Änderungen speichern", e -> saveStelle());
        speichern.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        speichern.getStyle().set("min-width", "150px");

        Button zurueck = new Button("Abbrechen", e -> UI.getCurrent().navigate("Unternehmen-profil"));
        zurueck.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout buttonLayout = new HorizontalLayout(zurueck, speichern);
        buttonLayout.setJustifyContentMode(JustifyContentMode.END);
        buttonLayout.setWidthFull();
        buttonLayout.setSpacing(true);
        buttonLayout.getStyle().set("margin-top", "40px");

        card.add(title, formLayout, buttonLayout);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String idParam = event.getRouteParameters().get("id").orElse(null);

        if (idParam == null) {
            Notification.show("Keine ID übergeben!");
            return;
        }

        try {
            Long id = Long.valueOf(idParam);
            this.dto = stelleService.getById(id);

            // Prüfung auf Null, falls ID nicht in DB existiert
            if (this.dto == null) {
                Notification.show("Stelle nicht gefunden!", 3000, Notification.Position.MIDDLE);
                UI.getCurrent().navigate("Unternehmen-profil");
                return;
            }

            // Sicherstellen, dass Adresse-Objekt existiert für Binding
            if (this.dto.getAdresse() == null) {
                this.dto.setAdresse(new AdresseDTO());
            }

            // WICHTIG: Daten aus dem DTO in die UI-Felder laden
            binder.readBean(this.dto);

        } catch (NumberFormatException e) {
            Notification.show("Ungültige ID format.");
        } catch (Exception e) {
            Notification.show("Fehler beim Laden: " + e.getMessage());
        }
    }

    private void initComponents() {
        bezeichnung = new TextField("Stellenbezeichnung");
        arbeitszeit = new ComboBox<>("Arbeitszeit");
        arbeitszeit.setItems("Vollzeit", "Teilzeit", "Praktikum", "Werkstudent");

        gehalt = new TextField("Gehalt (Monat/Brutto)");
        gehalt.setSuffixComponent(new Span("€"));

        beschreibung = new TextArea("Beschreibung");
        beschreibung.setMinHeight("120px");

        anforderungen = new TextArea("Anforderungen");
        anforderungen.setMinHeight("120px");

        strasse = new TextField("Straße");
        hausnummer = new TextField("Nr.");
        plz = new TextField("PLZ");
        stadt = new TextField("Stadt");
    }

    private void configureBindings() {
        // Basisdaten
        binder.forField(bezeichnung)
                .asRequired("Bitte Titel angeben")
                .bind(StelleDTO::getBezeichnung, StelleDTO::setBezeichnung);

        binder.forField(arbeitszeit)
                .asRequired("Bitte Arbeitszeit wählen")
                .bind(StelleDTO::getArbeitszeit, StelleDTO::setArbeitszeit);

        binder.forField(gehalt)
                .asRequired("Bitte Gehalt angeben")
                .withConverter(new StringToDoubleConverter("Muss eine Zahl sein"))
                .bind(StelleDTO::getGehalt, StelleDTO::setGehalt);

        binder.forField(beschreibung)
                .asRequired("Beschreibung darf nicht leer sein")
                .bind(StelleDTO::getBeschreibung, StelleDTO::setBeschreibung);

        binder.forField(anforderungen)
                .asRequired("Anforderungen dürfen nicht leer sein")
                .bind(StelleDTO::getAnforderungen, StelleDTO::setAnforderungen);

        // Adressdaten (Nested)
        binder.forField(strasse).asRequired("Straße fehlt").bind("adresse.strasse");
        binder.forField(hausnummer).asRequired("Nr. fehlt").bind("adresse.hausnummer");
        binder.forField(plz).asRequired("PLZ fehlt").bind("adresse.plz");
        binder.forField(stadt).asRequired("Stadt fehlt").bind("adresse.stadt");
    }

    private void saveStelle() {
        try {
            // Schreibt UI Werte in das DTO (Validierung passiert hier)
            binder.writeBean(this.dto);

            // Update Backend
            stelleService.update(this.dto);

            Notification.show("Änderungen erfolgreich gespeichert!", 3000, Notification.Position.BOTTOM_START)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            UI.getCurrent().navigate("Unternehmen-profil");

        } catch (ValidationException e) {
            Notification.show("Bitte überprüfen Sie die Eingaben.", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } catch (Exception e) {
            Notification.show("Fehler beim Speichern: " + e.getMessage(), 5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private H4 createSectionHeader(String text) {
        H4 header = new H4(text);
        header.getStyle()
                .set("border-bottom", "1px solid var(--lumo-contrast-10pct)")
                .set("padding-bottom", "10px");
        return header;
    }
}