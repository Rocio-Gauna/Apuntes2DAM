{
    "name": "Kebab Shop",
    "version": "18.0.1.0.0",
    "summary": "Gestión de una tienda de kebabs",
    "category": "Sales",
    "license": "LGPL-3",
    "depends": ["base", "product", "sale"],
    "data": [
        # Añade aquí los archivos XML y CSV cuando estén implementados.
        #va en orden de data :
        #1- seguridad,2- vistas, 3-acciones a las que apuntan
        'security/kebab_security.xml',
        'security/ir.model.access.csv',
        'data/kebab_product_data.xml',
        'views/product_template_views.xml',
        'views/kebab_order_views.xml',
        'views/sale_order_views.xml',
        'views/res_partner_views.xml',
        'views/kebab_menus.xml',
    ],
    "demo": [
        # Añade aquí los datos de demostración cuando estén implementados.
        'demo/kebab_demo.xml'
    ],
    "application": True,
    "installable": True,
}
