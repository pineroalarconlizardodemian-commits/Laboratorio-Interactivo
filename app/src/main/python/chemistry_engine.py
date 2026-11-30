KNOWN_MOLECULES = {
    ("C", 1, "H", 4): ("Metano", "CH₄", "Hidrocarburo más simple con geometría tetraédrica."),
    ("C", 1, "O", 2): ("Dióxido de carbono", "CO₂", "Compuesto lineal formado por carbono y oxígeno."),
    ("Cl", 1, "Na", 1): ("Cloruro de sodio", "NaCl", "Sal iónica formada por sodio y cloro."),
    ("H", 2, "O", 1): ("Agua", "H₂O", "Compuesto covalente polar formado por dos hidrógenos y un oxígeno."),
    ("H", 3, "N", 1): ("Amoníaco", "NH₃", "Compuesto formado por nitrógeno e hidrógeno."),
}


def validate_atom_mix(symbol_counts: dict) -> dict:
    """Valida si un diccionario {simbolo: cantidad} forma una molécula conocida."""
    filtered = {str(k): int(v) for k, v in symbol_counts.items() if int(v) > 0}
    if not filtered:
        return {
            "valid": False,
            "reason": "Error: la mezcla de átomos que quieres hacer formarían una molécula inexistente, es imposible tanto en la vida real como en la aplicación."
        }

    flat_key = tuple(item for pair in sorted(filtered.items()) for item in pair)
    if flat_key in KNOWN_MOLECULES:
        name, formula, summary = KNOWN_MOLECULES[flat_key]
        return {
            "valid": True,
            "name": name,
            "formula": formula,
            "summary": summary,
        }

    return {
        "valid": False,
        "reason": "Error: la mezcla de átomos que quieres hacer formarían una molécula inexistente, es imposible tanto en la vida real como en la aplicación."
    }
  
