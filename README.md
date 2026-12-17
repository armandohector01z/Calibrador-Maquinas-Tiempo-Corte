# Calculadora de Tiempo de Corte de Piezas

App Android en Kotlin que calcula el nuevo tiempo de corte de una pieza a partir de su largo actual, su tiempo actual y el largo deseado. La desarrollé durante mi estancia como Auxiliar de Ingeniería (verano 2025) para usarse en piso de producción.

## Problema

Para ajustar el tiempo de corte de una máquina a un nuevo largo de pieza, los operadores hacían una regla de tres a mano o con calculadora. Había que explicarle el procedimiento a cada persona y a veces la operación se planteaba al revés, lo que daba tiempos incorrectos.

## Solución

El operador solo captura tres valores y la app hace el cálculo:

```
tiempo nuevo = (largo deseado × tiempo actual) / largo actual
```

Funciones principales:

- **Cálculo inmediato** del tiempo de corte, con validación de campos vacíos y de largo actual en 0.
- **Identificador de pieza o lote** para cada cálculo.
- **Historial guardado en el teléfono** (SQLite) con fecha y hora de cada operación.
- **Buscador en tiempo real** del historial por identificador.
- **Eliminación** de registros individuales.
- Interfaz con componentes de Material Design.

## Tecnologías

Kotlin · Android SDK (minSdk 24, targetSdk 34) · SQLite (`SQLiteOpenHelper`) · Material Components · Gradle (Kotlin DSL)

## Estructura

```
app/src/main/java/com/example/calibradormaquina/
├── MainActivity.kt   # Interfaz, cálculo y lista del historial
├── DBHelper.kt       # Base de datos SQLite: insertar, buscar y eliminar
└── Calibracion.kt    # Modelo de datos de cada cálculo
```

## Capturas

<!-- Agrega aquí capturas de la app: docs/captura1.png -->

## Cómo ejecutarlo

1. Clona el repositorio.
2. Ábrelo en Android Studio con **File → Open**.
3. Espera a que termine la sincronización de Gradle.
4. Ejecútalo en un emulador o en un teléfono con Android 7.0 o superior.

## Autor

Héctor Armando Tejeda Robles
