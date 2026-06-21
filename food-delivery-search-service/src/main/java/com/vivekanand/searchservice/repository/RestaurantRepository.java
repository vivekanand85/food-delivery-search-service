package com.vivekanand.searchservice.repository;

import java.util.List;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import com.vivekanand.searchservice.document.Restaurant;

@Repository
public interface RestaurantRepository extends ElasticsearchRepository<Restaurant,String>{

	List<Restaurant> findBycuisine(String cuisine);
	List<Restaurant> findByIsOpenTrue();
}