package com.pineroalarconlizardodemian.laboratoriointeractivo.model

import android.content.res.Resources
import com.pineroalarconlizardodemian.laboratoriointeractivo.R
import org.xmlpull.v1.XmlPullParser

fun loadPeriodicElementsFromRaw(resources: Resources): List<PeriodicElement> {
    val result = mutableListOf<PeriodicElement>()
    val parser = resources.getXml(R.raw.periodic_table_118)

    var eventType = parser.eventType
    while (eventType != XmlPullParser.END_DOCUMENT) {
        if (eventType == XmlPullParser.START_TAG && parser.name == "element") {
            val atomicNumber = parser.getAttributeValue(null, "number")?.toIntOrNull() ?: 0
            val symbol = parser.getAttributeValue(null, "symbol").orEmpty()
            val name = parser.getAttributeValue(null, "name").orEmpty()
            val atomicMass = parser.getAttributeValue(null, "mass")?.toDoubleOrNull() ?: 0.0
            val category = parser.getAttributeValue(null, "category").orEmpty()

            if (atomicNumber > 0 && symbol.isNotEmpty()) {
                result.add(
                    PeriodicElement(
                        atomicNumber = atomicNumber,
                        symbol = symbol,
                        name = name,
                        atomicMass = atomicMass,
                        category = category
                    )
                )
            }
        }
        eventType = parser.next()
    }
    return result
}
