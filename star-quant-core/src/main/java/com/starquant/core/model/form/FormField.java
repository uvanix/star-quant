package com.starquant.core.model.form;

import lombok.Data;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
public class FormField {

    private String name;

    private String label;

    private String placeholder;

    private FormFieldType type;

    private boolean required;

    private boolean fixed;

    private boolean adjust;

    private String[] options;

    private String[] optionsVal;

    private int order;

    private String unit;

    private Object value;

    private double max;

    private double min;

    private double step;
}
