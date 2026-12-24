package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FugitiveDruid = card("Fugitive Druid") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature becomes the target of an Aura spell, you draw a card."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget(of = GameObjectFilter.Enchantment.withSubtype("Aura"), spellsOnly = true)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "229"
        artist = "Quinton Hoover"
        flavorText = "\"If the druids are so devoted to their trees, I will carve them coffins from their precious heartwood.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afe165cd-8ef7-408e-ae56-3c6a0cc4e409.jpg?1783946618"
    }
}
