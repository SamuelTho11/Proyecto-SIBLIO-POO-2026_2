Proyecto SIBLIO (POO 2026-2)

Sistema de gestión para una biblioteca hecho en Java con Programación Orientada a Objetos (manejo de libros, revistas, ejemplares, usuarios, bibliotecarios, reservas, préstamos, multas, persistencia en CSV/JSON y concurrencia).

Cómo ejecutar el proyecto

1. Clonar o descargar este repositorio y abrir la carpeta SIBLIO como proyecto Maven en NetBeans (Java 17 o superior).
2. Ejecutar el archivo principal SIBLIO.java (Run Project o Run File).
3. Al iniciar, el sistema carga automáticamente los datos guardados en la carpeta datos/ (materiales.csv, ejemplares.csv y personas.json). Si no existen todavía, crea unos datos iniciales de ejemplo.
4. En la consola aparecerá el menú interactivo:
   - Opción 1: Ver catálogo de materiales.
   - Opción 2: Ver directorio de personas.
   - Opción 3: Registrar un nuevo libro con su primer ejemplar.
   - Opción 4: Registrar un nuevo usuario.
   - Opción 5: Solicitar un préstamo.
   - Opción 6: Ejecutar las pruebas completas del sistema (polimorfismo, interfaces, excepciones y concurrencia).
   - Opción 0: Guardar los cambios en CSV y JSON y salir.

Concurrencia

Qué proceso escogimos
Escogimos las operaciones críticas sobre recursos compartidos: el registro de préstamos sobre un mismo ejemplar (Bibliotecario.registrarPrestamo), las devoluciones sobre un mismo préstamo (Bibliotecario.registrarDevolucion) y las reservas sobre un mismo material (Usuario.reservarMaterial). Si varios hilos entran al tiempo sin control, se podrían aprobar dos préstamos sobre un mismo ejemplar físico o duplicar devoluciones.

Qué usamos
Usamos ExecutorService con un pool fijo de 3 hilos (Executors.newFixedThreadPool(3)). Lo escogimos en lugar de crear Thread manualmente porque reutiliza los hilos y no rompe la herencia de Usuario y Bibliotecario (que heredan de Persona).

Para proteger las secciones críticas usamos synchronized sobre el recurso compartido correspondiente (el Ejemplar, el Prestamo o el Material), de modo que solo pase un hilo a la vez y los demás reciban su respectiva excepción controlada.

Cómo probarlo
Al ejecutar SIBLIO.java y elegir la opción 6 del menú, se corren las 3 pruebas con ExecutorService (préstamos, devoluciones y reservas en paralelo) mostrando en consola el nombre de cada hilo y el resultado de cada intento.
