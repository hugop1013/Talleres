# Taller 6 – GUIs con Swing y Java2D (Diario de restaurantes)

## Contenido
- `src/` – código fuente (paquetes `mundo` e `interfaz`)
- `imagenes/` – mapa y estrellas (se cargan con rutas relativas)
- `diagrama_clases.png` – diagrama de clases de la aplicación completa

## Cómo ejecutar
**Eclipse:** `File > Import > General > Existing Projects into Workspace`, seleccionar esta carpeta, y ejecutar
`uniandes.dpoo.swing.interfaz.principal.VentanaPrincipal` (clic derecho > Run As > Java Application).
La carpeta de trabajo debe ser la raíz del proyecto, para que se encuentre `./imagenes`.

**Terminal** (desde esta carpeta):
```
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin uniandes.dpoo.swing.interfaz.principal.VentanaPrincipal
```

## Uso
- Seleccionar un restaurante en la lista muestra su nombre, calificación y si fue visitado.
- **Nuevo**: clic en el mapa para ubicar el restaurante, llenar nombre/calificación/visitado y pulsar *Crear restaurante*.
- **Ver todos**: mapa con todos los restaurantes; los radio buttons filtran entre *Todos* y *Visitados*.
