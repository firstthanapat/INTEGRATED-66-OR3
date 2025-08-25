package sit.int221.backend.specifications;

import org.springframework.data.jpa.domain.Specification;
import sit.int221.backend.entities.Saleitem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

public class SaleitemSpecification {
    
    private static final Logger logger = LoggerFactory.getLogger(SaleitemSpecification.class);

    public static Specification<Saleitem> withFilters(
            String searchKeyword,
            List<String> filterBrands,
            Integer filterMinPrice,
            Integer filterMaxPrice,
            List<String> filterStorageSizes) {
        
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            try {
                // Search keyword in description, model, and color
                if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
                    logger.debug("Processing search keyword: '{}'", searchKeyword);
                    
                    // Split search keyword into tokens (words)
                    String[] tokens = searchKeyword.trim().split("\\s+");
                    logger.debug("Split into {} tokens: {}", tokens.length, Arrays.toString(tokens));
                    
                    // For each token, create a predicate that matches in any of the searchable fields
                    List<Predicate> tokenPredicates = new ArrayList<>();
                    
                     for (String token : tokens) {
                        if (!token.trim().isEmpty()) {
                            String trimmedToken = token.trim();
                            String keyword = "%" + trimmedToken.toLowerCase() + "%";
                            
                            List<Predicate> fieldPredicates = new ArrayList<>();
                            
                            // For description (CLOB field), use simple LIKE without any function
                            // This will be case-sensitive, but it's the only way to handle CLOB
                            Predicate descriptionPredicate = criteriaBuilder.like(
                                root.get("description"), 
                                "%" + trimmedToken + "%"
                            );
                            fieldPredicates.add(descriptionPredicate);
                            
                            // For model and color (VARCHAR fields), use lower() function for case-insensitive search
                            Predicate modelPredicate = criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("model")), keyword
                            );
                            fieldPredicates.add(modelPredicate);
                            
                            Predicate colorPredicate = criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("color")), keyword
                            );
                            fieldPredicates.add(colorPredicate);
                            
                            // Each token must match in at least one field (OR condition within token)
                            Predicate tokenPredicate = criteriaBuilder.or(fieldPredicates.toArray(new Predicate[0]));
                            tokenPredicates.add(tokenPredicate);
                            
                            logger.debug("Added token predicate for token: '{}'", trimmedToken);
                        }
                    
                    // All tokens must match (AND condition between tokens)
                    if (!tokenPredicates.isEmpty()) {
                        Predicate searchPredicate = criteriaBuilder.and(tokenPredicates.toArray(new Predicate[0]));
                        predicates.add(searchPredicate);
                        logger.debug("Added tokenized search predicate for {} tokens", tokenPredicates.size());
                    }
                    
                    
                }
                }

                // Brand filter
                if (filterBrands != null && !filterBrands.isEmpty()) {
                    logger.debug("Processing brand filters: {}", filterBrands);
                    predicates.add(root.get("brand").get("name").in(filterBrands));
                }

                // Price range filter
                if (filterMinPrice != null || filterMaxPrice != null) {
                    logger.debug("Processing price filters: min={}, max={}", filterMinPrice, filterMaxPrice);
                    if (filterMinPrice != null && filterMaxPrice != null) {
                        predicates.add(criteriaBuilder.between(root.get("price"), filterMinPrice, filterMaxPrice));
                    } else if (filterMinPrice != null) {
                        // ถ้าส่ง min อย่างเดียว ให้ max = min เพื่อใช้ BETWEEN query
                        predicates.add(criteriaBuilder.between(root.get("price"), filterMinPrice, filterMinPrice));
                    }
                    // ไม่รองรับการส่ง max อย่างเดียว
                }

                // Storage size filter
                if (filterStorageSizes != null && !filterStorageSizes.isEmpty()) {
                    logger.debug("Processing storage size filters: {}", filterStorageSizes);
                    List<Predicate> storagePredicates = new ArrayList<>();
                    
                    for (String storageSize : filterStorageSizes) {
                        if ("Not specified".equals(storageSize)) {
                            storagePredicates.add(criteriaBuilder.isNull(root.get("storageGb")));
                        } else {
                            // Extract number from "128Gb" format
                            String sizeStr = storageSize.replace("Gb", "").replace("GB", "");
                            try {
                                Integer size = Integer.parseInt(sizeStr);
                                storagePredicates.add(criteriaBuilder.equal(root.get("storageGb"), size));
                            } catch (NumberFormatException e) {
                                logger.warn("Invalid storage size format: {}", storageSize);
                                // Skip invalid storage size
                            }
                        }
                    }
                    
                    if (!storagePredicates.isEmpty()) {
                        predicates.add(criteriaBuilder.or(storagePredicates.toArray(new Predicate[0])));
                    }
                }

                logger.debug("Total predicates created: {}", predicates.size());
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
                
            } catch (Exception e) {
                logger.error("Error creating specification: {}", e.getMessage(), e);
                throw e;
            }
        };
    }
}
