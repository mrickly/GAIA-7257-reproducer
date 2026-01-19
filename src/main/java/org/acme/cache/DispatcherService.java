package org.acme.cache;

import io.smallrye.context.api.ManagedExecutorConfig;
import io.smallrye.context.api.NamedInstance;
import jakarta.enterprise.context.ApplicationScoped;

import jakarta.enterprise.context.control.RequestContextController;
import jakarta.inject.Inject;
import org.eclipse.microprofile.context.ManagedExecutor;
import org.eclipse.microprofile.context.ThreadContext;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@ApplicationScoped
public class DispatcherService {

    private final ManagedExecutor noCdiManagedExecutor;

    private final ManagedExecutor cdiManagedExecutor;

    private final RequestContextController requestContextController;

    private final RequestScopeBean requestScopeBean;

    private final LookupService lookupService;

    @Inject
    public DispatcherService(@ManagedExecutorConfig(propagated = ThreadContext.ALL_REMAINING, cleared = ThreadContext.CDI)
                             @NamedInstance("no-cdi") ManagedExecutor noCdiManagedExecutor, ManagedExecutor cdiManagedExecutor,
                             RequestContextController requestContextController, RequestScopeBean requestScopeBean, LookupService lookupService) {
        this.noCdiManagedExecutor = noCdiManagedExecutor;
        this.cdiManagedExecutor = cdiManagedExecutor;
        this.requestContextController = requestContextController;
        this.requestScopeBean = requestScopeBean;
        this.lookupService = lookupService;
    }

    public CompletableFuture<String> lookupWithoutCdi() {
        return lookup(noCdiManagedExecutor);
    }

    public CompletableFuture<String> lookupFromCacheWithoutCdi() {
        return lookupFromCache(noCdiManagedExecutor);
    }

    public CompletableFuture<String> lookupWithCdi() {
        return lookup(cdiManagedExecutor);
    }

    public CompletableFuture<String> lookupFromCacheWithCdi() {
        return lookupFromCache(cdiManagedExecutor);
    }

    public CompletableFuture<String> lookup(ManagedExecutor managedExecutor) {
        Supplier<String> supplier = () -> {
            requestContextController.activate();
            try {
                requestScopeBean.setValue("expected");
                return lookupService.lookup();
            } finally {
                requestScopeBean.setValue(null);
                requestContextController.deactivate();
            }
        };
        return managedExecutor.supplyAsync(supplier);
    }

    public CompletableFuture<String> lookupFromCache(ManagedExecutor managedExecutor) {
        Supplier<String> supplier = () -> {
            requestContextController.activate();
            try {
                requestScopeBean.setValue("expected");
                return lookupService.lookupFromCache();
            } finally {
                requestScopeBean.setValue(null);
                requestContextController.deactivate();
            }
        };
        return managedExecutor.supplyAsync(supplier);
    }

}
