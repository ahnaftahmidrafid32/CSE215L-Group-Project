package kaku.mayerdua.services;

import kaku.mayerdua.enums.*;
import kaku.mayerdua.exceptions.*;
import kaku.mayerdua.models.*;

public class AuthorizationService {
    public void requireAdmin(User abul) {
        if(abul == null || !(abul instanceof Admin) || abul.getRole() != Role.ADMIN) {
            throw new AuthorizationException("Only an admistrator can perform this action");
        }
    }

    public void requireEventAccess(User abul, Event event, boolean edit) {
        if(abul == null || event == null) {
            throw new AuthorizationException("A signed-in user and event are required.");
        }

        if(abul.getRole() == Role.ADMIN) return;

        if(abul.getRole() == Role.CUSTOMER && abul.getId().equals(event.getOwnerid())) return;

        if(abul.getRole() == Role.EVENT_ORGANIZER && abul.getId().equals(event.getOwnerid())) return;

        throw new AuthorizationException("You may access only events in your own scope.");

    }

    public void requireServiceManagement(User abul, EventService service) {
        if(abul == null) {
            throw new AuthorizationException("Sign in first, please.");
        }

        if(abul.getRole() == Role.ADMIN) { return; }

        if(abul.getRole() == Role.SERVICE_PROVIDER && service != null && abul.getId().equals(service.getProviderId())) { return; }

        throw new AuthorizationException("Only the owning service provider or an admistrator can and may change or manage services.");
    }

    public void requireBookingManagement(User abul, EventService service) {
        if(abul == null) {
            throw new AuthorizationException("Sign in first, please.");
        }

        if(abul.getRole() == Role.ADMIN) { return; }

        if(abul.getRole() == Role.SERVICE_PROVIDER && service != null && abul.getId().equals(service.getProviderId())) { return; }

        throw new AuthorizationException("Only the service provider or the admisntrator can and may manage this booking.");
    }

    public String authorityLevel(User abul) {
        if(abul == null) { return "Not Signed in"; }

        String authority;
        if(abul.getRole() == Role.ADMIN) {
            authority = "Full System Authority Given";
        } else {
            authority = "Scoped "+ abul.getRole().name().toLowerCase().replace("_"," ")+" authority";
        }
        return authority;
    }
}
