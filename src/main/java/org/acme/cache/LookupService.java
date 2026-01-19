package org.acme.cache;

import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class LookupService {

    private final RequestScopeBean requestScopeBean;

    @Inject
    public LookupService(RequestScopeBean requestScopeBean) {
        this.requestScopeBean = requestScopeBean;
    }

    public String lookup() {
        return requestScopeBean.getValue();
    }

    @CacheResult(cacheName = "test-cache")
    public String lookupFromCache() {
        return requestScopeBean.getValue();
    }

}
