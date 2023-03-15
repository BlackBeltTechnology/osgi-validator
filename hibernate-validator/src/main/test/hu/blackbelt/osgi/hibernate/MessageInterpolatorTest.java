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

import hu.blackbelt.osgi.i18n.api.I18nService;
import hu.blackbelt.osgi.utils.test.MockOsgi;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Email;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.el.ExpressionFactory;
import javax.validation.*;
import javax.validation.constraints.*;
import java.util.Set;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

@Slf4j
public class MessageInterpolatorTest {

    private static Validator validator;

    @InjectMocks
    MessageInterpolator messageInterpolator;

    @Mock
    I18nService i18nService;

    ExpressionFactory expressionFactory = ExpressionFactory.newInstance();

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        Configuration<?> config = Validation.byDefaultProvider()
                .configure()
                .messageInterpolator(messageInterpolator);

        ValidatorFactory factory = config.buildValidatorFactory();
        validator = factory.getValidator();

        MockOsgi.setReferences(messageInterpolator, i18nService, expressionFactory);
    }

    @Test
    public void testInvalidUserName() throws Exception {
        User user = new User();
        user.setWorking(true);
        user.setAboutMe("Its all about me!");
        user.setAge(50);

        Set<ConstraintViolation<User>> violations = validator.validate(user);

        assertFalse(violations.isEmpty());
        assertThat(violations.iterator().next().getMessage(), equalTo("Name cannot be null"));
    }

    @Test
    public void testInvalidWithSimpleResource() throws Exception {
        SimpleResourceMessage simpleResourceMessage = new SimpleResourceMessage();
        simpleResourceMessage.setSizeTest("Short");

        when(i18nService.getTemplate("simpleResourceMessage")).thenReturn("Simple Resource");
        Set<ConstraintViolation<SimpleResourceMessage>> violations = validator.validate(simpleResourceMessage);

        assertFalse(violations.isEmpty());
        assertThat(violations.iterator().next().getMessage(), equalTo("Simple Resource"));
    }


    @Test
    public void testInvalidWithContextResource() throws Exception {
        SimpleResourceMessage simpleResourceMessage = new SimpleResourceMessage();
        simpleResourceMessage.setSizeTest("Short");

        when(i18nService.getTemplate("simpleResourceMessage")).thenReturn("\"${validatedValue}\" is not in range (min: {min}, max: {max})");
        Set<ConstraintViolation<SimpleResourceMessage>> violations = validator.validate(simpleResourceMessage);

        assertFalse(violations.isEmpty());
        assertThat(violations.iterator().next().getMessage(), equalTo("\"Short\" is not in range (min: 10, max: 200)"));
    }

    @Test
    public void testInvalidWithEmbeddedContextResource() throws Exception {
        EmbeddedResourceMessage embeddedResourceMessage = new EmbeddedResourceMessage();
        embeddedResourceMessage.setSizeTest("Short");

        // when(i18nService.getTemplate("simpleResourceMessage")).thenReturn("\"${validatedValue}\" is not in range (min: {min}, max: {max})");
        Set<ConstraintViolation<EmbeddedResourceMessage>> violations = validator.validate(embeddedResourceMessage);

        assertFalse(violations.isEmpty());
        assertThat(violations.iterator().next().getMessage(), equalTo("\"Short\" is not in range (min: 10, max: 200)"));
    }

    @Data
    public class User {

        @NotNull(message = "Name cannot be null")
        private String name;

        @AssertTrue
        private boolean working;

        @Size(min = 10, max = 200, message
                = "About Me must be between 10 and 200 characters")
        private String aboutMe;

        @Min(value = 18, message = "Age should not be less than 18")
        @Max(value = 150, message = "Age should not be greater than 150")
        private int age;

        @Email(message = "Email should be valid")
        private String email;

    }


    @Data
    public class SimpleResourceMessage {

        @Size(min = 10, max = 200, message
                = "simpleResourceMessage")
        private String sizeTest;

    }

    @Data
    public class EmbeddedResourceMessage {

        @Size(min = 10, max = 200, message
                = "\"${validatedValue}\" is not in range (min: {min}, max: {max})")
        private String sizeTest;

    }

}
