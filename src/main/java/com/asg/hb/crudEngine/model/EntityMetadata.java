package com.asg.hb.crudEngine.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityMetadata {
    private String entityName;        // e.g., "Product"
    private String tableName;         // e.g., "products"
    private String moduleName;        // e.g., "inventory"
    private String packageName;       // e.g., "com.asg.hb.inventory"
    private String menuUrl;           // e.g., "/inventory/products"
    private String menuDisplayName;   // e.g., "Products"
    private boolean hasNameBangla = true;
    private boolean hasCode = true;
    private boolean hasStatus = true;
    private boolean hasPagination = true;
    private List<FieldMetadata> fields = new ArrayList<>();
    private List<RelationshipMetadata> relationships = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldMetadata {
        private String fieldName;      // e.g., "price"
        private String fieldType;      // e.g., "BigDecimal", "String", "Integer"
        private String columnName;     // e.g., "price"
        private Integer length;        // For String types
        private boolean nullable = true;
        private boolean unique = false;
        private String defaultValue;
        private boolean showInList = true;  // Show in table listing
        private boolean showInForm = true;  // Show in create/edit form
        private String label;          // Display label
        private String labelBangla;    // Bangla label
        private String validationMessage;
        private String inputType = "text"; // text, number, date, email, dropdown, etc.
        private String dropdownValues; // Comma-separated values for dropdown (e.g., "Male,Female,Other")
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RelationshipMetadata {
        private String fieldName;           // e.g., "category"
        private String targetEntity;        // e.g., "Category"
        private String targetPackage;       // e.g., "com.asg.hb.inventory.model"
        private String relationshipType;    // ManyToOne, OneToMany, OneToOne
        private String joinColumn;          // e.g., "category_id"
        private boolean nullable = true;
        private boolean showInList = true;
        private boolean showInForm = true;
        private String displayField = "name"; // Which field to display
    }
}