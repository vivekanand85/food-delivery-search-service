package com.vivekanand.searchservice.document;

import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItem {
	@Field(type=FieldType.Text)
	private String name;
	@Field(type = FieldType.Double)
	private Double price;
	@Field(type = FieldType.Boolean)
	private boolean veg;
	
	
}
