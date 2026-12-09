# ET-ElectroTech-POO
Proyecto Java Evaluacion Final Transersal del Grupo 2 de asignatura DuocUC Desarollo Orientado a Objetos

Grupo 2
Integrantes:

 - Miguel Daza
 - Rodrigo Valdes
 - Sebastian Retamal


Descripción del negocio: Tienda de electrónica 'ElectroTech' es una tienda orientada a la comercialización y control de inventario de dispositivos electrónicos. El sistema gestiona el registro de productos (laptops y smartphones), asociándolos a clientes, controlando su estado dentro de la tienda y calculando automáticamente su precio final de venta según sus especificaciones.
---

Elemento principal, sus datos comunes y sus tipos, con los datos propios de cada tipo y su rango o lista de opciones:

Elemento principal (Clase Padre abstracta): **Producto**

Datos comunes:
codigo (`String`, (será el identificador Primary Key))
marca (`String`, obligatorio)
modelo (`String`, obligatorio)
precioBase (`double`)

Tipos (Clases hija):

**Computador**:
memoriaRam (`int`, rango: 4 a 64)
procesador (`String`, lista cerrada: "Intel i5", "Intel i7", "AMD Ryzen 5", "AMD Ryzen 7")

**Monitor**:
Pulgadas (`int`, rango: 19 a 32)
Panel (`String`, lista cerrada: "VA", "IPS","TN")

**Smartphone**:
almacenamiento (`int`, rango: 64 a 1024 GB)
sistemaOperativo (`String`, lista cerrada: "Android", "iOS")

---

Valor calculado y regla de cálculo de cada tipo:

Valor calculado: Precio Final de Venta (calcularPrecioFinal()).

Regla para Laptop: precioBase + $40.000 (si memoriaRam > 16 GB) + $30.000 (si el procesador es "Intel i7" o "AMD Ryzen 7").

Regla para Monitor: precioBase + $10.000 por cada pulgada sobre 19 + $30.000 (si el panel es “IPS’’)

Regla para Smartphone: precioBase + $25.000 (si almacenamiento >= 256 GB) + $15.000 (si el sistema operativo es "iOS")
Comportamiento común y tipos que lo comparten:

---

Interfaz: IDescuentable (método aplicarDescuentoPromocional(`double` porcentaje)).
Contrato común: Implementado por Laptop, Monitor y Smartphone para calcular el valor neto ante campañas o promociones especiales de la tienda.

Entidad relacionada: Cliente

Datos: rut (`String`, RUT válido), nombreCompleto (`String`, no vacío) y Region (`String`). Un cliente puede tener múltiples productos asociados.


Identificador: Codigo (Código de producto / SKU).
Formato: 3 letras mayúsculas seguidas de 3 dígitos numéricos (AAA111).

Ejemplo válido 1: LAP101

Ejemplo válido 2: PHO502

---

Valores del estado, en orden:

Estados en orden definido: En Stock -> Reservado -> Vendido

---

limitaciones: Límite por entidad relacionada (R2): Máximo 3 productos asociados por Cliente

Capacidad máxima por tipo (R3): Máximo 10 Laptops, 15 Smartphones y 30 Monitores no vendidos en inventario.
