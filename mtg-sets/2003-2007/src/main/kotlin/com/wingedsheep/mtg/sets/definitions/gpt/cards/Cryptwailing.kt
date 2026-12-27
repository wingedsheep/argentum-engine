package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val Cryptwailing = card("Cryptwailing") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{1}, Exile two creature cards from your graveyard: Target player discards a card. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.ExileFromGraveyard(2, GameObjectFilter.Creature))
        timing = TimingRule.SorcerySpeed
        val player = target(Targets.Player)
        effect = Effects.Discard(1, player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Nick Percival"
        flavorText = "\"Piece the tragic notes together and is it not a melody?\"\n—Teysa"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13337c99-7d9e-4464-905b-87e8deb072ac.jpg"
    }
}
