## Dependencias y tecnologías usadas

El proyecto Android está desarrollado en Java ustilizando Android Studio y Gradle con Kotlin DSL

Las principales dependecias utilizadas son:
- Retrofit 2.11.0, que nos permite realizar peticiones HTTP a la API REST del backend.
- Gson Converter 2.11.0, que permite convertir las respuestas JSON en objetos Java.
- RecyclerView 1.4.0, nos ayuda a mostrar las listas de productos y elementos del carrito.
- osmdroid 6.1.20 que permite integrar mapas de OpenStreetMap en la aplicación.
- AndroidX AppCompat y Activity KTX, proprciona compatibilidad y funcioanelidad adicioneales para las actividades.
- ConstraintLayout nos ayuda a organizar elementos de las interfaces.
- Material Components,que proporciona elementos visuales para la interfaz.

La aplicación usa Java 11, y tiene como verisón mínima Andorid SDK 26 y como versión objetivo Android SDK 37.

## Permisos y actividades

La aplicación declara los siguientes permisos en el `AndoridManifest.xml`: 
- `INTERNET`: para la comunicación con el backend y consultar los servicios de mapas y rutas.
- `ACCESS_FINE_LOCATION`: permite obtener la ubicación precisa del dispositivo.
- `ACCESS_COARSE_LOCATION`: permite obtener una ubicación aproximada.

La aplicación esta formada por las siguientes actividades:
- `MainActivity`: pantalla princiapla con el catálogo de productos.
- `CartActivity`: gestión del carrito de compra.
- `CheckoutActivity`: formulario para finalizar el pedido.
- `MapActivity`: visualización del mapa, ubicación del usuario y almacenes.
- `AdminLoginActivity`: autenticación del administrador
- `AdminProductsActivity`: pantalla para añadir o eliminar productos.

## Conexión con las APIs

La aplicación usa Retrofit2 para realizar peticiones HTTP a los servicios externos.

Se configuran dos direcciones base:
- Backend Spring Boot: `http://192.168.100.140:8080/`: proprocioan los servicios REST para consultar productos y almacenes, gestionar pedidos y prealizar operaciones administrativas. Esta es la url para mi ordenador, para que se pueda ejecutar en otro, debe ponerse la IP del ordenador.
- Servicio OSRM: `http://router.project-osrm.org/`: se utiliza para calcualr las rutas y obtener indicaciones.

La clase `ApiClient`centraliza la configuración de Retrofit y proporciona las siguientes interfaces:
- `ProductApi`: consutla, añade y elimina productos.
- `OrderApi`: gestiona los pedidos.
- `StoreApi`: consultalos almacenes.
- `AdminApi`: comprueba los permisos de administrador.
- `RoutingApi`: solicita el cáculo de rutas mediante OSRM.

## Endpoints de las APIs

La aplicación utiliza los siguientes endpoits REST:

| Método | Endpoint | Funcionalidad | Acceso |
| --- | --- | --- | --- |
| GET | `/api/products` | Obtener todos los productos. | Público |
| POST | `/api/products` | Añadir un producto al catálogo. | Administrador |
| DELETE | `/api/products/{id}` | Eliminar un producto por su ID. | Administrador |
| POST | `/api/orders` | Crear un pedido. | Público |
| GET | `/api/stores` | Obtener los almacenes y sus coordenadas. | Público |
| GET | `/api/admin/check` | Comporabar la autenticación del administrador. | Administrador |

### Servicio externo de rutas

Además, se utiliza el servicio OSRM:
- GET  /route/v1/driving/{coordinates}
- Calcula una ruta en coche entre dos o más coordenadas.
- Parámetros:
  - overview: nivel de detalle de la ruta.
  - geometries: formato de las coordenadas devueltas.
  
### Autenticación

Las operaciones de administración utilizan HTTP Basic mediante la cabecera `Authorization`. El backend permite estas operaciones únicamente al usuairo con rol `ADMIN`.

## Integración con el backend

La aplicación Android se conecta con el backend Spring Boot desarrollado en una práctica 1, mediante una API REST. Para adaptar el backend a las funcionalidades de esta aplicación se realizar las siguientes modificaciones:

- Incorporación de nuevos endpoints REST para consultar los almacenes y gestionar los pedidos.
- Implementación de operaciones para añadir y eliminar porductos desde la aplicación.
- Configuración de la autenticación y autorización mediante Spring Security y HTTP Basic.
- Restricción de las operaciones de administración al usuario con rol `ADMIN`.
- Incorporación de datos iniciales de almacenes con sus respectivas coordenadas geográficas.

El backend debe estar iniciacido y accesible desde el dispositivo Android para que la aplicación pueda utilizar todas sus funcionalidades.

## Instalación y ejecución
### Requisitos

- Android Studio.
- JDK compatible con el proyecto.
- Emulador Android con versión Android 8.0 (API 26) o superior.
- Backend Spring Boot iniciado y accesible desde el emulador.

### Pasos para ejecutar la aplicación

1. Abrir el proyecto Android en Android Studio.
2. Esperar a que Gradle sincronice las dependencias.
3. Comprobar que la dirección `BASE_URL` de `ApiClient.java` apunta al backend Spring Boot.
4. Iniciar el backend Spring Boot en el puerto 8080.
5. Inicar un emulador Android desde Android Studio.
6. Ejecutar la aplicación mediante el botón `Run`.

La aplicación se abrirá mostrando el catálogo de productos.

## Estructura del proyecto

El código fuente de la aplicación se organiza dentro del paquete `es.ugr.dss.dsshop`, dividio en los siguientes paquetes:

- `adapters`: contiene los adaptadores de los RecyclerView para mostrar productos y elementos del carrito.
    - `AdminProductAdapter`
    - `CartAdapter`
    - `ProductAdapter`
- `api`: contiene las interfaces Retrofit para comunicarse con el backend y el servicio de rutas.
    - `ApiClient`: configura las conexiones.
    - `ProductApi`: operaciones sobre productos.
    - `OderApi`: gestión de pedidos.
    - `StoreApi`: consulta de almacenes.
    - `AdminApi`: comprobación de administrador.
    - `RoutingApi`: cálculo de rutas.
    
- `cart`: contiene `CartManager`, encargado de gestionar los productos del carrito.
- `models`: contiene las clases que representan los datos de la aplicación: `Product`, `Order` y `Store`.
- Actividades: gestionan las distintas pantallas:
    - `MainActivity`: catálogo principal.
    - `CartActivity`: carrito.
    - `CheckoutActivity`: finalización de pedidos.
    - `MapActivity`: mapas y almacenes.
    - `AdminLoginActivity`: inicio de sesión del administrador.
    - `AdminProductsActivity`: gestión del catalogo.
    
### Recursos (res)

Los recusos de la aplicación que se han creado estan en `res/layout` y contien los diseños XML de las interfaces:

- `activity_main.xml`: pantalla principal.
- `activity_cart.xml`: pantalla del carrito.
- `activity_checkout.xml`: pantalla de compra.
- `activity_map.xml`: pantalla de mapa.
- `activity_admin_login.xml`: inicio de sesión.
- `activity_admin_products.xml`: administración de productos.
- `item_products.xml`: elemento individual del catálogo.
- `item_admin_product.xml`: elemento individual de la lista de administración.
