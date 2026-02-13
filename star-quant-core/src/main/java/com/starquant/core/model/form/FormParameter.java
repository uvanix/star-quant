package com.starquant.core.model.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
public abstract class FormParameter {

    @SneakyThrows
    public FormParameter resolveFormField(Map<String, FormField> fieldMap) {
        for (Map.Entry<String, FormField> e : fieldMap.entrySet()) {
            Field f = this.getClass().getDeclaredField(e.getKey());
            FormField cf = e.getValue();
            if (Objects.nonNull(cf.getValue())) {
                f.set(this, cf.getValue());
            }
        }
        return this;
    }

    @JsonIgnore
    @SneakyThrows
    public Map<String, FormField> getFormField() {
        Field[] fs = this.getClass().getDeclaredFields();
        Map<String, FormField> fieldMap = new HashMap<>();
        for (Field f : fs) {
            if (f.isAnnotationPresent(Deprecated.class)) {
                continue;
            }
            if (!f.isAnnotationPresent(FormSetting.class)) {
                continue;
            }
            if (f.canAccess(this)) {
                f.setAccessible(true);
            }
            Object value = f.get(this);
            FormSetting anno = f.getAnnotation(FormSetting.class);
            String fieldName = f.getName();
            fieldMap.put(fieldName, new FormField().setName(f.getName())
                .setLabel(anno.label())
                .setPlaceholder(anno.placeholder())
                .setType(anno.type())
                .setRequired(anno.required())
                .setFixed(anno.fixed())
                .setOptions(anno.options())
                .setOptionsVal(anno.optionsVal())
                .setOrder(anno.order())
                .setUnit(anno.unit())
                .setValue(value)
                .setMax(anno.max())
                .setMin(anno.min())
                .setStep(anno.step())
            );
        }
        return fieldMap;
    }
}
