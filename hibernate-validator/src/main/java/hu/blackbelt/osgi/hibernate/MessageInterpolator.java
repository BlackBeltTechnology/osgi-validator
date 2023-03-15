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
import hu.blackbelt.osgi.i18n.api.LocaleProvider;
import hu.blackbelt.osgi.i18n.util.I18NUtil;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.internal.engine.messageinterpolation.InterpolationTerm;
import org.hibernate.validator.internal.engine.messageinterpolation.InterpolationTermType;
import org.hibernate.validator.internal.engine.messageinterpolation.parser.MessageDescriptorFormatException;
import org.hibernate.validator.internal.engine.messageinterpolation.parser.Token;
import org.hibernate.validator.internal.engine.messageinterpolation.parser.TokenCollector;
import org.hibernate.validator.internal.engine.messageinterpolation.parser.TokenIterator;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import javax.el.ExpressionFactory;
import javax.validation.ValidationException;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component(immediate = true)
@Designate(ocd = MessageInterpolator.Config.class)
@Slf4j
public class MessageInterpolator implements javax.validation.MessageInterpolator {

    @ObjectClassDefinition
    public @interface Config {

        @AttributeDefinition(name = "Default locale")
        String defaultLocale() default "";
    }

    private static final Pattern LEFT_BRACE = Pattern.compile("\\{", Pattern.LITERAL);
    private static final Pattern RIGHT_BRACE = Pattern.compile("\\}", Pattern.LITERAL);
    private static final Pattern SLASH = Pattern.compile("\\\\", Pattern.LITERAL);
    private static final Pattern DOLLAR = Pattern.compile("\\$", Pattern.LITERAL);

    @Reference
    ExpressionFactory expressionFactory;

    @Reference
    I18nService i18nService;

    @Reference(cardinality = ReferenceCardinality.OPTIONAL)
    LocaleProvider localeProvider;

    private Locale defaultLocale;

    private Supplier<Locale> localeSupplier = () -> localeProvider != null && localeProvider.getLocale().isPresent() ? localeProvider.getLocale().get() : (defaultLocale != null ? defaultLocale : Locale.getDefault());

    @Activate
    void activate(Config config) {
        defaultLocale = I18NUtil.getLocaleFromBCP47(config.defaultLocale());
    }

    @Override
    public String interpolate(String message, Context context) {
        String interpolatedMessage = message;
        try {
            interpolatedMessage = interpolateMessage(message, context, localeSupplier.get());
        } catch (MessageDescriptorFormatException e) {
            log.warn(e.getMessage());
        }
        return interpolatedMessage;
    }

    @Override
    public String interpolate(String message, Context context, Locale locale) {
        String interpolatedMessage = message;
        try {
            interpolatedMessage = interpolateMessage(message, context, locale);
        } catch (ValidationException e) {
            log.warn(e.getMessage());
        }
        return interpolatedMessage;
    }

    public String interpolate(Context context, Locale locale, String term) {
        InterpolationTerm expression = new InterpolationTerm(term, locale, expressionFactory);
        return expression.interpolate(context);
    }

    /**
     * Runs the message interpolation according to algorithm specified in the Bean Validation specification.
     * <br/>
     * Note:
     * <br/>
     * Look-ups in user bundles is recursive whereas look-ups in default bundle are not!
     *
     * @param message the message to interpolate
     * @param context the context for this interpolation
     * @param locale the {@code Locale} to use for the resource bundle.
     *
     * @return the interpolated message.
     */
    private String interpolateMessage(String message, Context context, Locale locale)
            throws MessageDescriptorFormatException {

        /*
        String template = i18nService.getTemplate(message);
        if (template == null) {
            template = message;
        }

        String resolvedMessage = interpolateBundleMessage(i18nService.getTemplate(template), locale);
        */
        String resolvedMessage = i18nService.getTemplate(message);
        if (resolvedMessage == null) {
            resolvedMessage = message;
        }

        // Resolve parameter expressions
        TokenCollector tokenCollector = new TokenCollector(resolvedMessage, InterpolationTermType.PARAMETER);
        List<Token> tokens = tokenCollector.getTokenList();
        resolvedMessage = interpolateExpression(new TokenIterator(tokens), context, locale);

        // Resolve EL expressions
        tokenCollector = new TokenCollector(resolvedMessage, InterpolationTermType.EL);
        tokens = tokenCollector.getTokenList();

        resolvedMessage = interpolateExpression(new TokenIterator(tokens), context, locale);

        // last but not least we have to take care of escaped literals
        resolvedMessage = replaceEscapedLiterals(resolvedMessage);

        return resolvedMessage;
    }


    private String interpolateExpression(TokenIterator tokenIterator, Context context, Locale locale)
            throws MessageDescriptorFormatException {
        while (tokenIterator.hasMoreInterpolationTerms()) {
            String term = tokenIterator.nextInterpolationTerm();

            String resolvedExpression = interpolate(context, locale, term);
            tokenIterator.replaceCurrentInterpolationTerm(resolvedExpression);
        }
        return tokenIterator.getInterpolatedMessage();
    }

    private String interpolateBundleMessage(String message, Locale locale)
            throws MessageDescriptorFormatException {
        TokenCollector tokenCollector = new TokenCollector(message, InterpolationTermType.PARAMETER);
        TokenIterator tokenIterator = new TokenIterator(tokenCollector.getTokenList());
        while (tokenIterator.hasMoreInterpolationTerms()) {
            String term = tokenIterator.nextInterpolationTerm();
            String resolvedParameterValue = resolveParameter(term, locale);
            tokenIterator.replaceCurrentInterpolationTerm(resolvedParameterValue);
        }
        return tokenIterator.getInterpolatedMessage();
    }

    private String resolveParameter(String parameterName, Locale locale)
            throws MessageDescriptorFormatException {
        String parameterValue = i18nService.getTemplate(removeCurlyBraces(parameterName));
        if (parameterName == null) {
            parameterValue = parameterName;
        }
        return parameterValue;
    }

    private String removeCurlyBraces(String parameter) {
        return parameter.substring(1, parameter.length() - 1);
    }

    private String replaceEscapedLiterals(String resolvedMessage) {
        String ret = LEFT_BRACE.matcher(resolvedMessage).replaceAll("{");
        ret = RIGHT_BRACE.matcher(ret).replaceAll("}");
        ret = SLASH.matcher(ret).replaceAll(Matcher.quoteReplacement("\\"));
        ret = DOLLAR.matcher(ret).replaceAll(Matcher.quoteReplacement("$"));
        return ret;
    }
}
