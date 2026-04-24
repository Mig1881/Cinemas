# 🛡️ ApiCinema

**ApiCinema** es una API REST robusta para la gestión de venta de entradas de multicines.
Este proyecto ha sido desarrollado como una actividad de aprendizaje avanzada para el Acceso a Datos,
utilizando tecnologías modernas y siguiendo estándares de seguridad industrial.

🚀 **Tecnologías y Requisitos**

Lenguaje: Java 21  
Framework: Spring Boot 3.x  
Base de Datos: MariaDB 11.3.2  
Contenedores: Docker & Docker Desktop  
Seguridad: JSON Web Token (JWT)  
Pruebas: JUnit (Unitarios) y Newman (Integración)  

---

Para ejecutar este proyecto, **es necesario** disponer de:
* **Docker Desktop** (en Windows) o Docker Engine (en Linux/Mac).
* **Maven** (si se desea ejecutar en modo desarrollo manual).
* **Newman** (si se desea ejecutar la colección de pruebas de integración).

### 🔐 Configuración de Seguridad (.env)
La aplicación utiliza variables de entorno para gestionar credenciales sensibles. Antes de arrancar,
 crea un archivo **`.env`** en la raíz del proyecto basándote en el archivo `.env.example` incluido:

```env
MARIADB_USER=cinemas_user
MARIADB_PASSWORD=cinemas_password
MARIADB_DATABASE=cinemas
MARIADB_ROOT_PASSWORD=rootpassword
JWT_SECRET=TuFirmaSecretaSuperSeguraParaDesarrolloLocal123456789
```
**1. Entorno de Desarrollo** (Manual)
Utiliza este modo si necesitas modificar el código y ver los cambios mediante Hot-Reload.
```env
docker compose -f docker-compose.dev.yaml up -d
```
```env
mvn spring-boot:run
```
Recuerda renombrar en resources aplication-dev.properties. example a application-dev.properties
para asegurar el entorno de desarrollo.

**2. Producción Local** (Docker Completo)
Docker construirá la imagen de la API directamente desde tu código fuente local. Ideal para pruebas de pre-producción.

```env
docker compose up -d --build
```
**3. Producción en AWS** (Despliegue con Imagen Remota)
Diseñado para servidores (EC2). No requiere el código fuente en el servidor, ya que descarga la imagen ya construida desde Docker Hub
realizada desde Github Actions.

Para que el sistema funcione en AWS, se deben seguir estos pasos manuales, ya que no se clona el repositorio.

Antes de levantar los contenedores, es obligatorio definir las variables en la sesión de la máquina EC2.

```env
export MARIADB_USER=tu_usuario
export MARIADB_PASSWORD=tu_password
export MARIADB_DATABASE=cinemas
export MARIADB_ROOT_PASSWORD=root_password
export JWT_SECRET=tu_firma_secreta_pro
```
En la máquina EC2, crear manualmente el archivo docker-compose.aws.yaml que apunta a la imagen de Docker Hub
(mig1881/cinemas-api:latest) y no contiene instrucciones de build.

MariaDB necesita sus tablas para arrancar sin errores. Se debe recrear la estructura de carpetas que espera el contenedor:  

Crear carpeta:  
```env
mkdir init-db
```   
Crear script:
```env
nano init-db/01-init.sql  
```  
Pegar dentro de 01-init.sql el código SQL de creación de tablas (CREATE TABLE...) que esta en el repositorio en la misma dirección.  

Ahora por ultimo:

Descargar lo nuevo: Traemos la última versión que subió el robot github Actions:

```env
sudo -E docker-compose -f docker-compose.aws.yaml pull
```
Levantar/Reiniciar
```env
sudo -E docker-compose -f docker-compose.aws.yaml up -d
```

### 🔒 Seguridad JWT y Postman  
La API está protegida mediante JSON Web Token (JWT). Exceptuando los endpoints de registro y login, todos los demás requieren el token de acceso.

Optimización en Postman (Recomendado)
Para evitar copiar y pegar el token manualmente en cada petición, configura tu colección de Postman de la siguiente manera:  

1. En la petición de Login, ve a la pestaña Tests y añade

```env
const jsonData = pm.response.json();
pm.collectionVariables.set("token", jsonData.token);
```


2. En la configuración de la Colección, ve a la pestaña Authorization, selecciona Bearer Token y escribe {{token}}.

### 🧪 Testing y Calidad
Pruebas Unitarias
Ejecuta la suite de pruebas locales de Spring Boot:
```env
mvn test
```
Pruebas de Integración (Newman)
Para validar el funcionamiento de los endpoints, la seguridad y la persistencia de forma conjunta, utiliza el siguiente
comando con la API ya levantada:

```env
newman run -e local.postman_environment.json cinemas_2ev.postman_collection.json
```
### 🛑 Finalización y Limpieza
Para detener los servicios y limpiar los contenedores:

Desarrollo: docker compose -f docker-compose.dev.yaml down

Producción: docker compose down

