/*
 * SecurityConfiguration class for configuring Spring Security with:
 * - Web security enabled with basic authentication
 * - Stateless session management (no sessions)
 * - Exclusion of certain paths (/encrypt/**, /decrypt/** from security checks)
 * - Integration with Active Directory LDAP authentication
 */
package es.luis.config.server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.ldap.authentication.ad.ActiveDirectoryLdapAuthenticationProvider;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collections;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    /**
     * Configures the web security to ignore certain request paths from authentication checks.
     * These paths are typically for public endpoints or specific functionality that should remain accessible without auth.
     * 
     * @return WebSecurityCustomizer bean to customize web security
     */
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return web -> web.ignoring().requestMatchers("/encrypt/**", "/decrypt/**");
    }

    /**
     * Configures the main security filter chain with authentication rules.
     * - Allows all requests to /actuator/** endpoints (for health checks, metrics)
     * - Requires authentication for all other requests
     * - Uses HTTP Basic authentication
     * - Stateless session policy (no server-side sessions are created)
     * 
     * @param http HttpSecurity builder
     * @return SecurityFilterChain bean
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authz -> authz
                        .requestMatchers("/actuator/**").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    /**
     * Creates an AuthenticationManager that uses multiple authentication providers.
     * In this configuration, it uses a single provider: the Active Directory LDAP provider.
     * The ProviderManager can be extended to support multiple auth providers (e.g., LDAP + password).
     * 
     * @return AuthenticationManager bean
     */
    @Bean
    public AuthenticationManager authenticationManager() {
        return new ProviderManager(Collections.singletonList(activeDirectoryLdapAuthenticationProvider()));
    }

    /**
     * Configures the Active Directory LDAP authentication provider.
     * Uses AD credentials to authenticate users against an Active Directory server.
     * 
     * @return AuthenticationProvider for Active Directory LDAP
     */
    @Bean
    public AuthenticationProvider activeDirectoryLdapAuthenticationProvider() {
        // AD domain name and LDAP server URL
        ActiveDirectoryLdapAuthenticationProvider provider = new ActiveDirectoryLdapAuthenticationProvider("test.local", "ldap://ad.test.local");
        
        // Enable conversion of SubErrorCodes to Java exceptions for better error handling
        provider.setConvertSubErrorCodesToExceptions(true);
        
        // Set true to use credentials from the authentication request object
        provider.setUseAuthenticationRequestCredentials(true);

        return provider;
    }
}