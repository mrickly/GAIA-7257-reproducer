package org.acme.cache;

import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class RequestScopeBean {

    private String value;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

}
