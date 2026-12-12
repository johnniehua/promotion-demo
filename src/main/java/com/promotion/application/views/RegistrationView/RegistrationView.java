package com.promotion.application.views.RegistrationView;

import com.promotion.application.login.LoginControl;
import com.promotion.application.registration.RegistrationControl;
import com.promotion.application.registration.RegistrationForm;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "registrierung", autoLayout = false)
@AnonymousAllowed
public class RegistrationView extends Composite<VerticalLayout> {

    @Autowired
    public RegistrationView(RegistrationControl registrationControl, LoginControl loginControl) {
        RegistrationForm form = new RegistrationForm(registrationControl, loginControl);

        // Main Layout configuration
        VerticalLayout mainWrapper = getContent();
        mainWrapper.setSizeFull();
        mainWrapper.setPadding(false);
        mainWrapper.setSpacing(false);
        mainWrapper.setAlignItems(FlexComponent.Alignment.STRETCH);

        // Content Area styling
        VerticalLayout contentArea = new VerticalLayout();
        contentArea.setSizeFull();
        contentArea.setPadding(true);
        contentArea.addClassName(LumoUtility.Background.CONTRAST_5);
        contentArea.getStyle().set("overflow-y", "auto");
        contentArea.getStyle().set("padding-bottom", "20px");

        mainWrapper.setFlexGrow(1, contentArea);

        // Card styling
        VerticalLayout card = new VerticalLayout();
        card.add(form);
        card.setMaxWidth("800px"); // Slightly wider to accommodate fields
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
    }
}