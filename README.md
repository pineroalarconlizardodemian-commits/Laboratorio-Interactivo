# Laboratorio Interactivo

Aplicación educativa de laboratorio químico en orientación **horizontal** (`landscape`) para **Android 8+** (`minSdk 26`), compilada para arquitecturas `armeabi-v7a` y `arm64-v8a`, desarrollada con **Kotlin**, **Java** y **Python**.

## Características principales

- **Tabla periódica (118 elementos):** Selección táctil, casilla numérica central superior con límite de **300,000** átomos por elemento, botón **Mezclar** arriba a la derecha y aviso rojo encima de la tabla cuando la mezcla produce una molécula inexistente.
- **Formación de moléculas:** Esferas con abreviación atómica (`C`, `O`, `Mn`, `Mg`, etc.), contador inferior si la cantidad está entre **2 y 300,000**, disposiciones geométricas (triángulo, cuadrado, octágono, etc.) y unión en ~3 segundos manteniendo presionado el botón inferior.
- **Vista de molécula:** Nombre completo (con `...` si supera 100 letras y vista desplazable con flecha `←`), abreviación debajo, ilustración de esferas y enlaces a la izquierda, ficha de información a la derecha y flecha `←` para ir al álbum.
- **Álbum de moléculas:** Almacena las moléculas creadas, permite reabrir su ficha o mantener presionado para seleccionar hasta **35,000** moléculas para **Borrar** o **Mezclar** (con validación al segundo 3 si la mezcla de moléculas es imposible).

## Repositorio

`https://github.com/pineroalarconlizardodemian/laboratorio-interactivo`

