package hu.blackbelt.osgi.hibernate;

/*-
 * #%L
 * OSGI Hibernate validator integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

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
