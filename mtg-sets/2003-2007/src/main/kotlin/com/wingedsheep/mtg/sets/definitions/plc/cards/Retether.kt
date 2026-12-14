package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Retether
 * {3}{W}
 * Sorcery
 * Return each Aura card from your graveyard to the battlefield. Only creatures can be enchanted
 * this way. (Aura cards that can't enchant a creature on the battlefield remain in your graveyard.)
 *
 * One batch move with a creature `auraHostFilter`: every host is chosen before any Aura moves, among
 * any player's creatures the Aura's own enchant ability allows; an Aura with none stays put.
 */
val Retether = card("Retether") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return each Aura card from your graveyard to the battlefield. Only creatures can be " +
        "enchanted this way. (Aura cards that can't enchant a creature on the battlefield remain in your " +
        "graveyard.)"

    spell {
        effect = Effects.Pipeline {
            val auras = gather(
                CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Enchantment.withSubtype(Subtype.AURA))
            )
            move(
                auras,
                CardDestination.ToZone(Zone.BATTLEFIELD),
                auraHostFilter = GameObjectFilter.Creature
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Dan Murayama Scott"
        flavorText = "The rifts reach into infinite time streams, bringing the divergent products of alternate " +
            "pasts into the present."
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0faa005e-c753-4484-bf64-349350d59094.jpg?1783943169"
        ruling(
            "2007-02-01",
            "All the Auras return to the battlefield simultaneously. Whether an Aura can be attached to a creature " +
                "is checked before any of them are returned and doesn't take into account any simultaneously " +
                "returning Auras. For example, if Tattoo Ward (which gives enchanted creature protection from " +
                "enchantments) and Holy Strength are in your graveyard and there's only one creature on the " +
                "battlefield, both Auras are returned to the battlefield attached to that creature, then Holy " +
                "Strength is put into your graveyard the next time state-based actions are checked."
        )
        ruling(
            "2007-02-01",
            "Auras don't need to say \"enchant creature\" to return to the battlefield. For example, an Aura with " +
                "\"enchant land\" will return to the battlefield if there's an animated land for it to enchant."
        )
    }
}
