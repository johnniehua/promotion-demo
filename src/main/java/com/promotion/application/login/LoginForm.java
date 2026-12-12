package com.promotion.application.login;

import com.promotion.application.views.HomeView.HomeView;
import com.promotion.application.views.RegistrationView.RegistrationView;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class LoginForm extends Composite<FormLayout> {

	
	private TextField usernameOrEmail = new TextField("Benutzername / Email");
	private PasswordField password = new PasswordField("Passwort");
	private Button loginButton = new Button("Anmelden");

	public LoginForm() {
    	
		FormLayout formLayout = getContent();

        H1 companyName = new H1("Promotion");
        companyName.addClassNames(LumoUtility.TextColor.PRIMARY);
        RouterLink linkHome = new RouterLink();
        linkHome.setRoute(HomeView.class);
        linkHome.add(companyName);

		H5 title = new H5("Anmelden");
		title.addClassNames(
				LumoUtility.TextAlignment.LEFT,
				LumoUtility.TextColor.SECONDARY,
                LumoUtility.Margin.Top.MEDIUM
		);
    	
    	VerticalLayout contentArea = new VerticalLayout();
        contentArea.setSizeFull();
        contentArea.setPadding(true);
        contentArea.addClassName(LumoUtility.Background.CONTRAST_5);

        loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        loginButton.setMinWidth("200px");

		usernameOrEmail.setRequired(true);
		usernameOrEmail.setErrorMessage("Bitte geben Sie ihren Benutzernamen oder Email ein.");
		usernameOrEmail.setClearButtonVisible(true);

		password.setRequired(true);
		password.setErrorMessage("Bitte geben Sie ihr Passwort ein.");
		
		RouterLink registrationLink = new RouterLink(RegistrationView.class);
		Span Text = new Span("Neu bei Promotion?");
        registrationLink.add(Text);
    	registrationLink.addClassNames(
                LumoUtility.Margin.Top.SMALL
        );
    	Div buttonContainer = new Div(loginButton);
    	
		formLayout.add(
                linkHome,
				title,
				usernameOrEmail,
				password,
				registrationLink,
				buttonContainer
		);
        
        buttonContainer.addClassNames(
                LumoUtility.Display.FLEX,
                LumoUtility.JustifyContent.END
        );
        
        formLayout.setResponsiveSteps(
        		new FormLayout.ResponsiveStep("0", 1)
        );
    }
	
	public void addLoginListener(ComponentEventListener<ClickEvent<Button>> listener) {
		loginButton.addClickListener(event -> {
			if (validateForm()) {
				listener.onComponentEvent(event);
			}
		});

		loginButton.addClickShortcut(Key.ENTER);
		loginButton.setMinWidth("200px");
    }

	private boolean validateForm() {
		boolean isValid = true;

		if (usernameOrEmail.isEmpty()) {
			usernameOrEmail.setInvalid(true);
			isValid = false;
		} else {
			usernameOrEmail.setInvalid(false);
		}

		if (password.isEmpty()) {
			password.setInvalid(true);
			isValid = false;
		} else {
			password.setInvalid(false);
		}

		return isValid;
	}

	public String getUsernameOrEmail() {
		return usernameOrEmail.getValue();
	}

	public String getPassword() {
		return password.getValue();
	}
    
    /*private void onLoginClick() {
    	boolean valid = true;

		if (username.isEmpty()) {
			username.setInvalid(true);
			valid = false;
		} else {
			username.setInvalid(false);
		}

		if (password.isEmpty()) {
			password.setInvalid(true);
			valid = false;
		} else {
			password.setInvalid(false);
		}

		if (valid) {
			//Notification.show("Logged in successfully!", 3000, Notification.Position.MIDDLE);
			System.out.println(username.getValue() + ", " + password.getValue());
			if(logincontrol.login(username.getValue(), password.getValue())) {
            	Notification.show("Logged in successfully!", 3000, Notification.Position.MIDDLE);
                System.out.println("Login erfolgreich");
            } else {
                System.out.println("Benutzername oder Passwort falsch");
            }
		}
    }*/
}
