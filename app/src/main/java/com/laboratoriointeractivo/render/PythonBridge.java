package com.pineroalarconlizardodemian.laboratoriointeractivo.render;

import android.content.Context;

import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

import java.util.HashMap;
import java.util.Map;

public class PythonBridge {

    public static class ValidationResult {
        public final boolean valid;
        public final String name;
        public final String formula;
        public final String summary;
        public final String reason;

        public ValidationResult(boolean valid, String name, String formula, String summary, String reason) {
            this.valid = valid;
            this.name = name;
            this.formula = formula;
            this.summary = summary;
            this.reason = reason;
        }
    }

    public static ValidationResult validateAtomMix(Context context, Map<String, Integer> counts) {
        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(context));
        }
        Python py = Python.getInstance();
        PyObject module = py.getModule("chemistry_engine");

        Map<PyObject, PyObject> pyMap = new HashMap<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            pyMap.put(PyObject.fromJava(entry.getKey()), PyObject.fromJava(entry.getValue()));
        }

        PyObject response = module.callAttr("validate_atom_mix", pyMap);
        boolean valid = response.get("valid").toBoolean();
        String name = response.containsKey("name") ? response.get("name").toString() : "";
        String formula = response.containsKey("formula") ? response.get("formula").toString() : "";
        String summary = response.containsKey("summary") ? response.get("summary").toString() : "";
        String reason = response.containsKey("reason") ? response.get("reason").toString() : "";

        return new ValidationResult(valid, name, formula, summary, reason);
    }
}
