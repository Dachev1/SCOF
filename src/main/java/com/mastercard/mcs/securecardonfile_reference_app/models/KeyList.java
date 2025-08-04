package com.mastercard.mcs.securecardonfile_reference_app.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class KeyList {
    @JsonProperty("keys")
    private List<Key> keys;
}
