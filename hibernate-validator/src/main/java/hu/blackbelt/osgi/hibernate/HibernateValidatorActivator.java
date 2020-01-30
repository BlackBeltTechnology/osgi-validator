package hu.blackbelt.osgi.hibernate;

import org.hibernate.validator.HibernateValidator;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

import javax.validation.MessageInterpolator;
import javax.validation.spi.ValidationProvider;
import java.util.Hashtable;

@Component(immediate = true)
public class HibernateValidatorActivator {

    private ServiceRegistration<ValidationProvider> validationProviderServiceRegistration;

    @Reference
    MessageInterpolator messageInterpolator;

    @Activate
    public void activate(BundleContext bundleContext) {
        HibernateValidator hibernateValidator = new HibernateValidator();
        validationProviderServiceRegistration = bundleContext.registerService(ValidationProvider.class, hibernateValidator, new Hashtable<>());
    }

    @Deactivate
    public void deactivate(BundleContext bundleContext) {
        validationProviderServiceRegistration.unregister();
    }

}
