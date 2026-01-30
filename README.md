# Inyección de datos CSV a Oracle con Scala (FS2)

## 📚 Descripción del proyecto
Este proyecto implementa un programa en **Scala** que lee información desde un archivo **CSV** y la inyecta en una base de datos **Oracle** utilizando **JDBC**.  
Para el manejo de archivos y efectos se utiliza **Cats Effect** y **FS2**, permitiendo una lectura segura y funcional del archivo CSV.

El objetivo principal es demostrar:
- Lectura de archivos CSV con programación funcional
- Conexión a Oracle mediante JDBC
- Inserción masiva de datos usando batch
- Manejo controlado de efectos con `IO`

---

##  Tecnologías utilizadas
- **Scala 3**
- **Cats Effect**
- **FS2 (File & Text)**
- **Oracle Database XE**
- **JDBC (ojdbc11)**
- **sbt**

---

---
<img width="1800" height="1006" alt="image" src="https://github.com/user-attachments/assets/4a56a3b0-4915-4d91-8bf1-7e88087fe483" />

<img width="1914" height="982" alt="image" src="https://github.com/user-attachments/assets/a37a61dc-3516-4022-ba1f-29267de95148" />


## 🗄️ Creación de la tabla en Oracle
Antes de ejecutar el programa, se debe crear la tabla en Oracle con la siguiente sentencia SQL:

```sql
CREATE TABLE redes_sociales (
  id NUMBER PRIMARY KEY,
  nombre_usuario VARCHAR2(50),
  plataforma VARCHAR2(20),
  seguidores NUMBER,
  siguiendo NUMBER,
  publicaciones NUMBER,
  me_gusta_promedio NUMBER,
  comentarios_promedio NUMBER,
  es_influencer VARCHAR2(10),
  fecha_registro DATE
);
