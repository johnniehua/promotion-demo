package com.promotion.application.registration;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.Fachbereich;
import com.promotion.application.DTOs.RegisterDTOs.BasisRegistrierungDTO;
import com.promotion.application.DTOs.RegisterDTOs.StudentRegistrierungDTO;
import com.promotion.application.DTOs.RegisterDTOs.UnternehmenRegistrierungDTO;
import com.promotion.application.login.LoginControl;
import com.promotion.application.registration.RegistrationResult.RegistrationEmailAlreadyRegistered;
import com.promotion.application.registration.RegistrationResult.RegistrationResult;
import com.promotion.application.registration.RegistrationResult.RegistrationSuccess;
import com.promotion.application.registration.RegistrationResult.RegistrationUsernameAlreadyRegistered;
import com.promotion.application.views.HomeView.HomeView;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class RegistrationForm extends Composite<VerticalLayout> {

    // --- Constants ---
    private static final String ROLE_STUDENT = "STUDENT";
    private static final String ROLE_COMPANY = "UNTERNEHMEN";
    private static final String PATTERN_PASSWORD = "^(?=.*[0-9])(?=.*[a-zA-Z]).{8,24}$";
    private static final String PATTERN_EMAIL = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    // --- Services ---
    private final RegistrationControl registrationControl;
    private final LoginControl loginControl;

    // --- Layout Containers ---
    private final VerticalLayout step1Container = new VerticalLayout();
    private final VerticalLayout step2Container = new VerticalLayout();
    private final VerticalLayout step3Container = new VerticalLayout();

    // --- Binders ---
    private final Binder<BasisRegistrierungDTO> userBinder = new Binder<>(BasisRegistrierungDTO.class);
    private final Binder<AdresseDTO> addressBinder = new Binder<>(AdresseDTO.class);
    private final Binder<StudentRegistrierungDTO> studentBinder = new Binder<>(StudentRegistrierungDTO.class);
    private final Binder<UnternehmenRegistrierungDTO> companyBinder = new Binder<>(UnternehmenRegistrierungDTO.class);

    // --- Components: Step 1 (User Account) ---
    private final TextField username = new TextField("Benutzername");
    private final EmailField email = new EmailField("E-Mail");
    private final PasswordField password = new PasswordField("Passwort");
    private final PasswordField passwordConfirm = new PasswordField("Passwort bestätigen");
    private final ComboBox<String> occupation = new ComboBox<>("Ich bin: ");
    private final Checkbox termsAccepted = new Checkbox("Ich akzeptiere die Nutzungsbedingungen.");

    // --- Components: Step 2 (Address) ---
    private final TextField street = new TextField("Strasse");
    private final TextField city = new TextField("Stadt");
    private final TextField zipCode = new TextField("PLZ");
    private final TextField houseNumber = new TextField("Hausnummer");

    // --- Components: Step 3 (Dynamic Profile) ---
    private final FormLayout studentFormLayout = new FormLayout();
    private final TextField firstName = new TextField("Vorname");
    private final TextField lastName = new TextField("Nachname");
    private final DatePicker birthdate = new DatePicker("Geburtsdatum");
    private final TextField studentId = new TextField("Matrikelnummer");
    private final ComboBox<Fachbereich> department = new ComboBox<>("Fachbereich");

    private final FormLayout companyFormLayout = new FormLayout();
    private final TextField companyName = new TextField("Firmenname");
    private final TextField industry = new TextField("Branche");
    private final TextField phone = new TextField("Telefonnummer");

    public RegistrationForm(RegistrationControl registrationControl, LoginControl loginControl) {
        this.registrationControl = registrationControl;
        this.loginControl = loginControl;

        configureMainLayout();
        configureStep1();
        configureStep2();
        configureStep3();

        // Initial State
        showStep(1);
    }

    private void configureMainLayout() {
        getContent().setWidthFull();
        getContent().setPadding(false);

        H1 logo = new H1("Promotion");
        logo.addClassNames(LumoUtility.TextColor.PRIMARY);

        RouterLink homeLink = new RouterLink();
        homeLink.setRoute(HomeView.class);
        homeLink.add(logo);

        getContent().add(homeLink, step1Container, step2Container, step3Container);
    }

    // =========================================================================
    // STEP 1: USER DATA
    // =========================================================================
    private void configureStep1() {
        step1Container.setPadding(false);

        H5 title = new H5("Neuen Account erstellen (1/3)");
        title.getStyle().set("color", "var(--lumo-secondary-text-color)");

        email.setPrefixComponent(VaadinIcon.ENVELOPE.create());
        configureFieldConstraints();
        configureOccupationSelect();

        FormLayout formLayout = new FormLayout();
        formLayout.add(username, email, password, passwordConfirm, occupation, termsAccepted);
        formLayout.setColspan(termsAccepted, 2);
        formLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("600px", 2));

        bindStep1();

        Button nextButton = new Button("Weiter zur Adresseingabe", e -> onNextFromUserToAddress());
        nextButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        nextButton.setMinWidth("200px");
        nextButton.setIcon(VaadinIcon.ARROW_RIGHT.create());
        nextButton.setIconAfterText(true);

        Div buttonContainer = new Div(nextButton);
        buttonContainer.setWidthFull();
        buttonContainer.addClassNames(LumoUtility.Display.FLEX, LumoUtility.JustifyContent.END, LumoUtility.Margin.Top.MEDIUM);

        step1Container.add(title, formLayout, buttonContainer);
    }

    private void configureFieldConstraints() {
        // Password Rules
        password.setPattern(PATTERN_PASSWORD);
        password.setI18n(new PasswordField.PasswordFieldI18n()
                .setRequiredErrorMessage("Passwort ist ein Pflichtfeld")
                .setPatternErrorMessage("Das Passwort muss zwischen 8 und 24 Zeichen lang sein und mind. einen Buchstaben sowie eine Zahl enthalten."));

        // Email Rules
        email.setPattern(PATTERN_EMAIL);
        email.setI18n(new EmailField.EmailFieldI18n()
                .setRequiredErrorMessage("Email ist ein Pflichtfeld")
                .setPatternErrorMessage("Keine korrekte Email Adresse"));
        email.setPlaceholder("example@example.com");
    }

    private void configureOccupationSelect() {
        occupation.setItems(ROLE_STUDENT, ROLE_COMPANY);
        occupation.setItemLabelGenerator(item -> {
            if (ROLE_STUDENT.equals(item)) return "Student / Studierende";
            if (ROLE_COMPANY.equals(item)) return "Firmenkunde";
            return item;
        });
    }

    private void bindStep1() {
        userBinder.setBean(new BasisRegistrierungDTO());

        userBinder.forField(username)
                .asRequired("Benutzername ist Pflicht")
                .withValidator(name -> !name.contains("@"), "Benutzername darf kein '@' enthalten")
                .bind(BasisRegistrierungDTO::getBenutzername, BasisRegistrierungDTO::setBenutzername);

        // Async Username Check
        username.setValueChangeMode(ValueChangeMode.ON_CHANGE);
        username.addValueChangeListener(e -> {
            RegistrationResult result = registrationControl.checkUserNameAvailability(username.getValue());
            if (result instanceof RegistrationUsernameAlreadyRegistered) {
                username.setErrorMessage("Benutzername leider schon vergeben");
                username.setInvalid(true);
            } else {
                if (!username.getValue().contains("@")) {
                    username.setInvalid(false);
                }
            }
        });

        userBinder.forField(email)
                .asRequired("E-Mail ist Pflicht")
                .bind(BasisRegistrierungDTO::getEmail, BasisRegistrierungDTO::setEmail);

        userBinder.forField(password)
                .asRequired("Passwort ist Pflicht")
                .bind(BasisRegistrierungDTO::getPasswort, BasisRegistrierungDTO::setPasswort);

        // Password Match Check
        passwordConfirm.setValueChangeMode(ValueChangeMode.ON_CHANGE);
        passwordConfirm.addValueChangeListener(e -> validatePasswordMatch());

        // UI-Only fields (not bound to DTO properties directly)
        userBinder.forField(termsAccepted)
                .asRequired("Zustimmung erforderlich")
                .bind(u -> false, (u, v) -> {
                });
    }

    private boolean validatePasswordMatch() {
        if (password.getValue() != null && !password.getValue().equals(passwordConfirm.getValue())) {
            passwordConfirm.setErrorMessage("Passwörter stimmen nicht überein");
            passwordConfirm.setInvalid(true);
            return false;
        }
        passwordConfirm.setInvalid(false);
        return true;
    }

    // =========================================================================
    // STEP 2: ADDRESS DATA
    // =========================================================================
    private void configureStep2() {
        step2Container.setPadding(false);
        H3 title = new H3("Adresse (2/3)");

        FormLayout layout = new FormLayout();
        layout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("600px", 2));
        layout.add(zipCode, city, street, houseNumber);

        bindStep2();

        Button backButton = new Button("Zurück", e -> showStep(1));
        Button nextButton = new Button("Weiter zum Profil", e -> onNextFromAddressToSpecific());
        nextButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        nextButton.setIcon(VaadinIcon.ARROW_RIGHT.create());
        nextButton.setIconAfterText(true);

        HorizontalLayout buttons = new HorizontalLayout(backButton, nextButton);
        buttons.addClassNames(LumoUtility.Margin.Top.LARGE, LumoUtility.JustifyContent.BETWEEN);
        buttons.setWidthFull();

        step2Container.add(title, layout, buttons);
    }

    private void bindStep2() {
        addressBinder.setBean(new AdresseDTO());
        addressBinder.forField(street).asRequired("Strasse ist Pflicht").bind(AdresseDTO::getStrasse, AdresseDTO::setStrasse);
        addressBinder.forField(zipCode).asRequired("PLZ ist Pflicht").bind(AdresseDTO::getPlz, AdresseDTO::setPlz);
        addressBinder.forField(houseNumber).asRequired("Hausnummer ist Pflicht").bind(AdresseDTO::getHausnummer, AdresseDTO::setHausnummer);
        addressBinder.forField(city).asRequired("Stadt ist Pflicht").bind(AdresseDTO::getStadt, AdresseDTO::setStadt);
    }

    // =========================================================================
    // STEP 3: SPECIFIC DATA (STUDENT / COMPANY)
    // =========================================================================
    private void configureStep3() {
        step3Container.setPadding(false);
        H3 title = new H3("Profil Details (3/3)");

        configureStudentForm();
        configureCompanyForm();
        bindStep3();

        Button backButton = new Button("Zurück", e -> showStep(2));
        Button registerButton = new Button("Registrierung abschließen", e -> onRegister());
        registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

        HorizontalLayout buttons = new HorizontalLayout(backButton, registerButton);
        buttons.addClassNames(LumoUtility.Margin.Top.LARGE, LumoUtility.JustifyContent.BETWEEN);
        buttons.setWidthFull();

        step3Container.add(title, studentFormLayout, companyFormLayout, buttons);
    }

    private void configureStudentForm() {
        studentFormLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("600px", 2));
        birthdate.setPlaceholder("TT.MM.JJJJ");
        department.setItems(Fachbereich.values());
        department.setItemLabelGenerator(Fachbereich::toString);
        studentFormLayout.add(firstName, lastName, birthdate, studentId, department);
    }

    private void configureCompanyForm() {
        companyFormLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("600px", 2));
        companyFormLayout.add(companyName, industry, phone);
    }

    // Both are bound to retain Information when switching between different roles on the same registration
    private void bindStep3() {
        // Student Bindings
        studentBinder.setBean(new StudentRegistrierungDTO());
        studentBinder.forField(firstName).asRequired("Vorname ist Pflicht").bind(StudentRegistrierungDTO::getVorname, StudentRegistrierungDTO::setVorname);
        studentBinder.forField(lastName).asRequired("Nachname ist Pflicht").bind(StudentRegistrierungDTO::getNachname, StudentRegistrierungDTO::setNachname);
        studentBinder.forField(birthdate).asRequired("Geburtsdatum ist Pflicht").bind(StudentRegistrierungDTO::getGeburtsdatum, StudentRegistrierungDTO::setGeburtsdatum);
        studentBinder.forField(studentId).asRequired("Matrikelnummer ist Pflicht").bind(StudentRegistrierungDTO::getMatrikelnummer, StudentRegistrierungDTO::setMatrikelnummer);
        studentBinder.forField(department).asRequired("Studiengangsauswahl ist Pflicht").bind(StudentRegistrierungDTO::getStudiengang, StudentRegistrierungDTO::setStudiengang);

        // Company Bindings
        companyBinder.setBean(new UnternehmenRegistrierungDTO());
        companyBinder.forField(companyName).asRequired("Firmenname ist Pflicht").bind(UnternehmenRegistrierungDTO::getFirmenname, UnternehmenRegistrierungDTO::setFirmenname);
        companyBinder.forField(industry).asRequired("Firmenbranche ist Pflicht").bind(UnternehmenRegistrierungDTO::getBranche, UnternehmenRegistrierungDTO::setBranche);
        companyBinder.forField(phone).asRequired("Telefonnummer ist Pflicht").bind(UnternehmenRegistrierungDTO::getTelefonnummer, UnternehmenRegistrierungDTO::setTelefonnummer);
    }

    // =========================================================================
    // NAVIGATION LOGIC
    // =========================================================================

    private void showStep(int step) {
        step1Container.setVisible(step == 1);
        step2Container.setVisible(step == 2);
        step3Container.setVisible(step == 3);
    }

    private void onNextFromUserToAddress() {
        // 1. Validate the Binder (User fields)
        boolean isBinderValid = userBinder.validate().isOk();

        // 2. Validate Password Match
        boolean isPasswordMatch = validatePasswordMatch();

        // 3. Validate Occupation
        boolean isOccupationValid = true;
        if (occupation.getValue() == null) {
            occupation.setErrorMessage("Auswahl erforderlich");
            occupation.setInvalid(true);
            isOccupationValid = false;
        } else {
            occupation.setInvalid(false);
        }

        // 4. Check all results
        if (!isBinderValid || !isPasswordMatch || !isOccupationValid) {
            Notification.show("Bitte füllen Sie alle Pflichtfelder aus.");
            return;
        }

        // 5. Check Email Availability
        RegistrationResult result = registrationControl.checkUserValidity(userBinder.getBean().getEmail());
        if (result instanceof RegistrationEmailAlreadyRegistered) {
            showAlreadyRegisteredNotification();
            return;
        }

        showStep(2);
    }

    private void onNextFromAddressToSpecific() {
        if (!addressBinder.validate().isOk()) {
            Notification.show("Bitte prüfen Sie die Adresse.");
            return;
        }

        String role = occupation.getValue();
        boolean isStudent = ROLE_STUDENT.equals(role);

        studentFormLayout.setVisible(isStudent);
        companyFormLayout.setVisible(!isStudent);

        showStep(3);
    }

    // =========================================================================
    // REGISTRATION ACTION
    // =========================================================================

    private void onRegister() {
        String role = occupation.getValue();
        RegistrationResult result = null;

        if (ROLE_STUDENT.equals(role)) {
            result = registerStudent();
        } else if (ROLE_COMPANY.equals(role)) {
            result = registerCompany();
        }

        handleRegistrationResult(result, role);
    }

    private RegistrationResult registerStudent() {
        if (!studentBinder.validate().isOk()) return null;

        StudentRegistrierungDTO student = studentBinder.getBean();
        BasisRegistrierungDTO user = userBinder.getBean();

        // Merge User Data into Student DTO
        student.setBenutzername(user.getBenutzername());
        student.setEmail(user.getEmail());
        student.setPasswort(user.getPasswort());
        student.setAdresse(addressBinder.getBean());

        return registrationControl.registerStudent(student);
    }

    private RegistrationResult registerCompany() {
        if (!companyBinder.validate().isOk()) return null;

        UnternehmenRegistrierungDTO company = companyBinder.getBean();
        BasisRegistrierungDTO user = userBinder.getBean();

        // Merge User Data into Company DTO
        company.setBenutzername(user.getBenutzername());
        company.setEmail(user.getEmail());
        company.setPasswort(user.getPasswort());
        company.setAdresse(addressBinder.getBean());

        return registrationControl.registerUnternehmen(company);
    }

    private void handleRegistrationResult(RegistrationResult result, String role) {
        if (result == null) {
            Notification.show("Bitte füllen Sie das Profil vollständig aus.");
            return;
        }

        if (result instanceof RegistrationSuccess) {
            onRegistrationSuccess(role);
        } else {
            Notification.show("Fehler: " + result, 5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void onRegistrationSuccess(String role) {
        Notification.show("Registrierung erfolgreich!", 3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        String rawUsername;
        String rawPassword;

        if (ROLE_STUDENT.equals(role)) {
            rawUsername = studentBinder.getBean().getBenutzername();
            rawPassword = studentBinder.getBean().getPasswort();
        } else {
            rawUsername = companyBinder.getBean().getBenutzername();
            rawPassword = companyBinder.getBean().getPasswort();
        }

        loginControl.login(rawUsername, rawPassword);

        resetForms();
        showStep(1);
        UI.getCurrent().navigate("/");
    }

    private void resetForms() {
        userBinder.setBean(new BasisRegistrierungDTO());
        addressBinder.setBean(new AdresseDTO());
        studentBinder.setBean(new StudentRegistrierungDTO());
        companyBinder.setBean(new UnternehmenRegistrierungDTO());

        password.clear();
        passwordConfirm.clear();
        occupation.clear();
        termsAccepted.setValue(false);
    }

    // =========================================================================
    // HELPER UI
    // =========================================================================

    private void showAlreadyRegisteredNotification() {
        Notification notification = new Notification();
        notification.setPosition(Notification.Position.MIDDLE);
        notification.setDuration(0);

        VerticalLayout layout = new VerticalLayout();
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setSpacing(true);
        layout.setPadding(true);

        Button closeButton = new Button(new Icon(VaadinIcon.CLOSE), e -> notification.close());
        closeButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        closeButton.getElement().setAttribute("aria-label", "Close");

        Div text = new Div("Diese E-Mail Adresse ist bereits registriert.");
        text.getStyle().set("font-size", "1.2em");
        text.getStyle().set("font-weight", "600");
        text.getStyle().set("margin-bottom", "5px");

        Button loginButton = new Button("Direkt zum Login", new Icon(VaadinIcon.SIGN_IN), e -> {
            notification.close();
            getUI().ifPresent(ui -> ui.navigate("login"));
        });
        loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        loginButton.setIconAfterText(true);
        loginButton.getStyle().set("cursor", "pointer");

        layout.add(closeButton, text, loginButton);
        layout.setHorizontalComponentAlignment(FlexComponent.Alignment.END, closeButton);

        notification.add(layout);
        notification.open();
    }
}