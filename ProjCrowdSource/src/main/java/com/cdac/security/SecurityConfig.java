package com.cdac.security;



	import org.springframework.context.annotation.Bean;
	import org.springframework.context.annotation.Configuration;
	import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
	
	@Configuration
	@EnableWebSecurity
	@EnableMethodSecurity
	public class SecurityConfig {	
		@Bean
		SecurityFilterChain securityFilterChain(HttpSecurity http)
		{
			
			//HttpSecurtiy - buider of securityFilter chain
			//after all cutomization  -/. buid the chain
			//1.disable csrf protection
			http.csrf(csrf->csrf.disable());
			
			//2. disale creation http session 
//			http.sessionManagement(session-> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
			//retian only basic auth scheme fro supporting REST Clients
			
			http.httpBasic(Customizer.withDefaults());//kepp Basic AuthFilter 
			
			//4. Add URL Based autorization rules 
			http.authorizeHttpRequests(request ->request.requestMatchers("/","/login","/logout","/forgot-password"
					,"/reset-password"
					,"/register","/error").permitAll()
//					.requestMatchers(HttpMethod.GET,"/companies").permitAll()
					.requestMatchers(HttpMethod.POST,"/admin/**").hasRole("ADMIN")
					.requestMatchers(HttpMethod.POST,"/user/**").hasRole("TOURIST")
//					.requestMatchers(HttpMethod.PUT,"/place").hasRole("ADMIN")
//					.requestMatchers(HttpMethod.DELETE,"/place").hasRole("ADMIN")
					.anyRequest().authenticated()
			
			
	    )
		    .formLogin(form -> form
		        .loginPage("/login").successHandler((req, res , auth)->{
		        	boolean isAdmin = auth.getAuthorities().stream()
		        			.anyMatch(a-> a.getAuthority().equals("ROLE_ADMIN"));
		        	res.sendRedirect(isAdmin ? "/admin/places" : "/user");
		        			
		        })
//		        .defaultSuccessUrl("/plan-visit", true) // or your landing page
		        .permitAll()
		    )
		    // Handled by LogoutController
		    .logout(logout -> logout.disable());
			return http.build();
			 
		}
		
		@Bean
		PasswordEncoder passwordEncoder() {
		    return new BCryptPasswordEncoder();
		}
		
	    
	}


