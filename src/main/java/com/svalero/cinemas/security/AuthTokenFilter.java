package com.svalero.cinemas.security;

import com.svalero.cinemas.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            //Le pido a la petición que nos enseñe la cabecera 'Authorization'
            String jwt = parseJwt(request);

            //Si trae token y además la máquina dice que es válido...
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {

                //Se lee el nombre que viene escrito en el token
                String username = jwtUtils.getUserNameFromJwtToken(jwt);

                //Vamos a la base de datos a por su ficha de usuario
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                //Rellenamos la tarjeta de visitante oficial de Spring Security
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                //Le colgamos la tarjeta de visitante al cuello (lo guardamos en el contexto)
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("No se puede establecer la autenticación del usuario: {}", e.getMessage());
        }

        //Pase lo que pase, abrimos la puerta para que el siguiente filtro o el controlador decida qué hacer
        filterChain.doFilter(request, response);
    }

    // Método de ayuda para recortar la palabra "Bearer "
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }

        return null;
    }
}
