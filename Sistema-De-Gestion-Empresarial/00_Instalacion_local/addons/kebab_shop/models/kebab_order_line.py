from xml.dom import ValidationErr

from odoo import api, fields, models


# Modelo kebab.order.line: líneas de encargo.
class KebabOrderLine(models.Model):
    _name = "kebab.order.line"
    _description= "Linea de encargo Kebab Shop"
    
    #Una linea siempre pertenece a un encargo.
    
    order_id = fields.Many2one(
        "kebab.order",
        string="Encargo",
        required =True,
        ondelete ="cascade",
    )
    
    #Cada linea representa a un unico producto
    
    product_id = fields.Many2one(
        "product.product",
        string = "Producto",
        required=True,
        ondelete='restrict',
        domain=[('active', '=', True), ('sale_ok', '=', True),
                ('product_tmpl_id.kebab_kind', 'in', ['main', 'side', 'drink', 'menu'])]
        )
    
    
    #Cantidad
    quantity = fields.Integer(
        string="Cantidad",
        required = True,
        default=1,
    )
    
    #precio
    
    unit_price = fields.Float(
    string="Precio unitario",
    )
    
    #Subtotal
    
    subtotal = fields.Float(
    string="Subtotal",
    compute="_compute_subtotal",
    store=True,
    )
    
@api.depends("quantity", "unit_price")
def _compute_subtotal(self):
    for line in self:
        line.subtotal = line.quantity * line.unit_price
        
    #Cuando hace un cambio en el producto
@api.onchange("product_id")
def _onchange_product_id(self):
    self.unit_price = (
        self.product_id.product_tmpl_id.list_price
        if self.product_id else 0
    )
    # Reglas que se comprueban al guardar
@api.constrains("quantity", "unit_price", "product_id")
def _check_line_values(self):
    for line in self:
        if line.quantity <= 0:
            raise ValidationErr("La cantidad debe ser mayor que cero.")
        if line.unit_price < 0:
            raise ValidationErr("El precio unitario no puede ser negativo.")
            product = line.product_id
            if (not product.active or not product.sale_ok
                    or product.product_tmpl_id.kebab_kind not in ("main", "side", "drink", "menu")):
                raise ValidationErr("Selecciona un producto activo y vendible de Kebab Shop.")