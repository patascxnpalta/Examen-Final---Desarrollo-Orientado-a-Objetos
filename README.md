# FotoLumen — Sistema de Registro de Clientes y Reservas Fotográficas

##  1. Descripción general del proyecto
FotoLumen es una aplicación de escritorio desarrollada para gestionar las operaciones de un estudio fotográfico, la cual busca solucionar problemáticas asociadas al registro manual, como la duplicación de códigos, los errores en el cálculo de cobros y las dificultades para organizar y realizar seguimiento de las reservas a través de este sistema con interfaz gráfica y persistencia de datos en MySQL. Reemplazando así las plantillas usadas para registrar clientes y reservas.
La aplicación permite:
- Gestión de clientes: registrar, consultar, editar y eliminar información de los clientes.
- Gestión de reservas: administrar solicitudes vinculadas a un cliente, incluyendo las funciones de registrar, consultar, editar, eliminar, buscar y validar, diferenciando  uno de dos tipos de servicios fotográficos:
  * Retrato: sesiones fotográficas de persona/as.
  * Producto: servicios de fotografía de productos.
- Cálculo automático de costos: determinar el valor total de cada reserva según el tipo de servicio y sus características.
- Seguimiento de reservas: administrar sus estados, permitiendo distinguir entre pendientes, en proceso y finalizadas.
  
El sistema genera automáticamente códigos únicos para identificar los registros:
- Clientes: ENT-0001.
- Reservas: FOT-0001.

## 2. Tecnologías utilizadas
| Tecnología              | Versión           | Uso                                                                   |
|-------------------------|-------------------|-----------------------------------------------------------------------|
| Java (JDK)              | 21                | Lenguaje de programación.                                             |
| JavaFX                  | 21.0.5            | Desarrollo de la interfaz gráfica.                                    |
|FXML       | —| Estructuración de las vistas de la aplicación.                        |
| CSS          | — | Personalización visual de las interfaces y tablas.                    |
| MySQL | 9.7.4     | Gestión y almacenamiento de datos.                                    |
| MySQL Connector/J | 9.5.0 | Conexión entre Java y MySQL mediante JDBC.                            |
| Intellij IDEA| 25.0.3 | Entorno de desarrollo integrado (IDE) utilizado como editor de código. |
| Maven | 3.9.16 | estión de dependencias del proyecto|


