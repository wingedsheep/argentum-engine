package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SpellbindingSoprano = card("Spellbinding Soprano") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Bard"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks, instant and sorcery spells you cast this turn cost {1} less to " +
        "cast.\n" +
        "Encore {3}{R} ({3}{R}, Exile this card from your graveyard: For each opponent, create a token " +
        "copy that attacks that opponent this turn if able. They gain haste. Sacrifice them at the " +
        "beginning of the next end step. Activate only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ReduceSpellCosts(GameObjectFilter.InstantOrSorcery, DynamicAmounts.fixed(1))
    }

    encore("{3}{R}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Ernanda Souza"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/248d71f9-89ef-492e-a854-a890f7d91ef8.jpg?1783923359"
    }
}
