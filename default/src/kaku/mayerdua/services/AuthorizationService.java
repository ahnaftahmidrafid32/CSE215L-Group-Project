package kaku.mayerdua.services;

import kaku.mayerdua.enums.Role;
import kaku.mayerdua.exceptions.AuthorizationException;
import kaku.mayerdua.models.Admin;
import kaku.mayerdua.models.Event;
import kaku.mayerdua.models.EventService;
import kaku.mayerdua.models.User;

/** Small, explicit policy class used by AppService before protected operations. */
public class AuthorizationService {
    public void requireAdmin(User actor) {
        if (actor == null || !(actor instanceof Admin) || actor.getRole() != Role.ADMIN) {
            throw new AuthorizationException("Only an administrator can perform this action.");
        }
    }

    public void requireEventAccess(User actor, Event event, boolean editing) {
        if (actor == null || event == null) throw new AuthorizationException("A signed-in user and event are required.");
        if (actor.getRole() == Role.ADMIN) return;
        if (actor.getRole() == Role.CUSTOMER && actor.getId().equals(event.getOwnerId())) return;
        if (actor.getRole() == Role.EVENT_ORGANIZER && actor.getId().equals(event.getOwnerId())) return;
        throw new AuthorizationException("You may access only events in your own scope.");
    }

    public void requireServiceManagement(User actor, EventService service) {
        if (actor == null) throw new AuthorizationException("Please sign in first.");
        if (actor.getRole() == Role.ADMIN) return;
        if (actor.getRole() == Role.SERVICE_PROVIDER && service != null && actor.getId().equals(service.getProviderId())) return;
        throw new AuthorizationException("Only the owning service provider or an administrator may manage services.");
    }

    public void requireBookingManagement(User actor, EventService service) {
        if (actor == null) throw new AuthorizationException("Please sign in first.");
        if (actor.getRole() == Role.ADMIN) return;
        if (actor.getRole() == Role.SERVICE_PROVIDER && service != null && actor.getId().equals(service.getProviderId())) return;
        throw new AuthorizationException("Only the service provider or an administrator may manage this booking.");
    }

    public String authorityLevel(User actor) {
        if (actor == null) return "Not signed in";
        return actor.getRole() == Role.ADMIN ? "Full system authority" : "Scoped " + actor.getRole().name().toLowerCase().replace('_', ' ') + " authority";
    }
}
