# ActivaFit

ActivaFit es una aplicación de escritorio para la gestión de socios y membresías de un gimnasio. Permite organizar la información de los socios, registrar sus membresías y calcular el costo de los servicios contratados según las características de cada plan.

## Objetivo del proyecto

Centralizar la administración de las membresías del gimnasio mediante una interfaz gráfica que facilite la consulta, el registro y la edición de información. El sistema relaciona cada membresía con su socio y aplica las reglas de cálculo y validación correspondientes.

## Funcionalidades principales

- Registro y edición de membresías asociadas a un socio.
- Consulta de la información de socios y membresías.
- Gestión de distintos tipos de membresía y sus características particulares.
- Cálculo del costo según el plan y la cantidad de meses contratados.
- Aplicación de descuentos de acuerdo con la cantidad de membresías del socio.
- Validación de códigos, nombres, teléfonos y cantidades ingresadas.
- Almacenamiento de la información en una base de datos relacional.

## Tipos de membresía

| Tipo | Descripción |
| --- | --- |
| **Libre** | Considera la jornada elegida y la opción de incluir un casillero. Estas características determinan su valor mensual. |
| **Clases** | Considera la cantidad de clases mensuales y la disciplina seleccionada. La modalidad pilates incorpora un cargo adicional. |
| **Personalizada** | Considera la cantidad de sesiones mensuales y la duración de cada sesión para determinar su costo. |

## Costos y descuentos

El costo base de una membresía se obtiene multiplicando su valor mensual por la cantidad de meses contratados. Cada tipo de membresía calcula su valor mensual a partir de sus propios atributos.

La regla de descuento R4 aplica una rebaja del **10 %** al costo de cada membresía cuando el socio tiene **tres o más membresías asociadas**.

## Información administrada

La información se organiza en tres entidades principales:

- **Socio:** almacena el identificador, el nombre y el teléfono de la persona inscrita.
- **Tipo de membresía:** identifica las categorías Libre, Clases y Personalizada.
- **Membresía:** almacena su código único, socio, tipo, fecha de inicio, duración, estado y atributos específicos del plan.

Un socio puede estar asociado a varias membresías. Cada membresía pertenece a un socio y a un tipo determinado.

## Desarrollo y organización

El proyecto está desarrollado en **Java**, con una interfaz gráfica construida con **JavaFX y FXML**, y utiliza **MySQL** para almacenar los datos. **Maven** organiza las dependencias del proyecto.

La aplicación distribuye sus responsabilidades entre las vistas, los controladores, las reglas de negocio y el acceso a datos. Su modelo utiliza programación orientada a objetos para representar los socios y los distintos tipos de membresía, compartiendo los atributos comunes y definiendo los cálculos propios de cada plan.


## Arquitectura
Vista (FXML) > Controller > Repository > DAO (interfaz) > DAOMySQL > MySQL
## MER
```mermaid
erDiagram
  socio ||--o{ membresia : tiene
  tipo_membresia ||--o{ membresia : clasifica
  socio { int id PK
    string nombre
    string telefono }
  tipo_membresia { int id_tipo PK
    string descripcion UK }
  membresia { int id PK
    int id_tipo FK
    int id_socio FK
    string codigo UK
    date fecha_inicio
    int duracion_meses
    string estado
    string jornada
    int incluye_casillero
    int clases_mensuales
    string disciplina
    int sesiones_mensuales
    int duracion_sesion }
```

## Diagrama de clases
```mermaid
classDiagram
  Beneficios <|.. Membresia
  Membresia <|-- MembresiaLibre
  Membresia <|-- MembresiaClases
  Membresia <|-- MembresiaPersonalizada
  Socio "1" <-- "0..*" Membresia
```
## Cómo ejecutar
1. Instalar y encender MySQL 8.
2. Ejecutar `sql/activafit.sql` en MySQL Workbench.
3. Escribir el usuario y la clave de MySQL en `src/main/resources/db.properties`.
4. Abrir la carpeta con `pom.xml` en IntelliJ, con JDK 17 o superior, y esperar a Maven.
5. Ejecutar la clase `cl.activafit.Main`.

## Validaciones
| Dato rechazado | Dónde se comprueba | Mensaje al usuario |
|---|---|---|
| Código distinto de GYM-0000 | `Validador.codigo` | El código debe tener el formato GYM-0001. |
| Código repetido | `MembresiaRepository.registrar` | Ya existe una membresía con ese código. |
| Duración fuera de 1 a 12 | `Validador.entero` | La duración debe estar entre 1 y 12 meses. |
| Sesiones o clases no numéricas | `Validador.entero` | Ingresa una cantidad entera entre 1 y 12 (o 20 en clases). |
| Teléfono sin 9 dígitos | `Validador.telefono` | El teléfono debe contener exactamente 9 dígitos. |
| Nombre de menos de 3 letras | `Validador.nombre` | El nombre debe tener entre 3 y 80 caracteres. |
| Editar sin seleccionar fila | `MembresiaController.editar` | Selecciona una membresía antes de editar. |
| Borrar socio con membresías | `SocioRepository.eliminar` | El socio tiene membresías. Elimínalas primero. |
