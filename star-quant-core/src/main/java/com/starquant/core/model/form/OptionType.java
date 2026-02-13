package com.starquant.core.model.form;

public record OptionType(String value, String label, OptionType[] children) {
}
