# Kebab Shop — módulo base

Addon inicial para Odoo 18 Community. Los archivos están creados y los imports conectados. No contiene modelos, campos, vistas, permisos ni datos resueltos.

Copia la carpeta `kebab_shop` directamente en `addons/`. Instala el módulo desde Aplicaciones o actualízalo si ya está instalado. No aparecerá un menú propio hasta que desarrolles las vistas y acciones.

Al completar cada archivo, incorpora su ruta en `data` o `demo` del manifiesto según corresponda. Carga los grupos y ACL antes de las vistas; define las acciones antes de los menús que las referencian. Los XML están vacíos y el CSV contiene solo la cabecera.

Para actualizar el módulo en el entorno Docker del aula (servicio `web`, base `aulatec`):

```bash
bash actualizar_pokestore.sh aulatec kebab_shop
```

Si no dispones de ese script, para el servicio y actualiza con:

```bash
docker compose stop web
docker compose run --rm web odoo -d aulatec -u kebab_shop --stop-after-init --no-http
docker compose start web
```

No elimines volúmenes ni la base de datos. Consulta el registro de actualización si aparece un error.

## Empezar

por el __manifest__.py -> nuestro modulo que necesita y que archivo tiene que cargar
si el ejercicio nos pide utilizar contactos Odoo tenemos que tener "base"
si pide crear presupuesto tenemos que tener "sale"

Luego tenemos el __init__.py

Importa la carpeta models, que permite que Odoo cargue los modelos Python de nuestro modulo. carta la carpeta models

/models

- __init__.py: importamos todos los archivos que tienen models.


## Para el examen diferencias entre compute, onchange y contrains

@api.depends = calcular automaticamente un campo
@api.onchage = Reaccionar a un cambio en el formulario
@api.constrains = Comprobar que los datos sean validos

MANERA DE COMPLETAR 

Fase 0: __manifest__.py, __init__.py, models/__init__.py
Fase 1: product_template.py, kebab_product_data.xml, product_template_views.xml
Fases 2 y 3: kebab_order_line.py, kebab_order.py, kebab_order_views.xml, kebab_menus.xml
Fase 4: kebab_security.xml, ir.model.access.csv
Fase 5: sale_order.py, sale_order_views.xml
Fase 6: res_partner.py, res_partner_views.xml
Fase 7: kebab_demo.xml