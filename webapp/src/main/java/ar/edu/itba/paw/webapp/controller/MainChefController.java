package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.SearchForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.util.List;


@Controller
public class MainChefController {

    private final CategoryService categoryService;
    private final NeighborhoodService neighborhoodService;
    private final ChefService chefService;

    protected int currentPage = 1;

    @Autowired
    public MainChefController(final CategoryService categoryService, final NeighborhoodService neighborhoodService, final ChefService chefService) {
        this.categoryService = categoryService;
        this.neighborhoodService = neighborhoodService;
        this.chefService = chefService;
    }


    @RequestMapping(method = RequestMethod.GET, path = "/landingChef/{page:\\d+}")
    public ModelAndView showChefs(
            @PathVariable(value = "page", required = false) Integer page,
            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
            @RequestParam(value = "category", required = false) int[] category,
            @ModelAttribute("currentUser") User current) {

        currentPage = page;
        if(currentPage < 1){
            currentPage = 1;
        }
        final ModelAndView mav = new ModelAndView("main/landingChef");


        List<Chef> chefs=chefService.getChefs(category, neighborhood, current, currentPage);
        for(Chef c : chefs){
            c.setCategoryList(categoryService.getCategoriesFromChef(c));
        }
        mav.addObject("chefs", chefs);
        mav.addObject("categories", categoryService.getCategoriesAndCant(current));
        mav.addObject("neighborhoods", neighborhoodService.getNeighborhoodsAndCant(current));
        mav.addObject("selectedCats", category);
        mav.addObject("selectedNeighbs", neighborhood);
        mav.addObject("page", currentPage);
        mav.addObject("isSearch",false);
        mav.addObject("nextPage",chefService.nextPage(category,neighborhood,currentPage,current));
        return mav;
    }
    @RequestMapping(method = RequestMethod.GET, path = "/searchChef")
    public ModelAndView searchChef(@Valid @ModelAttribute("search") SearchForm form,
                                   final BindingResult errors,
                                   @ModelAttribute("currentUser") User current)  {

        final ModelAndView mav = new ModelAndView("main/landingChef");
        mav.addObject("chefs", chefService.searchChefsByName(form.getText()));
        mav.addObject("categories", categoryService.getCategoriesAndCant(current));
        mav.addObject("neighborhoods", neighborhoodService.getNeighborhoodsAndCant(current));
        mav.addObject("page", currentPage);
        mav.addObject("isSearch",true);
        mav.addObject("searchResult",form.getText());
        return mav;
    }
    @RequestMapping(method = RequestMethod.GET, path = "/landingChef/")
    public ModelAndView showChefs(
            @RequestParam(value = "neighborhood", required = false) int[] neighborhood,
            @RequestParam(value = "category", required = false) int[] category,
            @ModelAttribute("currentUser") User current) {

        return showChefs(1, neighborhood, category, current);
    }


}
