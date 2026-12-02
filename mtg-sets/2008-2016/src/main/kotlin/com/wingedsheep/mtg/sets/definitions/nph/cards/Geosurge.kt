package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

/**
 * Geosurge
 * {R}{R}{R}{R}
 * Sorcery
 * Add {R}{R}{R}{R}{R}{R}{R}. Spend this mana only to cast artifact or creature spells.
 */
val Geosurge = card("Geosurge") {
    manaCost = "{R}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Add {R}{R}{R}{R}{R}{R}{R}. Spend this mana only to cast artifact or creature spells."

    spell {
        effect = Effects.AddMana(
            Color.RED,
            7,
            restriction = ManaRestriction.AnyOf(
                listOf(
                    ManaRestriction.CardTypeSpellsOrAbilitiesOnly(CardType.ARTIFACT),
                    ManaRestriction.CreatureSpellsOnly,
                ),
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Igor Kieryluk"
        flavorText = "\"The mountains have been corrupted. Otherwise, they would not lend me their fire so easily.\"\n—Koth of the Hammer"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/118b7aa3-bb05-4691-978e-51486435bf05.jpg?1783941307"
    }
}
