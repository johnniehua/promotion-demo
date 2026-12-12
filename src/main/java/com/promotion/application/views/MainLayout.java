package com.promotion.application.views;

import com.promotion.application.views.LoginView.LoginView;
import com.promotion.application.views.LogoutView.LogoutView;
import com.promotion.application.views.Profile.StudentProfil;
import com.promotion.application.views.Profile.UnternehmenProfil;
import com.promotion.application.views.RegistrationView.RegistrationView;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.server.VaadinSession;
import org.springframework.beans.factory.annotation.Value;

import jakarta.annotation.security.PermitAll;
import java.util.Map;

@Layout
@CssImport("./themes/mytheme/styles.css")
@PermitAll
public class MainLayout extends AppLayout implements AfterNavigationObserver {

    @Value("${app.demo-mode:false}")
    private boolean demoMode;

    private HorizontalLayout header;
    private Div viewContainer; // Hier kommen die Views (Home, Stellen, etc.) rein

    public MainLayout() {
        // --- Header erstellen ---
        header = createHeader();
        addToNavbar(header);

        // --- Haupt-Wrapper erstellen ---
        // Dieser Wrapper bleibt IMMER bestehen und enthält View + Footer
        VerticalLayout wrapper = new VerticalLayout();
        wrapper.setSizeFull();
        wrapper.setPadding(false);
        wrapper.setSpacing(false);

        // 1. Container für den wechselnden Inhalt (die Views)
        viewContainer = new Div();
        viewContainer.setSizeFull(); // Soll den verfügbaren Platz füllen
        viewContainer.getStyle().set("display", "flex"); // Hilft bei Layout-Problemen in Views
        viewContainer.getStyle().set("flex-direction", "column");

        // 2. Footer (bleibt statisch unten)
        Footer footer = createFooter();

        // Zusammenbauen
        wrapper.add(viewContainer, footer);
        wrapper.expand(viewContainer);

        setContent(wrapper);
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        if (content != null) {
            viewContainer.getElement().removeAllChildren();
            viewContainer.getElement().appendChild(content.getElement());
        }
    }

    // --- Header-Methode ---
    private HorizontalLayout createHeader() {
        H1 title = new H1("Promotion");
        title.getStyle()
                .set("color", "var(--lumo-primary-text-color)")
                .set("margin", "0")
                .set("font-size", "1.4em");

        Anchor homeLink = new Anchor("", title);
        homeLink.getStyle().set("text-decoration", "none").set("color", "inherit");

        Button loginLogoutButton;
        Button registerButton = null;
        HorizontalLayout searchBar = null;
        String username = (String) VaadinSession.getCurrent().getAttribute("user");
        String role = (String) VaadinSession.getCurrent().getAttribute("role");

        if (demoMode) {
            // In der oeffentlichen Demo werden keine echten Konten angeboten.
            loginLogoutButton = new Button("Demo-Modus");
            loginLogoutButton.setEnabled(false);
            Button stellenButton = new Button("Stellen ansehen",
                    e -> UI.getCurrent().navigate("stellen"));

            Button unternehmenButton = new Button("Unternehmen ansehen",
                    e -> UI.getCurrent().navigate("unternehmenssuche"));
        } else if (username == null) {
            loginLogoutButton = new Button("Anmelden",
                    e -> UI.getCurrent().navigate(LoginView.class));
            registerButton = new Button("Registrieren",
                    e -> UI.getCurrent().navigate(RegistrationView.class));
            registerButton.getStyle().set("cursor", "pointer");
        } else {
            loginLogoutButton = new Button("Abmelden",
                    e -> UI.getCurrent().navigate(LogoutView.class));
            searchBar = createSearchbar();
        }
        loginLogoutButton.getStyle().set("cursor", "pointer");

        Button profileButton = null;
        if ("UNTERNEHMEN".equalsIgnoreCase(role)) {
            profileButton = new Button(new Icon(VaadinIcon.USER),
                    e -> UI.getCurrent().navigate(UnternehmenProfil.class));
            profileButton.setText("Profil");
        } else if ("STUDENT".equalsIgnoreCase(role)) {
            profileButton = new Button(new Icon(VaadinIcon.USER),
                    e -> UI.getCurrent().navigate(StudentProfil.class));
            profileButton.setText("Profil");
        }
        Button stellenButton = new Button("Stellen ansehen",
                e -> UI.getCurrent().navigate("stellen"));

        Button unternehmenButton = new Button("Unternehmen ansehen",
                e -> UI.getCurrent().navigate("unternehmenssuche"));
        HorizontalLayout navRight = new HorizontalLayout();
        navRight.setAlignItems(FlexComponent.Alignment.CENTER);
        navRight.setSpacing(true);
        navRight.add(loginLogoutButton);
        if (registerButton != null) navRight.add(registerButton);
        if (profileButton != null) navRight.add(profileButton);

        HorizontalLayout headerLayout;

        if (demoMode) {
            headerLayout = new HorizontalLayout(
                    homeLink,
                    stellenButton,
                    unternehmenButton,
                    navRight
            );
        } else {
            headerLayout = (username != null)
                    ? new HorizontalLayout(homeLink, searchBar, navRight)
                    : new HorizontalLayout(homeLink, navRight);
        }

        headerLayout.setWidthFull();
        headerLayout.setAlignItems(FlexComponent.Alignment.CENTER);
        headerLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        headerLayout.addClassName("main-header");
        headerLayout.getStyle().set("padding-right", "20px");

        return headerLayout;
    }

    // --- Footer-Methode ---
    public static Footer createFooter() {
        Footer footer = new Footer();
        footer.addClassName("footer-section");

        footer.setWidthFull();
        footer.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        footer.getStyle().set("padding", "20px");
        footer.getStyle().set("text-align", "center");
        footer.getStyle().set("box-sizing", "border-box");
        footer.getStyle().set("flex-shrink", "0");

        Paragraph copyright = new Paragraph("© 2025 Promotion – Alle Rechte vorbehalten.");
        copyright.getStyle().set("margin", "0");
        copyright.getStyle().set("color", "var(--lumo-secondary-text-color)");
        footer.add(copyright);
        return footer;
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        header.removeAll();
        HorizontalLayout newHeader = createHeader();
        newHeader.getChildren().forEach(header::add);
    }

    private HorizontalLayout createSearchbar() {
        Select<String> searchCategory = new Select<>();
        searchCategory.setItems("Stellen", "Unternehmen");
        searchCategory.setValue("Stellen");
        searchCategory.setWidth("150px");

        TextField search = new TextField();
        String stellenPlaceholder = "Suche nach Stellen...";
        search.setPlaceholder(stellenPlaceholder);
        search.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        search.setWidth("400px");
        search.getStyle().set("background-color", "white").set("border-radius", "8px");

        search.addKeyDownListener(Key.ENTER, event -> {
            String searchValue = search.getValue();
            if (searchValue != null && !searchValue.isBlank()) {
                QueryParameters params = QueryParameters.simple(Map.of("search", searchValue));
                if ("Unternehmen".equals(searchCategory.getValue())) {
                    UI.getCurrent().navigate("unternehmenssuche", params);
                } else {
                    UI.getCurrent().navigate("stellen", params);
                }
                search.clear();
            }
        });

        searchCategory.addValueChangeListener(event -> {
            if ("Unternehmen".equals(event.getValue())) {
                search.setPlaceholder("Suche nach Unternehmen...");
            } else {
                search.setPlaceholder(stellenPlaceholder);
            }
        });

        HorizontalLayout searchBar = new HorizontalLayout(searchCategory, search);
        searchBar.setAlignItems(FlexComponent.Alignment.BASELINE);
        searchBar.setSpacing(true);

        return searchBar;
    }
}