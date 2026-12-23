package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val Illumination = card("Illumination") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Counter target artifact or enchantment spell. Its controller gains life equal to its mana value."

    spell {
        val spell = target(TargetFilter(GameObjectFilter.ArtifactOrEnchantment, zone = Zone.STACK))
        effect = Effects.Pipeline {
            val mana = storeNumber(DynamicAmounts.manaValueOf(spell))
            val caster = storePlayer(Player.ControllerOf("that spell", spell))
            run(Effects.CounterSpell())
            forEachPlayer(caster.asPlayers) {
                run(Effects.GainLife(mana.amount))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "David O'Connor"
        flavorText = "\"A brilliant light can either illuminate or blind. How will you know which until you open your eyes?\"\n—Asmira, Holy Avenger"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb28f6e5-c9ef-416e-b315-967d857e7600.jpg?1783947123"
    }
}
