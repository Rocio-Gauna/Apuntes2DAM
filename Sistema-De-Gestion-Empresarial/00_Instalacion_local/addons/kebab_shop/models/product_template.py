from odoo import api, fields, models


# Ampliación de product.template: catálogo y composición de menús.
#Necesitamos 4 tipos de productos(plato, acompañamiento, bebida, menu)

# CARTA Y MENÚS.
# Ampliamos el modelo de productos que ya existe en Odoo.

# ValidationError permite mostrar errores cuando los datos
# no cumplen las condiciones que necesitamos.
from odoo.exceptions import ValidationError


class ProductTemplate(models.Model):

    # HERENCIA:
    # No creamos un modelo nuevo.
    # Añadimos campos al modelo estándar de productos.
    _inherit = "product.template" #Sin el _name: AMPLIA el modelo existente, 

    # -------------------------------------------------
    # 1. TIPO DE PRODUCTO
    # -------------------------------------------------

    kebab_kind = fields.Selection([
        ("main", "Plato"),
        ("side", "Acompañamiento"),
        ("drink", "Bebida"),
        ("menu", "Menú"),
    ], string="Tipo Kebab Shop")

    # Selection permite elegir entre opciones predefinidas.
    # El primer valor es el valor técnico.
    # El segundo es el nombre visible para el usuario.

    # -------------------------------------------------
    # 2. COMPONENTES DEL MENÚ
    # -------------------------------------------------

    # El menú tendrá un plato.
    # Many2one porque seleccionamos un único producto.
    kebab_main_id = fields.Many2one(
        "product.template",
        string="Plato",

        # Domain filtra los productos que aparecen.
        domain=[
            ("active", "=", True),
            ("sale_ok", "=", True),
            ("kebab_kind", "=", "main"),
        ],
    )

    # El menú tendrá un acompañamiento.
    kebab_side_id = fields.Many2one(
        "product.template",
        string="Acompañamiento",
        domain=[
            ("active", "=", True),
            ("sale_ok", "=", True),
            ("kebab_kind", "=", "side"),
        ],
    )

    # El menú tendrá una bebida.
    kebab_drink_id = fields.Many2one(
        "product.template",
        string="Bebida",
        domain=[
            ("active", "=", True),
            ("sale_ok", "=", True),
            ("kebab_kind", "=", "drink"),
        ],
    )

    # -------------------------------------------------
    # 3. AHORRO DEL MENÚ
    # -------------------------------------------------

    kebab_savings = fields.Float(
        string="Ahorro",
        compute="_compute_kebab_savings",
        store=True,
    )

    # Float permite guardar números decimales.
    # compute indica que el valor se calcula mediante un método.
    # store=True guarda el resultado en la base de datos.

    # -------------------------------------------------
    # 4. CÁLCULO AUTOMÁTICO DEL AHORRO
    # -------------------------------------------------

    @api.depends(
        "kebab_kind",
        "list_price",
        "kebab_main_id.list_price",
        "kebab_side_id.list_price",
        "kebab_drink_id.list_price",
    )
    def _compute_kebab_savings(self):

        # Recorremos los productos que Odoo está calculando.
        for product in self:

            # Solo calculamos el ahorro cuando es un menú completo.
            if (
                product.kebab_kind == "menu"
                and product.kebab_main_id
                and product.kebab_side_id
                and product.kebab_drink_id
            ):

                # Sumamos los precios individuales
                # y restamos el precio del menú.
                product.kebab_savings = (
                    product.kebab_main_id.list_price
                    + product.kebab_side_id.list_price
                    + product.kebab_drink_id.list_price
                    - product.list_price
                )

            else:
                # Si no es un menú completo, el ahorro es 0.
                product.kebab_savings = 0

    # -------------------------------------------------
    # 5. ONCHANGE
    # -------------------------------------------------

    @api.onchange("kebab_kind")
    def _onchange_kebab_kind(self):

        # Si deja de ser un menú, limpiamos sus componentes.
        if self.kebab_kind != "menu":

            self.kebab_main_id = False
            self.kebab_side_id = False
            self.kebab_drink_id = False

    # -------------------------------------------------
    # 6. VALIDACIONES
    # -------------------------------------------------

    @api.constrains(
        "kebab_kind",
        "list_price",
        "kebab_main_id",
        "kebab_side_id",
        "kebab_drink_id",
    )
    def _check_kebab_product(self):

        for product in self:

            # No permitimos precios negativos.
            if product.kebab_kind and product.list_price < 0:
                raise ValidationError(
                    "El precio de un producto Kebab Shop no puede ser negativo."
                )

            # Si es un menú, debe tener sus tres componentes.
            if product.kebab_kind == "menu":

                # Guardamos cada componente con el tipo que esperamos.
                components = [
                    (product.kebab_main_id, "main", "plato"),
                    (product.kebab_side_id, "side", "acompañamiento"),
                    (product.kebab_drink_id, "drink", "bebida"),
                ]

                # Recorremos los tres componentes.
                for component, kind, label in components:

                    # Comprobamos que exista.
                    if not component:
                        raise ValidationError(
                            f"El menú debe tener un {label}."
                        )

                    # Comprobamos que sea del tipo correcto
                    # y que esté activo y disponible para la venta.
                    if (
                        component.kebab_kind != kind
                        or not component.active
                        or not component.sale_ok
                    ):
                        raise ValidationError(
                            f"Selecciona un {label} activo, vendible y del tipo correcto."
                        )