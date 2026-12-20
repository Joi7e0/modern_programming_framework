package ua.edu.catalog.web.http;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Вибір мови через посилання ?lang=uk / ?lang=en (запам'ятовується в cookie).
 * Без вибору мова береться із заголовка Accept-Language браузера: його читає
 * AcceptHeaderLocaleResolver, який реєструє @EnableWebMvc. Фільтр лише підміняє
 * мову запиту, тож обидва способи працюють через той самий механізм.
 */
@Component
public class LanguageFilter extends OncePerRequestFilter {

    static final String PARAM = "lang";
    static final String COOKIE = "lang";
    private static final Set<String> SUPPORTED = Set.of("uk", "en");
    private static final int ONE_YEAR = 365 * 24 * 60 * 60;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws ServletException, IOException {
        String lang = req.getParameter(PARAM);
        if (lang != null && SUPPORTED.contains(lang)) {
            Cookie cookie = new Cookie(COOKIE, lang);
            cookie.setPath("/");
            cookie.setMaxAge(ONE_YEAR);
            cookie.setHttpOnly(true);
            resp.addCookie(cookie);
        } else {
            lang = fromCookie(req);
        }
        chain.doFilter(lang == null ? req : new LocaleRequest(req, Locale.forLanguageTag(lang)), resp);
    }

    private static String fromCookie(HttpServletRequest req) {
        if (req.getCookies() == null) {
            return null;
        }
        for (Cookie c : req.getCookies()) {
            if (COOKIE.equals(c.getName()) && SUPPORTED.contains(c.getValue())) {
                return c.getValue();
            }
        }
        return null;
    }

    /** Запит, у якому мова (getLocale, Accept-Language) замінена на вибрану. */
    private static final class LocaleRequest extends HttpServletRequestWrapper {
        private final Locale locale;

        LocaleRequest(HttpServletRequest req, Locale locale) {
            super(req);
            this.locale = locale;
        }

        @Override
        public Locale getLocale() {
            return locale;
        }

        @Override
        public Enumeration<Locale> getLocales() {
            return Collections.enumeration(List.of(locale));
        }

        @Override
        public String getHeader(String name) {
            return "Accept-Language".equalsIgnoreCase(name) ? locale.toLanguageTag() : super.getHeader(name);
        }
    }
}
