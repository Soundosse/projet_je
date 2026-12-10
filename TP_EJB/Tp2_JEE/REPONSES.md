Question 1 : 
Lorsque la connexion échoue, on utilise forward parce qu'il permet de transférer directement la requête vers login.jsp sans créer une nouvelle requête HTTP.
En revanche, lorsque la connexion réussit, on utilise sendRedirect vers /dashboard. Cela permet au navigateur d'effectuer une nouvelle requête HTTP vers le tableau de bord. La session contenant l'utilisateur connecté est conservée

Question 2 : 
a) Si doPost fait un forward vers la liste :
Le navigateur affiche la liste des produits, mais l'URL correspond toujours à la requête POST. Si l'utilisateur appuie sur F5, le navigateur peut demander de renvoyer le formulaire POST. Le produit risque donc d'être ajouté une deuxième fois.

b) Si doPost fait un redirect vers la liste :
Après l'ajout du produit, le serveur effectue une redirection vers /produits. Le navigateur envoie alors une nouvelle requête GET pour afficher la liste.
Si l'utilisateur appuie sur F5, il actualise simplement la liste avec une requête GET, sans soumettre à nouveau le formulaire.
On utilise le pattern Post/Redirect/Get (PRG)


Question 3 :
Avec ${produit.nom}, la valeur est affichée directement dans la page HTML. L'Expression Language (EL) ne réalise pas automatiquement l'échappement des caractères HTML. Le navigateur peut donc interpréter la balise script comme du code HTML/JavaScript, ce qui peut provoquer une attaque XSS.

Avec <c:out value="${produit.nom}"/>, les caractères spéciaux HTML sont échappés par défaut. La balise script est alors affichée comme du texte et n'est pas interprétée par le navigateur.


Question 4 :
L'avantage principal d'un filtre est de centraliser le contrôle d'accès dans un seul composant au lieu de répéter la même vérification dans chaque servlet protégée.

Avec AuthFilter, on vérifie une seule fois si l'utilisateur possède une session valide. Si l'utilisateur est connecté, le filtre autorise la poursuite de la requête  Sinon, il le redirige vers la page de connexion.
