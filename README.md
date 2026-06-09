# 🎓 SaberPro UTS — Sistema de Gestión Académica

Sistema web para la gestión y seguimiento de resultados de los exámenes **Saber Pro** en las
Unidades Tecnológicas de Santander (UTS), desarrollado con **Java + Spring Boot + MySQL + Thymeleaf**.

---

## 🏗️ Stack Tecnológico

| Tecnología         | Versión  | Uso                          |
|--------------------|----------|------------------------------|
| Java               | 17       | Lenguaje principal           |
| Spring Boot        | 3.2.5    | Framework web + REST         |
| Spring Security    | 6        | Autenticación y autorización |
| Spring Data JPA    | 3.2.5    | ORM / persistencia           |
| MySQL              | 8+       | Base de datos                |
| Thymeleaf          | 3.x      | Motor de plantillas HTML     |
| Apache POI         | 5.2.5    | Importación de Excel         |
| Lombok             | latest   | Reducción de boilerplate     |
| Docker             | —        | Contenedorización            |

---

## 👥 Roles del Sistema

| Rol            | Correo                          | Contraseña  |
|----------------|---------------------------------|-------------|
| Administrador  | admin@saberpro.edu.co           | admin123    |
| Coordinador    | coordinador@saberpro.edu.co     | admin123    |
| Estudiante     | estudiante1@saberpro.edu.co     | 1098765432  |

---

## 🚀 Cómo ejecutar el proyecto

### Requisitos previos
- Java 17+
- Maven 3.8+
- MySQL 8+ corriendo en `localhost:3306`

### 1. Clonar o descomprimir el proyecto

```bash
unzip saberpro.zip
cd saberpro
```

### 2. Crear la base de datos

```sql
CREATE DATABASE saberpro_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Configurar credenciales en `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/saberpro_db?...
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_PASSWORD
```

### 4. Compilar y ejecutar

```bash
mvn clean spring-boot:run
```

### 5. Abrir en el navegador

```
http://localhost:8080
```

Las tablas se crean **automáticamente** con Hibernate (`ddl-auto=update`).
El usuario Admin, Coordinador y Estudiante de prueba se crean automáticamente al arrancar.

---

## 🐳 Ejecutar con Docker

```bash
# Construir imagen
mvn clean package -DskipTests
docker build -t saberpro-uts .

# Correr con Docker Compose (MySQL + App)
docker-compose up
```

### Dockerfile

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/saberpro-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### docker-compose.yml

```yaml
version: '3.8'
services:
  db:
    image: mysql:8
    environment:
      MYSQL_DATABASE: saberpro_db
      MYSQL_ROOT_PASSWORD: root
    ports: ["3306:3306"]
  app:
    build: .
    ports: ["8080:8080"]
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/saberpro_db?...
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: root
    depends_on: [db]
```

---

## 📋 Funcionalidades por Rol

### 🔴 Administrador
- ✅ Crear coordinadores con todos sus datos
- ✅ Listar coordinadores (activos e inactivos)
- ✅ Activar / Desactivar coordinadores

### 🟢 Coordinador
- ✅ Dashboard con estadísticas (total, con resultados, sin resultados)
- ✅ CRUD completo de alumnos
- ✅ Importar alumnos masivamente desde Excel (INFORME_SABER_PRO_2026_Parcial.xlsx)
- ✅ Ingresar resultados Saber Pro por estudiante
- ✅ Cálculo automático de beneficios académicos
- ✅ Informe General de Alumnos (imprimible)
- ✅ Informe Detallado por Programa (filtrable, imprimible)
- ✅ Informe de Beneficios (becas y exoneraciones)

### 🔵 Estudiante
- ✅ Portal personalizado con datos académicos
- ✅ Ver datos personales completos
- ✅ Ver último resultado Saber Pro con puntajes por competencia
- ✅ Historial completo de todos sus resultados
- ✅ Ver beneficios académicos obtenidos (beca + nota TG)

---

## 🏆 Lógica de Beneficios Académicos

| Puntaje Global | Nivel    | Beca Derechos de Grado | Nota Trabajo de Grado |
|----------------|----------|------------------------|-----------------------|
| > 241          | Superior | 100%                   | 5.0 / 5.0             |
| 191 – 240      | Nivel 4  | 75%                    | 4.5 / 5.0             |
| 156 – 190      | Nivel 3  | 50%                    | 4.0 / 5.0             |
| 126 – 155      | Nivel 2  | 25%                    | 3.5 / 5.0             |
| 0 – 125        | Nivel 1  | Sin beneficio          | —                     |

**Vigencia:** 1 año a partir de la fecha del examen.

---

## 📊 Datos del Excel incluidos

El archivo `INFORME_SABER_PRO_2026_Parcial.xlsx` contiene 37 estudiantes:
- **35** con resultados válidos (promedio global: **141.5 pts**)
- **2** anulados (HIGUERA, MATIZ)

Para importarlos: ve a **Coordinador → Gestión de Alumnos → Importar Excel**.

---

## 📁 Estructura del Proyecto

```
saberpro/
├── src/main/java/com/uts/saberpro/
│   ├── config/
│   │   ├── SecurityConfig.java      ← Spring Security + roles
│   │   └── DataInitializer.java     ← Datos iniciales automáticos
│   ├── controller/
│   │   ├── LoginController.java
│   │   ├── AdminController.java
│   │   ├── CoordinadorController.java
│   │   └── EstudianteController.java
│   ├── model/
│   │   ├── Usuario.java             ← Entidad base (herencia)
│   │   ├── Coordinador.java
│   │   ├── Estudiante.java
│   │   └── ResultadoSaberPro.java   ← Todos los puntajes + beneficios
│   ├── repository/
│   │   ├── UsuarioRepository.java
│   │   ├── CoordinadorRepository.java
│   │   ├── EstudianteRepository.java
│   │   └── ResultadoSaberProRepository.java
│   └── service/
│       ├── BeneficioService.java    ← Cálculo automático de beneficios
│       ├── CoordinadorService.java
│       ├── EstudianteService.java   ← CRUD + importación Excel
│       └── UsuarioDetailsService.java ← Spring Security
├── src/main/resources/
│   ├── templates/
│   │   ├── login.html
│   │   ├── admin/dashboard.html
│   │   ├── coordinador/
│   │   │   ├── dashboard.html
│   │   │   ├── alumnos.html
│   │   │   ├── editar-alumno.html
│   │   │   ├── calificar.html
│   │   │   ├── informe-general.html
│   │   │   ├── informe-detallado.html
│   │   │   └── informe-beneficios.html
│   │   └── estudiante/
│   │       ├── dashboard.html
│   │       ├── datos.html
│   │       ├── ultimo-resultado.html
│   │       ├── todos-resultados.html
│   │       └── beneficios.html
│   ├── static/css/style.css
│   └── application.properties
└── pom.xml
```

---

## 🎓 UTS — Parcial Tercer Corte — Java · Spring Boot · 2026
