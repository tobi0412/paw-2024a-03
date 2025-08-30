// package ar.edu.itba.paw.webapp.controller;

// import ar.edu.itba.paw.interfaces.*;
// import ar.edu.itba.paw.models.User;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.core.Authentication;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.web.bind.annotation.ModelAttribute;

// public abstract class AbstractController {

//     protected final UserService userService;

//     protected final ChefService chefService;
//     @Autowired
//     public AbstractController(UserService userService, ChefService chefService){
//         this.userService = userService;
//         this.chefService = chefService;
//     }

//     @ModelAttribute("currentUser")
//     public User getCurrentUser() {
//         Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//         if(auth == null){
//             return null;
//         }
//         String mail = auth.getName();
//         User user = userService.findByMail(mail).orElse(null);
//         if(user != null && user.isIsChef()){
//             return chefService.findChefById(user.getId()).orElse(null);
//         }
//         return user;
//     }
// }
