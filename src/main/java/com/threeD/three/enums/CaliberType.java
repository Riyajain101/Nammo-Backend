package com.threeD.three.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CaliberType {
    @JsonProperty("SMALL CALIBER AMMUNITION")
    SMALL_CALIBER,
    @JsonProperty("MEDIUM CALIBER AMMUNITION")
    MEDIUM_CALIBER,
    @JsonProperty("LARGE CALIBER AMMUNITION")
    LARGE_CALIBER,
    @JsonProperty("SHOULDER FIRED SYSTEMS CALIBER AMMUNITION")
    SHOULDER_FIRED_SYSTEMS,
    @JsonProperty("OTHER PRODUCTS AND SERVICES CALIBER AMMUNITION")
    OTHER_PRODUCTS_AND_SERVICES
}
