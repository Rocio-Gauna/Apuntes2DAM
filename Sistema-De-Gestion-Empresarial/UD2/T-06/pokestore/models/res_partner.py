from odoo import fields, models


class ResPartner(models.Model):
    _inherit = "res.partner"

    collector_code = fields.Char(string="Código de coleccionista")
    favorite_pokemon = fields.Char(string="Pokémon favorito")
    collector_level = fields.Selection(
        [
            ("starter", "Inicial"),
            ("advanced", "Avanzado"),
            ("expert", "Experto"),
        ],
        string="Nivel de coleccionista",
        default="starter",
    )
