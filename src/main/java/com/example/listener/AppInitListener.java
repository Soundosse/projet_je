
package com.example.listener;

import com.example.model.ProduitDAO;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        // Récupérer le contexte de l'application
        ServletContext context = sce.getServletContext();

        // Créer une seule instance du DAO
        ProduitDAO dao = new ProduitDAO();

        // Partager le DAO avec toute l'application
        context.setAttribute("produitDAO", dao);

        System.out.println("Application démarrée : DAO initialisé !");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {

        System.out.println("Application arrêtée !");
    }
}
