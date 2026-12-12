package com.promotion.application.views.LoginView;

import com.promotion.application.login.LoginControl;
import com.promotion.application.login.LoginForm;
import com.promotion.application.views.Profile.StudentProfil;
import com.promotion.application.views.Profile.UnternehmenProfil;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

@Route(value = "login", autoLayout = false)
@AnonymousAllowed
public class LoginView extends Composite<VerticalLayout> {

    public LoginView(LoginControl loginControl) {
        LoginForm form = new LoginForm();

        VerticalLayout mainWrapper = getContent();
        mainWrapper.setSizeFull();
        mainWrapper.setPadding(false);
        mainWrapper.setSpacing(false);
        mainWrapper.setAlignItems(FlexComponent.Alignment.STRETCH);

        VerticalLayout contentArea = new VerticalLayout();
        contentArea.setSizeFull();
        contentArea.setPadding(true);
        contentArea.addClassName(LumoUtility.Background.CONTRAST_5);
        contentArea.getStyle().set("overflow-y", "auto");
        contentArea.getStyle().set("padding-bottom", "20px");

        mainWrapper.setFlexGrow(1, contentArea);

        VerticalLayout card = new VerticalLayout();
        card.add(form);
        card.setMaxWidth("40%");
        card.setMinWidth("350px");
        card.addClassNames(
                LumoUtility.Margin.AUTO,
                LumoUtility.Background.BASE,
                LumoUtility.BoxShadow.MEDIUM,
                LumoUtility.Padding.LARGE,
                LumoUtility.BorderRadius.MEDIUM
        );

        contentArea.add(card);
        mainWrapper.add(contentArea);

        // Login Listener
        form.addLoginListener(event -> {
            boolean success = loginControl.login(form.getUsernameOrEmail(), form.getPassword());
            if (success) {
                form.getUI().ifPresent(ui -> ui.navigate(""));
            } else {
                showLoginFailedNotification();
            }
        });
    }

    private void showLoginFailedNotification() {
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

        Div text = new Div("Login fehlgeschlagen.");
        text.getStyle().set("font-size", "1.2em");
        text.getStyle().set("font-weight", "600");
        text.getStyle().set("margin-bottom", "5px");

        layout.add(closeButton, text);
        layout.setHorizontalComponentAlignment(FlexComponent.Alignment.END, closeButton);
        notification.add(layout);
        notification.open();
    }
}
