# 🎓 NotasApp — Gestión de Calificaciones

Aplicación de escritorio en **Java (Swing)** para registrar estudiantes, calcular
su **nota definitiva** (35 % primer parcial, 35 % segundo parcial, 30 % examen
final), ver las estadísticas del curso y guardar todo en un **archivo de texto**.
Está construida con el patrón **Modelo–Vista–Controlador (MVC)**, capas
separadas, pruebas propias y una interfaz gráfica moderna.

> Proyecto académico — Programación orientada a objetos. Autor: **Johan Camilo Garavito**.

![Captura de NotasApp](docs/captura.png)

---

## ✨ Características

- **Tablero con indicadores**: número de estudiantes, promedio del curso, rango
  de notas, aprobados y reprobados con su porcentaje.
- **Formulario inteligente**:
  - Vista previa de la definitiva y del estado mientras se escriben las notas.
  - Errores señalados en el propio campo, con mensaje claro y foco automático.
  - Acepta nombres con tildes, ñ, guiones y apóstrofos (`José Muñoz`, `O'Neil`).
  - Acepta coma o punto decimal en las notas (`3,5` o `3.5`).
- **Tabla moderna**: avatar con iniciales, chips de estado *Aprobado* /
  *Reprobado*, definitiva coloreada, ordenamiento por cualquier columna y
  **búsqueda en vivo** que ignora mayúsculas y tildes.
- **Edición segura**: los estudiantes se identifican por código, no por fila, así
  que editar o eliminar funciona aunque la tabla esté ordenada o filtrada.
- **Persistencia robusta** en texto plano UTF-8:
  - Guardado **atómico** (archivo temporal + reemplazo): un cierre inesperado no
    corrompe los datos.
  - Lectura tolerante: las líneas dañadas se omiten y se informan con su número
    de línea, sin perder el resto.
  - Compatible con los archivos de la versión anterior.
- **Exportación a CSV** lista para Excel (UTF-8 con BOM, separador `;` y
  protección contra inyección de fórmulas).
- **Control de cambios**: indicador de “cambios sin guardar” y confirmación al
  salir o recargar.
- **Atajos de teclado**: `Ctrl+S` guardar · `Ctrl+N` nuevo · `Ctrl+F` buscar ·
  `Ctrl+Shift+E` exportar · `Enter` enviar formulario · `Esc` limpiar · `Supr`
  eliminar.
- **Suite de 37 pruebas** propia (sin librerías externas) y **JavaDoc** completo
  en español.

---

## 🎯 Objetivos de aprendizaje

El proyecto muestra cómo separar la interfaz gráfica, la validación de notas y
la persistencia en archivo de texto en capas independientes. Para explorarlo:
ejecuta la aplicación, registra estudiantes con notas válidas e inválidas y
revisa cómo cambian la definitiva, el estado y el promedio del curso.

---

## 🧱 Arquitectura

```
┌──────────────────────────── vista ─────────────────────────────┐
│ VentanaPrincipal · PanelFormulario · TablaEstudiantes          │
│ componentes/ (Tema, BotonModerno, CampoTexto, TarjetaIndicador)│
└───────────────┬────────────────────────────────────────────────┘
                │ acciones del usuario        ▲ notificación de cambios
                ▼                             │
┌──────────────────────────── controlador ───────────────────────┐
│ ControladorNotas  (único punto de entrada para modificar datos)│
└──────┬─────────────────────┬──────────────────────┬────────────┘
       ▼                     ▼                      ▼
┌── servicio ─────────┐ ┌── persistencia ───────────────────────┐
│ ValidadorEstudiante │ │ RepositorioEstudiantes (interfaz)     │
│ CalculadoraNotas    │ │  └─ RepositorioArchivoTexto           │
│ RegistroEstudiantes │ │ ExportadorCsv                         │
└─────────┬───────────┘ └───────────────┬───────────────────────┘
          ▼                             ▼
┌── modelo ─────────────────────────┐   ~/NotasApp_data/notasapp.txt
│ Estudiante · EstadoAcademico      │
│ ResumenCurso · ValidacionException│
└───────────────────────────────────┘
```

Decisiones de diseño:

- **Dependencias hacia adentro**: la vista conoce al controlador; el modelo no
  conoce a nadie. Las reglas de negocio no dependen de Swing.
- **Inyección por constructor**: `principal.NotasApp` crea y conecta todas las
  piezas. Por eso el controlador se prueba con un repositorio en memoria.
- **Entidad inmutable**: `Estudiante` no tiene *setters* y la definitiva se
  calcula siempre a partir de las notas, nunca queda desactualizada.
- **Aritmética decimal exacta**: la definitiva se calcula con `BigDecimal` y se
  redondea a dos decimales (HALF_UP), así `3.975` da `3.98` y no `3.97`.

### Estructura del proyecto

```
notes-app/
├── src/
│   ├── modelo/          # Entidades: Estudiante, EstadoAcademico, ResumenCurso, Campo, ValidacionException
│   ├── servicio/        # Reglas de negocio: CalculadoraNotas, ValidadorEstudiante, RegistroEstudiantes
│   ├── persistencia/    # RepositorioEstudiantes, RepositorioArchivoTexto, ExportadorCsv, ResultadoCarga
│   ├── controlador/     # ControladorNotas y DatosFormulario
│   ├── vista/           # VentanaPrincipal, PanelFormulario, icono de la aplicación
│   │   ├── tabla/       # Modelo y renderizadores de la tabla de estudiantes
│   │   └── componentes/ # Sistema de diseño: Tema, botones, campos, tarjetas, iconos vectoriales...
│   ├── util/            # Formato de notas y normalización de texto
│   └── principal/       # Punto de entrada: NotasApp
├── test/prueba/         # Pruebas unitarias y de integración (EjecutarPruebas)
├── docs/                # Captura y JavaDoc generado (docs/javadoc/index.html)
├── dist/                # JAR ejecutable + lanzador .bat
├── construir.ps1        # Compila, prueba, empaqueta y genera JavaDoc
└── README.md
```

---

## 🚀 Ejecución rápida (JAR)

Requiere **Java 17 o superior**.

1. Descarga la carpeta [`dist/`](dist/) (contiene `NotasApp.jar` y `NotasApp.bat`).
2. Ejecuta:
   - **Windows:** doble clic en `NotasApp.bat`, o
   - **Consola:**
     ```bash
     java -jar NotasApp.jar
     ```

Los datos se guardan en `~/NotasApp_data/notasapp.txt` (en Windows,
`C:\Users\<usuario>\NotasApp_data\notasapp.txt`). Para usar otro archivo, por
ejemplo uno por curso:

```bash
java -Dnotasapp.datos="C:\cursos\poo-2026.txt" -jar NotasApp.jar
```

---

## 🛠️ Compilar desde el código

### Con el script (Windows / PowerShell)

```powershell
.\construir.ps1              # compila, ejecuta las pruebas y genera dist/NotasApp.jar
.\construir.ps1 -JavaDoc     # además genera docs/javadoc
.\construir.ps1 -SinPruebas  # solo compila y empaqueta
```

### Manualmente

```bash
# 1. Compilar
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
#  En PowerShell:
#  javac -encoding UTF-8 -d build\classes (Get-ChildItem -Recurse -Filter *.java -Path src).FullName

# 2. Ejecutar
java -cp build/classes principal.NotasApp

# 3. Generar el JAR
jar --create --file dist/NotasApp.jar --main-class principal.NotasApp -C build/classes .
```

### Generar el JavaDoc

```bash
javadoc -encoding UTF-8 -charset UTF-8 -private -d docs/javadoc $(find src -name "*.java")
```

---

## 📐 Reglas de negocio

| Regla              | Detalle                                                                 |
|--------------------|-------------------------------------------------------------------------|
| Definitiva         | `0.35 × Parcial 1 + 0.35 × Parcial 2 + 0.30 × Final`, redondeada a 2 decimales |
| Escala             | Notas entre `0.0` y `5.0`                                               |
| Aprobación         | Definitiva `≥ 3.0`                                                      |
| Código             | Obligatorio, único (sin distinguir mayúsculas), hasta 20 caracteres: letras sin tilde, números y guiones |
| Nombre y apellido  | Obligatorios, hasta 40 caracteres, solo letras (con tildes y ñ), espacios, `'` y `-` |

### Formato del archivo de datos

Texto plano UTF-8, una línea por estudiante; las líneas que empiezan por `#`
son comentarios:

```
# NotasApp - registro de estudiantes (UTF-8)
# codigo;nombre;apellido;parcial1;parcial2;examenFinal
2025102001;María José;Gómez Muñoz;4.5;4.2;4.8
```

---

## 🧪 Pruebas

La suite está en `test/prueba/` como programas Java estándar, sin librerías
externas. Cubre el cálculo de notas y su redondeo, las validaciones, el registro
en memoria, la persistencia (ida y vuelta, archivos antiguos, líneas dañadas,
BOM, ISO-8859-1, guardado sin temporales) y el controlador con un repositorio
falso que simula fallos de disco.

```bash
javac -encoding UTF-8 -cp build/classes -d build/test (Get-ChildItem -Recurse -Filter *.java -Path test).FullName
java -cp "build/classes;build/test" prueba.EjecutarPruebas
```

El programa termina con código `1` si alguna prueba falla.

---

## 📚 Documentación

- **JavaDoc navegable:** [`docs/javadoc/index.html`](docs/javadoc/index.html)
  (se regenera con `.\construir.ps1 -JavaDoc`).

---

## 🧰 Tecnologías

- **Java 17+** (desarrollado y probado con JDK 21)
- **Swing / Java2D** para la interfaz gráfica (iconos vectoriales propios, sin imágenes externas)
- **java.nio.file** para la persistencia
- Sin dependencias externas ni gestor de construcción

---

## 👤 Autor

**Johan Camilo Garavito**
Proyecto desarrollado con fines académicos.
