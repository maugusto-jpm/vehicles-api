package com.tinnova.vehiclesapi.repositories.specifications;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.data.jpa.domain.Specification;

import com.tinnova.vehiclesapi.entities.Vehicle;

public class VehicleSpecifications {

    public static Specification<Vehicle> hasBrand(String brand) {
        return whenPresent(brand, value ->
            (root, query, cb) -> cb.equal(cb.lower(root.get("brand")), value.toLowerCase()));
    }

    public static Specification<Vehicle> hasYear(Integer year) {
        return whenPresent(year, value ->
            (root, query, cb) -> cb.equal(root.get("year"), value));
    }

    public static Specification<Vehicle> hasColor(String color) {
        return whenPresent(color, value ->
            (root, query, cb) -> cb.equal(cb.lower(root.get("color")), value.toLowerCase()));
    }

    public static Specification<Vehicle> priceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            var minOpt = Optional.ofNullable(min);
            var maxOpt = Optional.ofNullable(max);

            if (minOpt.isEmpty() && maxOpt.isEmpty()) return null;
            if (minOpt.isPresent() && maxOpt.isPresent()) {
                return cb.between(root.get("price"), min, max);
            }

            return
                minOpt
                .map(value -> cb.greaterThanOrEqualTo(root.get("price"), value))
                .orElse(cb.lessThanOrEqualTo(root.get("price"), max));
        };
    }

    private static <T> Specification<Vehicle> whenPresent(T value, Function<T, Specification<Vehicle>> specBuilder) {
        return
            Optional.ofNullable(value)
            .map(specBuilder)
            .orElse((root, query, cb) -> null);
    }

}
