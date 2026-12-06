# Sistema de Gestión de una Fundación

Aplicación de escritorio en **Java Swing** para administrar los **Empleados, Colaboradores y Beneficiarios** de una fundación. Los datos se guardan en **MySQL** mediante **JDBC**, el código está organizado con **MVC + DAO** y el acceso está protegido con inicio de sesión.

Proyecto del semestre de Programación Orientada a Objetos (POO).

## Integrantes

- Jefferson Hernandez
- María Alejandra Gómez Archila

## Documentación

**[Descargar el informe final (Word)](https://github.com/a-ga19/POO_HERNANDEZJEFFERSON_GOMEZMARIA_E192/raw/main/docs/Informe_Final_Fundacion.docx)**

Explica cada parte del sistema: arquitectura, base de datos, conexión JDBC, DAO, controlador, pantallas, pruebas y glosario, con capturas de pantalla.

## Funcionalidades

- Inicio de sesión (la contraseña se guarda como hash SHA-256) y cierre de sesión.
- CRUD completo (crear, buscar, ver, actualizar y eliminar) para Empleados, Colaboradores y Beneficiarios.
- Pantalla de inicio con el total de personas registradas, leído de MySQL.
- Tarjeta de cada persona con su mensaje `presentarse()` (polimorfismo).
- Validaciones en el controlador y restricciones `CHECK` en la base de datos.

## Reglas de negocio

| Tipo | Regla |
|---|---|
| Empleado | Horario solo "8-5 pm" o "2-11 pm". Mayor de 18 años. Salario mayor que cero. |
| Colaborador | Máximo 25 horas al mes. Bonificación = horas × 55.000 COP. Mayor de 18 años. |
| Beneficiario | Máximo 5 ayudas al mes. |
| Todos | Documento único de 5 a 20 dígitos. Una persona tiene un solo tipo. |

## Arquitectura

```
Vista (Swing)  →  Controlador  →  DAO  →  ConexionBD (JDBC)  →  MySQL
```

| Paquete | Contenido |
|---|---|
| `modelo` | Persona (abstracta), Empleado, Colaborador, Beneficiario, Usuario |
| `vista` | Login, ventana principal y paneles Swing |
| `controlador` | Funciones (contrato), Controlador (reglas y validaciones), ErrorDeDatos |
| `dao` | ConexionBD y un DAO por entidad (todo el SQL está aquí) |

## Base de datos

Base `fundacion` con 5 tablas: `persona`, `empleado`, `colaborador`, `beneficiario` y `usuario`. La herencia se modela con una tabla para los datos comunes (`persona`) y una tabla por tipo, unidas por el documento (relación 1 a 1, `ON DELETE CASCADE`).

- Script completo: [`sql/fundacion.sql`](sql/fundacion.sql)
- Solo la tabla de usuarios: [`sql/usuario.sql`](sql/usuario.sql)
- Diagrama (formato DBML para dbdiagram.io): [`sql/fundacion.dbml`](sql/fundacion.dbml)

## Cómo ejecutarlo

**Requisitos:** JDK 21, NetBeans, MySQL Server 8.0.16 o superior y MySQL Workbench.

1. En MySQL Workbench, abre y ejecuta completo `sql/fundacion.sql`.
2. En NetBeans, File > Open Project y elige esta carpeta. El conector `lib/mysql-connector-j.jar` ya está incluido.
3. Revisa en `src/dao/ConexionBD.java` que el usuario y la clave de MySQL sean los de tu equipo (por defecto `root` / `root`, en `localhost:3306`).
4. Ejecuta el proyecto (F6).
5. Inicia sesión con usuario **admin** y contraseña **admin123**.

Más detalles y solución de problemas en [`LEEME.txt`](LEEME.txt).

## Estructura del repositorio

```
├── src/         código fuente (modelo, vista, controlador, dao)
├── sql/         script de la base de datos y diagrama
├── lib/         conector JDBC de MySQL
├── docs/        informe final
├── LEEME.txt    pasos rápidos para ejecutar
└── README.md
```
