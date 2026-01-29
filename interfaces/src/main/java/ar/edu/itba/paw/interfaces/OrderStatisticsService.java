package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;

import java.util.Map;

public interface OrderStatisticsService {

    Map<String, Integer> getChefOrderCounts(Chef chef);

}




