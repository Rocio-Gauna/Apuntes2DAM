# Guía: buscar contactos de Kebab Shop y encontrar/escribir un xpath en Odoo 18

Esta guía tiene dos partes:

1. **Cómo buscar un contacto** y ver lo que tu módulo le añade (la pestaña *Kebab Shop* con sus encargos), tanto desde la interfaz como desde código.
2. **Cómo encontrar el xpath** que te piden, **en qué archivo escribirlo** y **qué línea cambiar** según la petición.

> **Nota sobre nombres.** Los textos de menús varían según el idioma de tu Odoo. Pongo el nombre en español y, entre paréntesis, el inglés cuando puede haber duda. Si algún nombre de página interna (`name="..."`) no coincide en tu base, la **sección 8** te enseña a comprobarlo en 2 minutos.

---

## PARTE 1. Buscar un contacto de tu módulo

### 1. Qué añadió tu módulo a los contactos

Tu módulo no crea un modelo de clientes. Reutiliza `res.partner` (Contactos) y le añade:

| Qué | Dónde está en el código | Qué ves en pantalla |
|---|---|---|
| Campo `kebab_order_ids` (One2many a `kebab.order`) | `models/res_partner.py` | Nada por sí solo: es el dato |
| Pestaña **Kebab Shop** con una lista de solo lectura | `views/res_partner_views.xml` | Una pestaña en el formulario del contacto |
| Campo `partner_id` obligatorio en el encargo | `models/kebab_order.py` | El **Cliente** del encargo |

La pestaña solo la ven los usuarios del grupo **Empleado Kebab** (y el Responsable, que lo hereda). Si entras con un usuario sin ese grupo, la pestaña no aparece aunque el contacto tenga encargos.

### 2. Camino A: buscar desde Contactos

1. Abre la aplicación **Contactos** (Contacts) desde el menú de aplicaciones.
2. En la barra de búsqueda escribe el nombre. Por ejemplo, `Cliente de ejemplo`. Es el contacto de los datos demo.
3. Pulsa **Enter**. Odoo ofrece varias opciones de búsqueda en el desplegable: *Buscar Nombre*, *Buscar Correo*, etc. La primera (Nombre) es la predeterminada.
4. Abre el contacto con un clic.
5. Entra en la pestaña **Kebab Shop**. Verás la lista de encargos con **Referencia, Recogida, Estado y Total**.

Detalles que conviene saber:

- La lista es de **solo lectura** (`create="0" edit="0" delete="0"`). No puedes crear ni borrar encargos desde aquí; para eso está el menú **Kebab Shop > Encargos**.
- Si entras como **empleado**, solo verás los encargos que creaste tú. Es la regla de registro `rule_order_employee`. El **responsable** ve todos.
- Los datos demo se crean con el usuario técnico, por lo que un empleado normal **no** los verá. Pruébalos con el responsable.

### 3. Camino B: buscar desde Encargos (al revés)

1. Entra en **Kebab Shop > Encargos**.
2. En la barra de búsqueda escribe el nombre del cliente. Elige la opción **Cliente** (el campo `partner_id` que definiste en la vista de búsqueda).
3. También puedes usar **Agrupar por > Cliente** para ver los encargos agrupados por contacto.
4. Dentro de un encargo, el campo **Cliente** es un enlace: pasa el ratón por encima y pulsa la flecha para abrir la ficha del contacto.

### 4. Camino C: filtros personalizados (sin tocar código)

Sirve para preguntas como «¿qué contactos tienen algún encargo?».

1. En **Contactos**, abre el desplegable de la barra de búsqueda (la flechita a la derecha).
2. Pulsa **Añadir filtro personalizado** (*Add Custom Filter*).
3. Elige el campo **Encargos Kebab Shop** (el `string` de `kebab_order_ids`) y el operador **está definido** (*is set*).
4. Aplica. Verás solo los contactos con encargos.

Con el **modo desarrollador** activado (sección 5) aparece el editor de código del dominio, donde puedes escribirlo a mano:

```python
[("kebab_order_ids", "!=", False)]
```

Más ejemplos que funcionan con tu modelo:

```python
# Contactos con algún encargo pendiente
[("kebab_order_ids.state", "=", "pending")]

# Contactos con encargos de más de 20 €
[("kebab_order_ids.amount_total", ">", 20)]
```

La ruta con punto (`kebab_order_ids.state`) significa «sigue la relación hasta el encargo y mira su estado». Es la misma idea que `product_tmpl_id.kebab_kind` en tu línea de encargo.

### 5. Camino D: buscar desde código (shell de Odoo)

Es útil para comprobar que tu relación funciona sin pelearte con la interfaz. Usa el mismo estilo de comando que en tu README:

```bash
docker compose stop web
docker compose run --rm web odoo shell -d aulatec --no-http
```

Dentro del shell:

```python
# Todos los contactos que tienen encargos
partners = env["res.partner"].search([("kebab_order_ids", "!=", False)])
print(partners.mapped("name"))

# Los encargos de un contacto concreto
partner = env["res.partner"].search([("name", "ilike", "Cliente de ejemplo")], limit=1)
print(partner.kebab_order_ids.mapped("name"))
print(partner.kebab_order_ids.mapped("amount_total"))
```

Después de salir (`exit()` o Ctrl+D), arranca otra vez el servicio con `docker compose start web`.

> En el shell tu usuario es el superusuario, así que **las reglas de registro no se aplican**. Para probar la seguridad usa usuarios reales en el navegador.

### 6. (Opcional) Añadir un filtro «Con encargos» a la búsqueda de Contactos

Si te piden que el buscador de Contactos tenga un filtro propio, ese cambio **sí necesita xpath**. Ve a la Parte 2 para entender cada pieza. El código va en `views/res_partner_views.xml`, **dentro del mismo `<odoo>`**, como un `<record>` nuevo debajo del que ya tienes:

```xml
<record id="view_res_partner_search_kebab" model="ir.ui.view">
    <field name="name">res.partner.search.kebab</field>
    <field name="model">res.partner</field>
    <!-- La vista de búsqueda estándar de Contactos -->
    <field name="inherit_id" ref="base.view_res_partner_filter"/>
    <field name="arch" type="xml">
        <!-- //search = la raíz de la vista; inside = añadir al final -->
        <xpath expr="//search" position="inside">
            <filter name="has_kebab_orders"
                    string="Con encargos Kebab"
                    domain="[('kebab_order_ids', '!=', False)]"/>
        </xpath>
    </field>
</record>
```

Para que aparezca al buscar por texto también:

```xml
<field name="kebab_order_ids" string="Encargo Kebab"/>
```

(va dentro del mismo `<xpath>`, junto al `<filter>`). Así puedes escribir una referencia de encargo y encontrar su contacto.

Tras escribirlo: **actualiza el módulo** (`-u kebab_shop`) y recarga la página.

---

## PARTE 2. Cómo encontrar el xpath que te piden

### 7. Qué es un xpath y por qué lo necesitas

Cuando quieres **cambiar una pantalla que ya existe en Odoo** (el formulario de Contactos, de Productos, de Ventas...), no la copias: la **heredas** y describes solo la diferencia. Esa diferencia se escribe con dos piezas:

- **`expr`**: *dónde* en la vista original (la dirección del nodo).
- **`position`**: *qué haces* con ese nodo (añadir antes, después, dentro, cambiar atributos...).

Si la pantalla **es tuya** (por ejemplo, el formulario de `kebab.order`), **no necesitas xpath**: editas tu propio archivo XML directamente.

| ¿La vista es tuya? | Qué haces |
|---|---|
| Sí (`kebab.order`, `kebab.order.line`) | Editas tu XML directamente |
| No (`res.partner`, `sale.order`, `product.template`) | Heredas con `inherit_id` + `xpath` |

### 8. Método paso a paso para encontrar el xpath

Este es el método **siempre igual**. Sigue los seis pasos en orden.

#### Paso 1. Activa el modo desarrollador

Hay dos formas:

- **Ajustes** (*Settings*) → baja hasta el final → **Activar el modo desarrollador** (*Activate the developer mode*).
- O añade `?debug=1` a la URL del navegador.

Sabrás que está activo porque aparece un **icono de insecto** (🐞) en la barra superior.

#### Paso 2. Averigua qué modelo es la pantalla

Abre la pantalla que quieres cambiar (por ejemplo, un contacto). Pulsa el **icono de insecto 🐞** y mira las opciones. Una opción útil es **Editar vista: Formulario** (*Edit View: Form*). Al abrirla ves el nombre del modelo (`res.partner`) y el nombre de la vista.

También puedes pasar el ratón sobre el **título de cualquier campo**: en modo desarrollador aparece un cuadro con el **nombre técnico** (`Field: phone`) y el modelo.

#### Paso 3. Localiza la vista base y su identificador externo (XML ID)

1. Ve a **Ajustes > Técnico > Interfaz de usuario > Vistas** (*Settings > Technical > User Interface > Views*).
2. Busca por el modelo (`res.partner`) y filtra por tipo **Formulario** (*Form*).
3. Elige la vista **principal** (la que **no** tiene el campo «Vista heredada» rellenado). Para Contactos es `res.partner.form`.
4. Con el insecto 🐞 pulsa **Ver metadatos** (*View Metadata*). Allí aparece el **ID externo** (*XML ID*), por ejemplo `base.view_partner_form`.

Ese ID es el que va en `inherit_id`:

```xml
<field name="inherit_id" ref="base.view_partner_form"/>
```

Tus vistas ya usan ejemplos reales: `product.product_template_only_form_view`, `sale.view_order_form`, `base.view_partner_form`. Siempre tienen la forma **`modulo.id_de_la_vista`**.

#### Paso 4. Lee la arquitectura calculada

En el formulario de esa vista busca la pestaña de **arquitectura calculada** (*Combined Architecture*) en modo desarrollador. Ahí está el XML **final**, con todas las extensiones ya aplicadas, incluida la tuya.

Úsala para:

- Hacer **Ctrl+F** buscando el campo o la pestaña que te piden.
- Ver **dentro de qué etiquetas** está (`group`, `page`, `div`, etc.). Eso decide el xpath.
- Comprobar, después de actualizar tu módulo, que tu cambio **aparece** donde esperabas.

Si no encuentras la pestaña, usa la que se llama **Arquitectura** (*Architecture*). La calculada es la que ya incluye las herencias de todos los módulos.

#### Paso 5. Elige el ancla (el nodo al que te agarras)

Regla de oro: **ancla siempre a algo que tenga `name`**. Es lo más estable entre versiones.

Mira en la arquitectura calculada y elige el elemento cercano a donde quieres actuar:

| Si quieres tocar... | Busca un nodo con... |
|---|---|
| Un campo | `<field name="partner_id" .../>` |
| Una pestaña | `<page name="..." string="..."/>` |
| Un botón | `<button name="action_confirm" .../>` |
| Un bloque | `<group name="...">` o `<div name="...">` |

Para ver los `name` reales **sin leer XML**, también puedes usar el navegador: clic derecho sobre el elemento → **Inspeccionar**. Los campos aparecen con un atributo `name="nombre_tecnico"` y las pestañas también llevan su `name`.

#### Paso 6. Escribe el xpath

Estos son los patrones de `expr` que necesitarás casi siempre:

| Quieres localizar... | Escribes |
|---|---|
| Un campo por nombre | `//field[@name='partner_id']` |
| Una pestaña por nombre | `//page[@name='internal_notes']` |
| Un botón por nombre | `//button[@name='action_confirm']` |
| El notebook directo del sheet | `//sheet/notebook` |
| Un campo **dentro de** el sheet, a cualquier profundidad | `//sheet//field[@name='partner_id']` |
| Un grupo por nombre | `//group[@name='...']` |
| La cabecera | `//header` |
| La raíz de una vista de búsqueda | `//search` |
| El primero de varios iguales | `(//field[@name='x'])[1]` |

Diferencias que debes tener claras:

- `//` busca **a cualquier profundidad**.
- `/` baja **un solo nivel** (hijo directo).
- `[@name='x']` filtra por el atributo `name`.

Y las posiciones:

| `position` | Resultado |
|---|---|
| `after` | Justo **detrás** del nodo |
| `before` | Justo **delante** del nodo |
| `inside` | Dentro del nodo, **al final** |
| `replace` | **Sustituye** el nodo (cuidado: rompe otras extensiones que dependan de él) |
| `attributes` | Cambia atributos del nodo (no su contenido) |

**Atajo equivalente.** Si el nodo es un campo, puedes escribirlo sin `xpath`:

```xml
<field name="partner_id" position="after">
    <field name="kebab_order_id"/>
</field>
```

Es exactamente lo mismo que `<xpath expr="//field[@name='partner_id']" position="after">`.

---

### 9. Dónde escribirlo y qué cambia, según el modelo

El xpath se escribe **siempre** en el archivo de vistas del **modelo que estás modificando**, dentro de un `<record model="ir.ui.view">` con `inherit_id`.

| Quieres cambiar la pantalla de... | Archivo donde lo escribes | `model` | `inherit_id` |
|---|---|---|---|
| Contactos | `views/res_partner_views.xml` | `res.partner` | `base.view_partner_form` |
| Buscador de Contactos | `views/res_partner_views.xml` | `res.partner` | `base.view_res_partner_filter` |
| Presupuestos | `views/sale_order_views.xml` | `sale.order` | `sale.view_order_form` |
| Productos | `views/product_template_views.xml` | `product.template` | `product.product_template_only_form_view` |
| Encargos (tuyo) | `views/kebab_order_views.xml` | `kebab.order` | **no hay herencia**, editas directo |

**Estructura fija** de cualquier herencia (esto no cambia nunca):

```xml
<record id="ID_UNICO_DE_TU_VISTA" model="ir.ui.view">
    <field name="name">nombre.descriptivo</field>
    <field name="model">MODELO</field>
    <field name="inherit_id" ref="MODULO.VISTA_BASE"/>
    <field name="arch" type="xml">

        <xpath expr="EXPRESION" position="POSICION">
            <!-- lo que añades o cambias -->
        </xpath>

    </field>
</record>
```

**Lo único que cambias** según la petición son cuatro cosas:

1. `id` y `name`: **tienen que ser únicos** (no reutilices el de otra vista).
2. `inherit_id`: la vista base (paso 3).
3. `expr` y `position`: el ancla y qué haces (pasos 5 y 6).
4. El contenido de dentro.

Si el campo que muestras es **nuevo** (no existe en el modelo), antes hay que definirlo en el archivo Python del modelo (por ejemplo `models/res_partner.py`). El XML solo **muestra** campos que ya existen; si no, verás «el campo no existe».

---

### 10. Ejemplos de peticiones, resueltos

Cada ejemplo indica **qué te piden**, **qué archivos tocas** y **el código**.

#### Ejemplo 1. «Muestra el estado del encargo en el listado del contacto»

Es la lista que **tú** escribiste. **No hay xpath**: editas tu propia vista.

**Archivo:** `views/res_partner_views.xml`. Ya tienes `<field name="state"/>` en la lista. Si te piden **añadir** otra columna, añades una línea:

```xml
<field name="kebab_order_ids" readonly="1">
    <list create="0" edit="0" delete="0">
        <field name="name"/>
        <field name="pickup_at"/>
        <field name="state"/>
        <field name="amount_total"/>
        <!-- NUEVA columna: solo escribes el campo, si existe en kebab.order -->
        <field name="notes"/>
    </list>
</field>
```

#### Ejemplo 2. «Muestra en el presupuesto de qué encargo viene, pero encima del cliente»

Cambia solo la posición del `xpath` que ya tienes en `views/sale_order_views.xml`:

```xml
<!-- Antes: position="after" (aparece DETRÁS del cliente) -->
<xpath expr="//sheet//field[@name='partner_id']" position="after">

<!-- Ahora: position="before" (aparece DELANTE del cliente) -->
<xpath expr="//sheet//field[@name='partner_id']" position="before">
```

Se cambia una palabra: `after` por `before`. El resto, igual.

#### Ejemplo 3. «Que el campo Cliente del presupuesto se llame Comensal»

Es cambiar un **atributo**, así que `position="attributes"`:

**Archivo:** `views/sale_order_views.xml`, dentro del mismo `<field name="arch">`:

```xml
<xpath expr="//sheet//field[@name='partner_id']" position="attributes">
    <attribute name="string">Comensal</attribute>
</xpath>
```

Con `attributes` **no** pones campos dentro, solo etiquetas `<attribute name="...">`.

#### Ejemplo 4. «Que el campo del encargo en el presupuesto solo lo vea el responsable»

Ya lo tienes con `groups`. Cambias el grupo en `views/sale_order_views.xml`:

```xml
<field name="kebab_order_id" readonly="1" invisible="not kebab_order_id"
       groups="kebab_shop.group_kebab_manager"/>
```

Antes era `group_kebab_employee`. Recuerda que `groups` en una vista **oculta**, no es seguridad real.

#### Ejemplo 5. «Añade una pestaña nueva en el formulario del producto»

**Archivo:** `views/product_template_views.xml`. Ya tienes una pestaña añadida con `//sheet/notebook` + `inside`. Para añadir **otra** pestaña, la pones **en el mismo `xpath`**, debajo de la que ya existe:

```xml
<xpath expr="//sheet/notebook" position="inside">
    <page string="Kebab Shop" name="kebab_shop">
        <!-- ... la que ya tienes ... -->
    </page>
    <!-- Nueva pestaña: el name tiene que ser distinto -->
    <page string="Alérgenos" name="kebab_allergens">
        <group>
            <field name="kebab_allergens"/>
        </group>
    </page>
</xpath>
```

Para que funcione, antes defines el campo en `models/product_template.py`:

```python
kebab_allergens = fields.Char(string="Alérgenos")
```

#### Ejemplo 6. «Pon un botón nuevo en la cabecera del presupuesto»

**Archivos:** el método en Python y el botón en `views/sale_order_views.xml`.

```xml
<xpath expr="//header" position="inside">
    <button name="action_kebab_demo" type="object" string="Acción Kebab"/>
</xpath>
```

Y el método en `models/sale_order.py`, dentro de la clase `SaleOrder`, con 4 espacios:

```python
    def action_kebab_demo(self):
        for order in self:
            # tu lógica aquí
            pass
```

---

### 11. Tabla rápida: «Si me piden..., ¿qué toco?»

| Te piden... | Python | XML | Seguridad |
|---|---|---|---|
| Mostrar un campo **que ya existe** en otra pantalla | No | Sí (xpath) | No |
| Mostrar un campo **nuevo** | Sí (definirlo) | Sí (xpath) | No |
| Cambiar la etiqueta de un campo | No | Sí (`attributes`) | No |
| Ocultar algo a un perfil | No | `groups=` | Opcional |
| Impedir que un perfil vea o toque registros | No | No | **Sí** (ACL / regla) |
| Un botón nuevo | Sí (método) | Sí (xpath + `<button>`) | No |
| Una columna nueva en **tu** lista | No | Sí (sin xpath) | No |
| Un filtro nuevo en una búsqueda | No | Sí (xpath en `//search`) | No |

---

### 12. Errores de xpath y cómo resolverlos

| Mensaje o síntoma | Causa | Solución |
|---|---|---|
| `Element '<xpath expr="...">' cannot be located in parent view` | El `expr` no encuentra ese nodo en la vista base | Revisa en la **arquitectura calculada** que el nodo existe y que escribiste bien el `name`. Comprueba si es `//` o `/` |
| `External ID not found: modulo.vista` | `inherit_id` mal escrito o el módulo no está en `depends` | Corrige el ID. Comprueba `depends` en el manifiesto |
| `Field "x" does not exist` | Usas un campo en la vista que no está en el modelo | Defínelo en el `.py`, impórtalo y actualiza |
| Tu cambio no se ve | No actualizaste el módulo, o el archivo no está en `data` del manifiesto | `-u kebab_shop`, y revisa `__manifest__.py` |
| Se aplica en otro sitio distinto | El `expr` coincide con **varios** nodos | Sé más específico: añade `[@name='...']` o usa `(…)[1]` |
| `Invalid view ... attrs` / `tree` | Sintaxis de Odoo antiguo | Odoo 18: `<list>` y expresiones Python en `invisible`, `readonly`, `required` |
| Rompe otra extensión | Usaste `replace` sobre un nodo que otros usan | Prefiere `after`, `before`, `inside` o `attributes` |
| `Duplicate xml id` o sobrescribe una vista | Reutilizaste un `id` | Cada `<record id="...">` debe ser único en el módulo |

**Orden de depuración que funciona casi siempre:**

1. Lee la **última línea** del log: suele decir el nodo exacto que falla.
2. Abre la **vista base** en modo desarrollador y busca ese nodo.
3. Corrige el `expr`.
4. Actualiza el módulo (`-u`) y recarga el navegador con Ctrl+F5.

---

### 13. Plantilla para cualquier petición

Cuando te pidan un cambio visual, responde por escrito estas preguntas **antes** de tocar nada:

1. **¿Qué pantalla?** (modelo y tipo de vista: formulario, lista, búsqueda)
2. **¿Es mía o de Odoo?** (si es mía, sin xpath)
3. **¿Qué XML ID tiene la vista base?** (paso 3)
4. **¿Qué campo o pestaña la rodea?** (ancla con `name`)
5. **¿Antes, después, dentro, o cambio un atributo?** (posición)
6. **¿El campo ya existe en el modelo?** (si no, primero Python)
7. **¿Para quién?** (`groups` si solo para un perfil)
8. **¿En qué archivo lo escribo?** (tabla del apartado 9)

Y después:

```
escribir -> actualizar módulo (-u) -> recargar -> mirar log -> mirar arquitectura calculada
```

---

### 14. Ejercicios para practicar

Hazlos tú y compáralos con lo que ves en pantalla:

1. En el buscador de **Contactos**, añade el filtro «Con encargos Kebab» (apartado 6) y comprueba que lista solo a *Cliente de ejemplo Kebab*.
2. En el formulario de **presupuesto**, mueve el campo *Encargo Kebab Shop* para que quede **antes** del cliente.
3. Añade a `kebab.order` un campo `Char` llamado `pickup_place`, y muéstralo en el formulario del encargo **sin xpath**, junto a la fecha de recogida.
4. En el formulario de **producto**, añade un campo `kebab_calories` (Integer) en la pestaña Kebab Shop, visible solo si el tipo es Plato.
5. Con el **modo desarrollador**, localiza el XML ID de la vista de lista de **Presupuestos** (`sale.order`, tipo lista) y apúntalo.

plantilla para el xpath
Cuando termines, pásame lo que escribiste y lo reviso contigo.
<record id="nombre_vista_personalizada" model="ir.ui.view">
    <field name="name">nombre.vista.personalizada</field>
    <field name="model">modelo.odoo</field>
    <field name="inherit_id" ref="modulo.vista_original"/>
    <field name="arch" type="xml">

        <xpath expr="//elemento[@name='campo']" position="after">

            <!-- Aquí colocamos los campos que queremos añadir -->
            <field name="nombre_del_campo"/>

        </xpath>

    </field>
</record>