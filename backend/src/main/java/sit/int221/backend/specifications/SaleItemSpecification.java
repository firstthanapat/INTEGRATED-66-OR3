package sit.int221.backend.specifications;

import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import sit.int221.backend.entities.Saleitem;
import sit.int221.backend.entities.Brand;

import java.util.List;

public class SaleItemSpecification {

    public static Specification<Saleitem> withSearchKeyword(String searchKeyword) {
        return (root, query, criteriaBuilder) -> {
            if (searchKeyword == null || searchKeyword.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String keyword = "%" + searchKeyword.trim() + "%";
            
            // Search in description, model, and color fields
            // Handle null values properly
            Predicate descriptionPredicate = criteriaBuilder.like(
                criteriaBuilder.coalesce(root.get("description"), ""), keyword);
            Predicate modelPredicate = criteriaBuilder.like(
                criteriaBuilder.coalesce(root.get("model"), ""), keyword);
            Predicate colorPredicate = criteriaBuilder.like(
                criteriaBuilder.coalesce(root.get("color"), ""), keyword);
            
            return criteriaBuilder.or(descriptionPredicate, modelPredicate, colorPredicate);
        };
    }

    public static Specification<Saleitem> withBrands(List<String> brands) {
        return (root, query, criteriaBuilder) -> {
            if (brands == null || brands.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            Join<Saleitem, Brand> brandJoin = root.join("brand");
            return brandJoin.get("name").in(brands);
        };
    }

    public static Specification<Saleitem> withPriceRange(Integer minPrice, Integer maxPrice) {
        return (root, query, criteriaBuilder) -> {
            if (minPrice == null && maxPrice == null) {
                return criteriaBuilder.conjunction();
            }
            
            if (minPrice != null && maxPrice != null) {
                return criteriaBuilder.between(root.get("price"), minPrice, maxPrice);
            } else if (minPrice != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice);
            } else {
                return criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice);
            }
        };
    }

    public static Specification<Saleitem> withStorageSizes(List<String> storageSizes) {
        return (root, query, criteriaBuilder) -> {
            if (storageSizes == null || storageSizes.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            // Handle "Not specified" case
            boolean includeNotSpecified = storageSizes.contains("Not specified");
            List<String> numericSizes = storageSizes.stream()
                .filter(size -> !"Not specified".equals(size))
                .map(size -> size.replace("Gb", ""))
                .toList();
            
            Predicate storagePredicate;
            if (!numericSizes.isEmpty() && includeNotSpecified) {
                // Both numeric sizes and "Not specified"
                Predicate numericPredicate = root.get("storageGb").in(
                    numericSizes.stream().map(Integer::parseInt).toList());
                Predicate nullPredicate = criteriaBuilder.isNull(root.get("storageGb"));
                storagePredicate = criteriaBuilder.or(numericPredicate, nullPredicate);
            } else if (!numericSizes.isEmpty()) {
                // Only numeric sizes
                storagePredicate = root.get("storageGb").in(
                    numericSizes.stream().map(Integer::parseInt).toList());
            } else if (includeNotSpecified) {
                // Only "Not specified"
                storagePredicate = criteriaBuilder.isNull(root.get("storageGb"));
            } else {
                return criteriaBuilder.conjunction();
            }
            
            return storagePredicate;
        };
    }
}
