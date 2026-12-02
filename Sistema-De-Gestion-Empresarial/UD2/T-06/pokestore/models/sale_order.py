from odoo import fields, models


class SaleOrder(models.Model):
    _inherit = "sale.order"

    collector_packaging = fields.Boolean(string="Embalaje de coleccionista")
    packing_instructions = fields.Text(string="Instrucciones de empaquetado")
    preparation_priority = fields.Selection(
        [
            ("normal", "Normal"),
            ("high", "Alta"),
            ("urgent", "Urgente"),
        ],
        string="Prioridad de preparación",
        default="normal",
    )
    pokestore_collection_id = fields.Many2one(
        "pokestore.collection",
        string="Colección PokeStore",
        ondelete="set null",
    )
