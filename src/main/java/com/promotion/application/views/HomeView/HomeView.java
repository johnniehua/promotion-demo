package com.promotion.application.views.HomeView;

import com.promotion.application.views.MainLayout;
import com.promotion.application.views.Stelle.StelleListView;
import com.promotion.application.views.Unternehmen.UnternehmenListView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Home")
@Route(value = "", layout = MainLayout.class)
@AnonymousAllowed
public class HomeView extends VerticalLayout {

    public HomeView() {
        // Layout Einstellungen
        setWidthFull();
        setPadding(false);
        setSpacing(false);
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);

        // Prüfen ob Nutzer eingeloggt ist
        boolean isLoggedIn = VaadinSession.getCurrent().getAttribute("user") != null;

        // 1. Hero Section
        add(createHeroSection());

        // 2. Dashboard / Aktionen
        if (isLoggedIn) {
            add(createActionSection());
            add(createUserInfoSection());
        } else {
            add(createGuestSection());
        }
    }

    private Component createHeroSection() {
        VerticalLayout hero = new VerticalLayout();
        hero.setWidthFull();
        hero.setPadding(true);
        hero.setSpacing(true);
        hero.setAlignItems(Alignment.CENTER);

        hero.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        hero.getStyle().set("padding-bottom", "60px");
        hero.getStyle().set("padding-top", "60px");
        // Verhindert Overflow durch Padding
        hero.getStyle().set("box-sizing", "border-box");

        H1 title = new H1("Willkommen bei Promotion");
        title.getStyle().set("text-align", "center");
        title.getStyle().set("color", "var(--lumo-primary-text-color)");

        H2 subTitle = new H2("Ihr Partner für Karriere und Recruiting");
        subTitle.getStyle().set("font-size", "1.5rem").set("color", "var(--lumo-secondary-text-color)");

        Paragraph description = new Paragraph(
                "Promotion ist die Plattform, auf der Unternehmen und Studierende zusammenfinden. \n" +
                        "Egal ob Praktikum, Werkstudentenjob oder der erste Einstieg ins Berufsleben: \n" +
                        "Wir machen Jobsuche und Recruiting einfach und effizient."
        );
        description.getStyle().set("text-align", "center");
        description.getStyle().set("max-width", "800px");
        description.getStyle().set("white-space", "pre-line");

        Paragraph description2 = new Paragraph(
                "Diese Webseite wurde zu demo gründen gekürtzt \n" +
                        "Funktionen zum Testen: Ansehen der Ausgeschriebenen Demo Stellen und Unternehmen sowie die jeweilige Such/Filter-funkion \n" +
                        "Funtkionen die Wegfallen in dieser Demo: Regestrieren als Kunde oder Unternehmen, \n" +
                       g "Login Funktion und Sicherheitsprüfung auf zugriffsrechte der jeweiligen Seiten\n"+
                        "Stellen auschreiben, bearbeiten und Löschen \n"+
                        ""
        );
        description2.getStyle().set("text-align", "center");
        description2.getStyle().set("max-width", "800px");
        description2.getStyle().set("white-space", "pre-line");

        hero.add(title, subTitle, description,description2);
        return hero;
    }

    private Component createActionSection() {
        FlexLayout layout = new FlexLayout();
        layout.setJustifyContentMode(JustifyContentMode.CENTER);
        layout.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        layout.setWidthFull();

        layout.getStyle().set("padding", "40px 20px");
        layout.getStyle().set("box-sizing", "border-box");

        layout.getStyle().set("gap", "30px");

        layout.add(createCard(
                VaadinIcon.SEARCH,
                "Stellenmarkt",
                "Durchsuche aktuelle Angebote für Praktika, Werkstudentenjobs und Festanstellungen.",
                "Zu den Stellen",
                StelleListView.class
        ));

        layout.add(createCard(
                VaadinIcon.BUILDING,
                "Unternehmen entdecken",
                "Finde interessante Arbeitgeber in deiner Region und vernetze dich direkt.",
                "Zu den Unternehmen",
                UnternehmenListView.class
        ));

        return layout;
    }

    private Component createCard(VaadinIcon icon, String title, String description, String buttonText, Class<? extends Component> navigationTarget) {
        VerticalLayout card = new VerticalLayout();
        card.setWidth("350px");
        card.setPadding(true);
        card.setSpacing(true);
        card.setAlignItems(Alignment.CENTER);

        card.getStyle().set("background-color", "var(--lumo-base-color)");
        card.getStyle().set("box-shadow", "var(--lumo-box-shadow-m)");
        card.getStyle().set("border-radius", "var(--lumo-border-radius-l)");
        card.getStyle().set("text-align", "center");

        Icon i = icon.create();
        i.setSize("50px");
        i.setColor("var(--lumo-primary-color)");

        H3 h3 = new H3(title);
        Paragraph p = new Paragraph(description);
        p.getStyle().set("color", "var(--lumo-secondary-text-color)");
        p.getStyle().set("flex-grow", "1");

        Button btn = new Button(buttonText, new Icon(VaadinIcon.ARROW_RIGHT));
        btn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btn.setWidthFull();
        btn.addClickListener(e -> UI.getCurrent().navigate(navigationTarget));

        card.add(i, h3, p, btn);
        return card;
    }

    private Component createUserInfoSection() {
        String user = (String) VaadinSession.getCurrent().getAttribute("user");
        String role = (String) VaadinSession.getCurrent().getAttribute("role");

        HorizontalLayout statusLeiste = new HorizontalLayout();
        statusLeiste.setAlignItems(Alignment.CENTER);
        statusLeiste.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        statusLeiste.getStyle().set("border-radius", "20px");
        statusLeiste.getStyle().set("padding", "10px 20px");
        statusLeiste.getStyle().set("margin-top", "20px");
        statusLeiste.getStyle().set("box-sizing", "border-box");

        Icon userIcon = VaadinIcon.USER_CARD.create();
        Span text = new Span("Angemeldet als: " + user + " (" + role + ")");
        text.getStyle().set("font-weight", "bold");

        statusLeiste.add(userIcon, text);
        return statusLeiste;
    }

    private Component createGuestSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setAlignItems(Alignment.CENTER);
        layout.setPadding(true);

        Span hint = new Span("Bitte melden Sie sich an, um Zugriff auf alle Funktionen zu erhalten.");
        hint.getStyle().set("color", "var(--lumo-secondary-text-color)");

        layout.add(hint);
        return layout;
    }
}