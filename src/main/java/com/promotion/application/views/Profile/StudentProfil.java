package com.promotion.application.views.Profile;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.Fachbereich;
import com.promotion.application.DTOs.StudentDTO;
import com.promotion.application.backend.Services.RegistrierungService;
import com.promotion.application.backend.Services.StudentService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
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
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.theme.lumo.LumoUtility.Gap;
import jakarta.annotation.security.RolesAllowed;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@RolesAllowed("STUDENT")
@PageTitle("Student-Profil")
@Route("student-profil")
@Menu(order = 2, icon = LineAwesomeIconUrl.USER)
public class StudentProfil extends Composite<VerticalLayout> {

    private final StudentService studentService;
    private final RegistrierungService registrierungService;

    // Verbindung zwischen DTOs und UI-Feldern
    private final Binder<StudentDTO> binder = new Binder<>(StudentDTO.class);

    // --- UI-Komponenten: Persönliche Daten ---
    private final TextField tfBenutzername = new TextField("Benutzername");
    private final TextField tfVorname = new TextField("Vorname");
    private final TextField tfNachname = new TextField("Nachname");
    private final DatePicker dpGeburtsdatum = new DatePicker("Geburtsdatum");
    private final EmailField tfEmail = new EmailField("Email");
    private final TextField tfMatrikelnummer = new TextField("Matrikelnummer");
    private final ComboBox<Fachbereich> cbFachbereich = new ComboBox<>("Fachbereich");

    // --- UI-Komponenten: Adresse ---
    private final TextField tfStrasse = new TextField("Straße");
    private final TextField tfHausnummer = new TextField("Hausnummer");
    private final TextField tfPlz = new TextField("PLZ");
    private final TextField tfStadt = new TextField("Stadt");

    // --- Buttons ---
    private final Button btnEdit = new Button("Bearbeiten");
    private final Button btnSave = new Button("Speichern");
    private final Button btnCancel = new Button("Abbrechen");

    private StudentDTO currentUser; // Hält den aktuellen User

    public StudentProfil(StudentService studentService,
                         RegistrierungService registrierungService) {
        this.studentService = studentService;
        this.registrierungService = registrierungService;

        // --- Container Inhalt der Seite ---
        VerticalLayout layoutColumn2 = new VerticalLayout();

        // --- Layout Einstellungen ---
        getContent().setWidth("100%");
        getContent().setHeight("min-content"); // WICHTIG: min-content statt setSizeFull
        getContent().setJustifyContentMode(JustifyContentMode.START);
        getContent().setAlignItems(Alignment.CENTER);

        layoutColumn2.setWidth("100%");
        layoutColumn2.setMaxWidth("800px");
        layoutColumn2.setHeight("min-content");
        layoutColumn2.setSpacing(true);

        // --- Überschrift: Persönlich ---
        Component h3Persoenlich = createSectionHeader(VaadinIcon.USER_CARD, "Persönliche Angaben");

        // --- FormLayout: Persönlich ---
        FormLayout formLayoutPersoenlich = new FormLayout();
        formLayoutPersoenlich.setWidth("100%");

        // Konfiguration der Fachbereich-ComboBox
        cbFachbereich.setItems(Fachbereich.values());
        cbFachbereich.setItemLabelGenerator(Object::toString);

        formLayoutPersoenlich.add(
                tfBenutzername,
                tfVorname,
                tfNachname,
                dpGeburtsdatum,
                tfEmail,
                tfMatrikelnummer,
                cbFachbereich
        );

        // --- Überschrift: Adresse ---
        Component h4Adresse = createSectionHeader(VaadinIcon.MAP_MARKER, "Anschrift");
        h4Adresse.getStyle().set("margin-top", "20px");

        // --- FormLayout: Adresse ---
        FormLayout formLayoutAdresse = new FormLayout();
        formLayoutAdresse.setWidth("100%");
        formLayoutAdresse.add(tfStrasse, tfHausnummer, tfPlz, tfStadt);

        // --- Binder & Validierung konfigurieren ---
        configureBinder();
        configureUsernameValidation();

        // --- Button Container ---
        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.addClassName(Gap.MEDIUM);
        buttonLayout.setWidth("100%");
        // WICHTIG: Flex-grow entfernt, damit Layout kompakt bleibt
        buttonLayout.setJustifyContentMode(JustifyContentMode.START);
        buttonLayout.getStyle().set("margin-top", "20px");

        configureButtons();
        buttonLayout.add(btnEdit, btnSave, btnCancel);

        // --- Aufbau der Seite ---
        layoutColumn2.add(h3Persoenlich);
        layoutColumn2.add(formLayoutPersoenlich);
        layoutColumn2.add(h4Adresse);
        layoutColumn2.add(formLayoutAdresse);
        layoutColumn2.add(buttonLayout);

        // --- Daten laden ---
        Long studentId = (Long) VaadinSession.getCurrent().getAttribute("userId");
        if(studentId != null) {
            loadData(studentId);
        } else {
            Notification.show("Fehler: Keine User-ID in Session gefunden.");
        }

        getContent().add(layoutColumn2);
        // WICHTIG: FlexGrow für den Hauptcontainer setzen, damit er bei Bedarf Platz nimmt, aber nicht erzwingt
        getContent().setFlexGrow(1, layoutColumn2);
    }

    private void configureBinder() {
        // --- Mapping Persönliche Daten mit Validierung ---

        binder.forField(tfBenutzername)
                .asRequired("Benutzername ist erforderlich")
                .bind(StudentDTO::getBenutzername, StudentDTO::setBenutzername);

        binder.forField(tfVorname)
                .asRequired("Vorname ist erforderlich")
                .bind(StudentDTO::getVorname, StudentDTO::setVorname);

        binder.forField(tfNachname)
                .asRequired("Nachname ist erforderlich")
                .bind(StudentDTO::getNachname, StudentDTO::setNachname);

        binder.forField(dpGeburtsdatum)
                .asRequired("Geburtsdatum ist erforderlich")
                .bind(StudentDTO::getGeburtsdatum, StudentDTO::setGeburtsdatum);

        binder.forField(tfMatrikelnummer)
                .asRequired("Matrikelnummer ist erforderlich")
                .bind(StudentDTO::getMatrikelnummer, StudentDTO::setMatrikelnummer);

        binder.forField(cbFachbereich)
                .asRequired("Fachbereich ist erforderlich")
                .bind(StudentDTO::getFachbereich, StudentDTO::setFachbereich);

        // Email Read-Only, aber gebunden
        binder.forField(tfEmail)
                .bind(StudentDTO::getEmail, StudentDTO::setEmail);

        // --- Mapping Adresse (Nested DTO) mit Validierung ---

        binder.forField(tfStrasse)
                .asRequired("Straße ist erforderlich")
                .bind(
                        s -> s.getAdresse() != null ? s.getAdresse().getStrasse() : "",
                        (s, v) -> { ensureAdresseExists(s); s.getAdresse().setStrasse(v); }
                );

        binder.forField(tfHausnummer)
                .asRequired("Hausnummer ist erforderlich")
                .bind(
                        s -> s.getAdresse() != null ? s.getAdresse().getHausnummer() : "",
                        (s, v) -> { ensureAdresseExists(s); s.getAdresse().setHausnummer(v); }
                );

        binder.forField(tfPlz)
                .asRequired("PLZ ist erforderlich")
                .bind(
                        s -> s.getAdresse() != null ? s.getAdresse().getPlz() : "",
                        (s, v) -> { ensureAdresseExists(s); s.getAdresse().setPlz(v); }
                );

        binder.forField(tfStadt)
                .asRequired("Stadt ist erforderlich")
                .bind(
                        s -> s.getAdresse() != null ? s.getAdresse().getStadt() : "",
                        (s, v) -> { ensureAdresseExists(s); s.getAdresse().setStadt(v); }
                );

        // Listener für den Save-Button (Validierung)
        binder.addStatusChangeListener(event -> {
            boolean binderValid = event.getBinder().isValid();
            boolean usernameValid = !tfBenutzername.isInvalid();
            btnSave.setEnabled(binderValid && usernameValid);
        });
    }

    /**
     * Hilfsmethode: Stellt sicher, dass das AdresseDTO im StudentDTO nicht null ist.
     */
    private void ensureAdresseExists(StudentDTO student) {
        if (student.getAdresse() == null) {
            student.setAdresse(new AdresseDTO());
        }
    }

    private void configureUsernameValidation() {
        tfBenutzername.setValueChangeMode(ValueChangeMode.LAZY);

        tfBenutzername.addValueChangeListener(event -> {
            String neuerName = event.getValue();
            String alterName = (currentUser != null) ? currentUser.getBenutzername() : "";

            if (neuerName == null || neuerName.isBlank()) {
                return;
            }

            if (neuerName.contains("@")) {
                tfBenutzername.setErrorMessage("Benutzername darf kein '@' enthalten");
                tfBenutzername.setInvalid(true);
                btnSave.setEnabled(false);
                return;
            }

            if (!neuerName.equals(alterName)) {
                boolean istVergeben = registrierungService.isUsernameTaken(neuerName);
                if (istVergeben) {
                    tfBenutzername.setErrorMessage("Benutzername leider schon vergeben");
                    tfBenutzername.setInvalid(true);
                    btnSave.setEnabled(false);
                } else {
                    tfBenutzername.setInvalid(false);
                    // Trigger Binder Check um Button zu aktivieren
                    binder.validate();
                }
            } else {
                tfBenutzername.setInvalid(false);
                binder.validate();
            }
        });
    }

    private void configureButtons() {
        // Edit Button
        btnEdit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btnEdit.setIcon(VaadinIcon.EDIT.create());
        btnEdit.addClickListener(e -> setReadMode(false));

        // Save Button
        btnSave.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btnSave.setIcon(VaadinIcon.CHECK.create());
        btnSave.setVisible(false);
        btnSave.addClickListener(e -> saveChanges());

        // Cancel Button
        btnCancel.setIcon(VaadinIcon.CLOSE.create());
        btnCancel.setVisible(false);
        btnCancel.addClickListener(e -> {
            binder.readBean(currentUser);
            tfBenutzername.setInvalid(false);
            setReadMode(true);
        });
    }

    private void loadData(Long id) {
        currentUser = studentService.getById(id);

        if (currentUser != null) {
            // Falls der User in der DB noch gar keine Adresse hat,
            // initialisieren wir eine leere, damit die Felder nicht gesperrt bleiben
            if (currentUser.getAdresse() == null) {
                currentUser.setAdresse(new AdresseDTO());
            }
            binder.readBean(currentUser);
        }
        setReadMode(true);
    }

    private void setReadMode(boolean readOnly) {
        // Persönliche Felder
        tfBenutzername.setReadOnly(readOnly);
        tfVorname.setReadOnly(readOnly);
        tfNachname.setReadOnly(readOnly);
        dpGeburtsdatum.setReadOnly(readOnly);
        tfMatrikelnummer.setReadOnly(readOnly);
        cbFachbereich.setReadOnly(readOnly);

        // Adress Felder
        tfStrasse.setReadOnly(readOnly);
        tfHausnummer.setReadOnly(readOnly);
        tfPlz.setReadOnly(readOnly);
        tfStadt.setReadOnly(readOnly);

        // Email immer Read-Only
        tfEmail.setReadOnly(true);

        // Buttons
        btnEdit.setVisible(readOnly);
        btnSave.setVisible(!readOnly);
        btnCancel.setVisible(!readOnly);

        if (!readOnly) {
            // Prüfen ob Validierung OK ist beim Wechsel in Edit-Modus
            btnSave.setEnabled(!tfBenutzername.isInvalid() && binder.isValid());
        }
    }

    private void saveChanges() {
        if (tfBenutzername.isInvalid()) {
            Notification.show("Bitte beheben Sie die Fehler vor dem Speichern.");
            return;
        }

        if (binder.isValid()) {
            try {
                binder.writeBean(currentUser);

                // Double-Check Backend (Race Condition)
                StudentDTO dbUser = studentService.getById(currentUser.getId());
                if (!currentUser.getBenutzername().equals(dbUser.getBenutzername())
                        && registrierungService.isUsernameTaken(currentUser.getBenutzername())) {
                    Notification.show("Fehler: Benutzername wurde zwischenzeitlich vergeben.");
                    return;
                }

                studentService.update(currentUser);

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

    // Hilfsmethode für schöne Überschriften (aus UnternehmenProfil übernommen)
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