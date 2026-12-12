package com.promotion.application.views.LogoutView;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("logout")
//@PermitAll
@AnonymousAllowed
public class LogoutView extends Composite<VerticalLayout> {
	
	public LogoutView() {
		
    	VaadinSession.getCurrent().close();
    	//VaadinSession.getCurrent().setAttribute("user", null);
    	//System.out.println("abgemeldet");
    	
    	// Weiterleitung zur Home-Seite
    	UI.getCurrent().getPage().setLocation("/");
    	
    }
}
