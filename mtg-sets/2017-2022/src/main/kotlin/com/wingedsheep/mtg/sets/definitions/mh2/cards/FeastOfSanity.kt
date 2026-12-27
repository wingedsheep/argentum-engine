package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FeastOfSanity = card("Feast of Sanity") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever you discard a card, this enchantment deals 1 damage to any target and you gain 1 life."

    triggeredAbility {
        trigger = Triggers.you.discards()
        val x = target(Targets.Any)
        effect = Effects.DealDamage(1, x) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "84"
        artist = "Jim Pavelec"
        flavorText = "The tastiest morsels are found in the mazes of the mind."
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f71309d-1b62-461d-b939-87f2932937a7.jpg?1783926861"
    }
}
