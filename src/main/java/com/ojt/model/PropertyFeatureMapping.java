package com.ojt.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "property_feature_mapping")
@Getter
@Setter
@NoArgsConstructor
public class PropertyFeatureMapping {

    @EmbeddedId
    private PropertyFeatureMappingId id = new PropertyFeatureMappingId();

    @MapsId("propertyId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    @JsonIgnore
    private Property property;

    @MapsId("featureId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feature_id", nullable = false)
    private PropertyFeature feature;

    public PropertyFeatureMapping(Property property, PropertyFeature feature) {
        this.property = property;
        this.feature = feature;
        this.id = new PropertyFeatureMappingId();
        if (property.getPropertyId() != null) {
            this.id.setPropertyId(property.getPropertyId());
        }
        if (feature.getFeatureId() != null) {
            this.id.setFeatureId(feature.getFeatureId());
        }
    }

    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PropertyFeatureMappingId implements Serializable {

        private static final long serialVersionUID = 1L;

        @Column(name = "property_id")
        private Long propertyId;

        @Column(name = "feature_id")
        private Long featureId;

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof PropertyFeatureMappingId that)) {
                return false;
            }
            return Objects.equals(propertyId, that.propertyId)
                    && Objects.equals(featureId, that.featureId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(propertyId, featureId);
        }
    }
}
