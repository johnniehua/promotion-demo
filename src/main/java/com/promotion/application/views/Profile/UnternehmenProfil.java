package com.promotion.application.views.Profile;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.DTOs.UnternehmenDTO;
import com.promotion.application.backend.Services.RegistrierungService;
import com.promotion.application.backend.Services.StelleService;
import com.promotion.application.backend.Services.UnternehmenService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.promotion.application.views.Stelle.StelleView;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import jakarta.annotation.security.RolesAllowed;

@RolesAllowed("UNTERNEHMEN")
@PageTitle("Unternehmer-Profil")
@Route("Unternehmen-profil")
public class UnternehmenProfil extends Composite<VerticalLayout> {

    private final StelleService stelleService;
    private final UnternehmenService unternehmenService;
    private final RegistrierungService registrierungService; // Service für Uniqueness-Check

    // Verbindung zwischen DTOs und Text Feldern
    private final Binder<UnternehmenDTO> binder = new Binder<>(UnternehmenDTO.class);

    // Unternehmensdaten
    private final TextField tfBenutzername = new TextField("Benutzername");
    private final TextField tfFirmenname = new TextField("Firmenname");
    private final TextField tfBranche = new TextField("Branche");
    private final TextField tfTelefon = new TextField("Telefon");
    private final EmailField tfEmail = new EmailField("Email");

    // Adressdaten
    private final TextField tfStrasse = new TextField("Straße");
    private final TextField tfHausnummer = new TextField("Hausnummer");
    private final TextField tfPlz = new TextField("PLZ");
    private final TextField tfStadt = new TextField("Stadt");

    private final Button btnEdit = new Button("Bearbeiten");
    private final Button btnSave = new Button("Speichern");
    private final Button btnCancel = new Button("Abbrechen");

    private UnternehmenDTO currentUser; // Hält den aktuellen User

    public UnternehmenProfil(StelleService stelleService,
                             UnternehmenService unternehmenService,
                             RegistrierungService registrierungService) {
        this.stelleService = stelleService;
        this.unternehmenService = unternehmenService;
        this.registrierungService = registrierungService;

        // --- Container Inhalt der Seite ---
        VerticalLayout layoutColumn2 = new VerticalLayout();

        // --- Layout Einstellungen ---
        getContent().setWidth("100%");
        getContent().setHeight("min-content");
        getContent().setJustifyContentMode(JustifyContentMode.START);
        getContent().setAlignItems(Alignment.CENTER);

        layoutColumn2.setWidth("100%");
        layoutColumn2.setMaxWidth("800px");
        layoutColumn2.setHeight("min-content");
        layoutColumn2.setSpacing(true);

        // --- Überschrift ---
        Component h3 = createSectionHeader(VaadinIcon.HOME, "Profil Daten");

        // --- FormLayout ---
        FormLayout formLayout = new FormLayout();
        formLayout.setWidth("100%");

        // Felder hinzufügen
        formLayout.add(tfBenutzername, tfFirmenname, tfBranche, tfTelefon, tfEmail);

        Component h4Adresse = createSectionHeader(VaadinIcon.MAP_MARKER, "Anschrift");
        h4Adresse.getStyle().set("margin-top", "20px");

        FormLayout formLayoutAdresse = new FormLayout();
        formLayoutAdresse.setWidth("100%");
        formLayoutAdresse.add(tfStrasse, tfHausnummer, tfPlz, tfStadt);
        // --- Binder & Validierung Konfiguration ---
        configureBinder();
        configureUsernameValidation();

        // --- Button Container ---
        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.addClassName(Gap.MEDIUM);
        buttonLayout.setWidth("100%");
        buttonLayout.getStyle().set("flex-grow", "1");

        // --- Buttons Konfigurieren ---
        configureButtons();
        buttonLayout.add(btnEdit, btnSave, btnCancel);

        // --- Aufbau der Seite ---
        layoutColumn2.add(h3);
        layoutColumn2.add(formLayout);
        layoutColumn2.add(h4Adresse);
        layoutColumn2.add(formLayoutAdresse);
        layoutColumn2.add(buttonLayout);
        // --- Job Posting Button ---
        layoutColumn2.add(createJobButtonContainer());

        // --- Grid Bereich ---
        Long unternehmenId = (Long) VaadinSession.getCurrent().getAttribute("userId");
        if(unternehmenId != null) {
            Grid<StelleDTO> stellenGrid = createStellenGrid(stelleService);
            stellenGrid.setItems(stelleService.findByUnternehmen(unternehmenId));
            H3 headingStellen = new H3("Meine Stellenausschreibungen");
            headingStellen.setWidth("100%");
            layoutColumn2.add(headingStellen, stellenGrid);

            // DATEN LADEN BEIM START
            loadData(unternehmenId);
        } else {
            Notification.show("Fehler: Keine User-ID in Session gefunden.");
        }

        getContent().add(layoutColumn2);
        getContent().setFlexGrow(1, layoutColumn2);
    }

    private void configureBinder() {
        binder.forField(tfBenutzername)
                .asRequired("Benutzername ist erforderlich")
                .bind(UnternehmenDTO::getBenutzername, UnternehmenDTO::setBenutzername);

        binder.forField(tfFirmenname)
                .asRequired("Firmenname ist erforderlich")
                .bind(UnternehmenDTO::getFirmenname, UnternehmenDTO::setFirmenname);

        binder.forField(tfBranche)
                .asRequired("Branche ist erforderlich")
                .bind(UnternehmenDTO::getBranche, UnternehmenDTO::setBranche);

        binder.forField(tfTelefon)
                .asRequired("Telefon ist erforderlich")
                .bind(UnternehmenDTO::getTelefonnummer, UnternehmenDTO::setTelefonnummer);

        binder.forField(tfStrasse)
                .asRequired("Straße ist erforderlich")
                .bind(
                        u -> u.getAdresse() != null ? u.getAdresse().getStrasse() : "",
                        (u, v) -> { ensureAdresseExists(u); u.getAdresse().setStrasse(v); }
                );

        binder.forField(tfHausnummer)
                .asRequired("Hausnummer ist erforderlich")
                .bind(
                        u -> u.getAdresse() != null ? u.getAdresse().getHausnummer() : "",
                        (u, v) -> { ensureAdresseExists(u); u.getAdresse().setHausnummer(v); }
                );

        binder.forField(tfPlz)
                .asRequired("PLZ ist erforderlich")
                .bind(
                        u -> u.getAdresse() != null ? u.getAdresse().getPlz() : "",
                        (u, v) -> { ensureAdresseExists(u); u.getAdresse().setPlz(v); }
                );

        binder.forField(tfStadt)
                .asRequired("Stadt ist erforderlich")
                .bind(
                        u -> u.getAdresse() != null ? u.getAdresse().getStadt() : "",
                        (u, v) -> { ensureAdresseExists(u); u.getAdresse().setStadt(v); }
                );

        // Read-Only im UI, aber trotzdem gebunden um korrekt angezeigt zu werden
        binder.forField(tfEmail)
                .bind(UnternehmenDTO::getEmail, UnternehmenDTO::setEmail);

        binder.addStatusChangeListener(event -> {
            // Prüft, ob alle Binder-Felder valide sind
            boolean binderValid = event.getBinder().isValid();
            boolean usernameValid = !tfBenutzername.isInvalid();
            btnSave.setEnabled(binderValid && usernameValid);
        });
    }

    /**
     * Konfiguriert die Live-Validierung für den Benutzernamen.
     * Prüft bei Änderung, ob der Name schon vergeben ist.
     */
    private void configureUsernameValidation() {
        tfBenutzername.setValueChangeMode(ValueChangeMode.LAZY);
        tfBenutzername.addValueChangeListener(event -> {
            String neuerName = event.getValue();
            String alterName = (currentUser != null) ? currentUser.getBenutzername() : "";

            if (neuerName.contains("@")) {
                tfBenutzername.setErrorMessage("Benutzername darf kein '@' enthalten");
                tfBenutzername.setInvalid(true);
                btnSave.setEnabled(false);
                return;
            }

            if (neuerName == null || neuerName.isBlank()) {
                return;
            }

            // 2. Prüfung: Nur Datenbank checken, wenn sich der Name wirklich geändert hat.
            //    Man darf seinen eigenen, aktuellen Namen behalten.
            if (!neuerName.equals(alterName)) {
                boolean istVergeben = registrierungService.isUsernameTaken(neuerName);

                if (istVergeben) {
                    tfBenutzername.setErrorMessage("Benutzername leider schon vergeben");
                    tfBenutzername.setInvalid(true);
                    btnSave.setEnabled(false); // Speichern verhindern
                } else {
                    tfBenutzername.setInvalid(false);
                    btnSave.setEnabled(true); // Speichern erlauben
                }
            } else {
                // Name ist unverändert (der eigene), also gültig
                tfBenutzername.setInvalid(false);
                btnSave.setEnabled(true);
            }
        });
    }

    private void configureButtons() {
        // Edit Button (Primary)
        btnEdit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btnEdit.setIcon(VaadinIcon.EDIT.create());
        btnEdit.addClickListener(e -> setReadMode(false)); // Bearbeiten aktivieren

        // Save Button (Primary, initial unsichtbar)
        btnSave.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btnSave.setIcon(VaadinIcon.CHECK.create());
        btnSave.setVisible(false);
        btnSave.addClickListener(e -> saveChanges());

        // Cancel Button (Secondary, initial unsichtbar)
        btnCancel.setIcon(VaadinIcon.CLOSE.create());
        btnCancel.setVisible(false);
        btnCancel.addClickListener(e -> {
            binder.readBean(currentUser); // Alte Daten wiederherstellen
            tfBenutzername.setInvalid(false); // Fehlermeldungen zurücksetzen
            setReadMode(true); // Zurück zum Lesemodus
        });
    }

    private void loadData(Long id) {
        currentUser = unternehmenService.getById(id);

        if (currentUser != null) {
            ensureAdresseExists(currentUser);
            // binder.readBean lädt die Daten in die UI, speichert aber noch nicht zurück ins DTO
            binder.readBean(currentUser);
        }

        // Initial alles sperren
        setReadMode(true);
    }

    private void setReadMode(boolean readOnly) {
        // Felder sperren/entsperren
        tfBenutzername.setReadOnly(readOnly);
        tfFirmenname.setReadOnly(readOnly);
        tfBranche.setReadOnly(readOnly);
        tfTelefon.setReadOnly(readOnly);
        tfStrasse.setReadOnly(readOnly);
        tfHausnummer.setReadOnly(readOnly);
        tfPlz.setReadOnly(readOnly);
        tfStadt.setReadOnly(readOnly);

        // E-Mail bleibt IMMER Read-Only, darf nicht geändert werden
        tfEmail.setReadOnly(true);

        // Buttons umschalten
        btnEdit.setVisible(readOnly);
        btnSave.setVisible(!readOnly);
        btnCancel.setVisible(!readOnly);

        // Falls wir in den Edit-Modus wechseln, sicherstellen, dass Save aktiv ist (sofern kein Fehler anliegt)
        if (!readOnly) {
            btnSave.setEnabled(!tfBenutzername.isInvalid());
        }
    }

    private void saveChanges() {
        // Sicherheitscheck vor dem Speichern
        if (tfBenutzername.isInvalid()) {
            Notification.show("Bitte beheben Sie die Fehler vor dem Speichern.");
            return;
        }
        if (binder.isValid()) {
            try {
                // Schreibt UI-Daten in das DTO (currentUser)
                binder.writeBean(currentUser);

                // Prüfen, ob Name geändert wurde UND vergeben ist
                UnternehmenDTO dbUser = unternehmenService.getById(currentUser.getId());
                if (!currentUser.getBenutzername().equals(dbUser.getBenutzername())
                        && registrierungService.isUsernameTaken(currentUser.getBenutzername())) {
                    Notification.show("Fehler: Benutzername wurde zwischenzeitlich vergeben.");
                    return;
                }

                unternehmenService.update(currentUser);

                Notification.show("Profil erfolgreich aktualisiert", 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

                setReadMode(true);

            } catch (ValidationException e) {
                Notification.show("Bitte überprüfen Sie die Eingaben.");
            } catch (Exception e) {
                Notification.show("Fehler beim Speichern: " + e.getMessage());
            }
        }
    }

    private VerticalLayout createJobButtonContainer() {
        VerticalLayout jobButtonContainer = new VerticalLayout();
        jobButtonContainer.setWidthFull();
        jobButtonContainer.setPadding(true);
        jobButtonContainer.setSpacing(true);
        jobButtonContainer.getStyle().set("background-color", "white");
        jobButtonContainer.getStyle().set("border-radius", "12px");
        jobButtonContainer.getStyle().set("box-shadow", "0 4px 12px rgba(0,0,0,0.1)");
        jobButtonContainer.getStyle().set("margin-top", "20px");
        jobButtonContainer.setAlignItems(Alignment.CENTER);

        Button jobPostingButton = new Button("Stellenausschreibung erstellen", event -> {
            UI.getCurrent().navigate(StelleView.class);
        });
        jobPostingButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        jobPostingButton.setIcon(VaadinIcon.PLUS_CIRCLE.create());
        jobPostingButton.setWidth("450px");
        jobButtonContainer.add(jobPostingButton);
        return jobButtonContainer;
    }

    private Grid<StelleDTO> createStellenGrid(StelleService stelleService) {
        Grid<StelleDTO> grid = new Grid<>(StelleDTO.class, false);
        grid.setWidthFull();

        // --- Dynamische Höhe & Scroll-Logik ---
        grid.setAllRowsVisible(true);
        grid.getStyle().set("max-height", "400px");
        grid.getStyle().set("overflow-y", "auto");

        // Optional: Einen Rahmen hinzufügen, damit man das Grid besser erkennt
        grid.getStyle().set("border", "1px solid #e0e0e0");


        // --- Spalten Definition ---
        grid.addColumn(StelleDTO::getBezeichnung).setHeader("Bezeichnung");
        grid.addColumn(StelleDTO::getArbeitszeit).setHeader("Arbeitszeit");
        grid.addColumn(StelleDTO::getStadt).setHeader("Ort");

        grid.addComponentColumn(dto -> {
            Button editbutton = new Button("Bearbeiten",VaadinIcon.EDIT.create(), e -> {
                try {
                    UI.getCurrent().navigate("stelle-bearbeiten/" + dto.getId());
                } catch (Exception ex) {
                    Notification.show("Fehler beim Bearbeiten: " + ex.getMessage());
                }
            });
            editbutton.addThemeVariants(ButtonVariant.LUMO_PRIMARY,ButtonVariant.LUMO_SMALL);
            return editbutton;
        }).setHeader("Aktionen");

        grid.addComponentColumn(dto -> {
            Button delete = new Button("Löschen",VaadinIcon.TRASH.create());
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            delete.addClickListener(e -> {
                stelleService.deleteById(dto.getId());
                // Grid aktualisieren
                grid.setItems(
                        stelleService.findByUnternehmen(
                                (Long) VaadinSession.getCurrent().getAttribute("userId")
                        )
                );
            });
            return delete;
        }).setHeader("Löschen");

        return grid;
    }

    // Hilfsmethode für Nested-Binding
    private void ensureAdresseExists(UnternehmenDTO unternehmen) {
        if (unternehmen.getAdresse() == null) {
            unternehmen.setAdresse(new AdresseDTO());
        }
    }

    private Component createSectionHeader(VaadinIcon icon, String text) {
        Icon i = icon.create();
        i.setSize("18px");
        i.getStyle().set("color", "var(--lumo-primary-text-color)");

        H3 label = new H3(text);
        label.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("color", "var(--lumo-primary-text-color)")
                .set("margin", "0");

        HorizontalLayout hl = new HorizontalLayout(i, label);
        hl.setAlignItems(Alignment.CENTER);
        hl.getStyle().set("margin-top", "var(--lumo-space-l)");
        hl.getStyle().set("border-bottom", "1px solid var(--lumo-contrast-10pct)");
        hl.setWidthFull();

        return hl;
    }
}