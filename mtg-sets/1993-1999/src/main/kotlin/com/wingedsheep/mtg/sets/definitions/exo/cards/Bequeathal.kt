package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Bequeathal = card("Bequeathal") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature dies, you draw two cards."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.DrawCards(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "D. Alexander Gregory"
        flavorText = "\"On my death, I give you this treasure: the knowledge that life is hard, yet too soon past.\"\n—Dal funeral rite"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20aae577-9683-4d9b-bfd5-52702b38d3a7.jpg?1783946507"
    }
}
