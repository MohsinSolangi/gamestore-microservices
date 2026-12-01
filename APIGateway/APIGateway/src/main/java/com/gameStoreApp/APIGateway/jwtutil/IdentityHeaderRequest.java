package com.gameStoreApp.APIGateway.jwtutil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.util.*;

class IdentityHeaderRequest extends HttpServletRequestWrapper {
    private final Map<String, String> extra = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    IdentityHeaderRequest(HttpServletRequest req, String user, String roles) {
        super(req);
        if (user != null) { extra.put("X-User-Name", user); extra.put("X-User-Roles", roles); }
    }
    private boolean isIdentity(String n) { return n != null && n.toLowerCase().startsWith("x-user-"); }

    @Override public String getHeader(String name) {
        if (extra.containsKey(name)) return extra.get(name);
        return isIdentity(name) ? null : super.getHeader(name);
    }
    @Override public Enumeration<String> getHeaders(String name) {
        if (extra.containsKey(name)) return Collections.enumeration(List.of(extra.get(name)));
        return isIdentity(name) ? Collections.emptyEnumeration() : super.getHeaders(name);
    }
    @Override public Enumeration<String> getHeaderNames() {
        Set<String> names = new LinkedHashSet<>();
        Collections.list(super.getHeaderNames()).stream().filter(n -> !isIdentity(n)).forEach(names::add);
        names.addAll(extra.keySet());
        return Collections.enumeration(names);
    }
}
