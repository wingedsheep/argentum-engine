package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DoctorSpectrum = card("Doctor Spectrum") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When Doctor Spectrum enters, choose one —\n" +
        "• Create a 0/4 colorless Wall creature token with defender.\n" +
        "• Put a +1/+1 counter on each other Hero you control.\n" +
        "• Destroy target enchantment."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = ModalEffect.chooseOne(
            mode("Create a 0/4 colorless Wall creature token with defender") {
                effect = Effects.CreateToken(
                            power = 0, toughness = 4, count = 1,
                            creatureTypes = setOf("Wall"),
                            keywords = setOf(Keyword.DEFENDER),
                    imageUri = "https://cards.scryfall.io/normal/front/8/2/82d35a61-3c87-405d-b857-cf43067cb1c4.jpg?1783902804"
                )
            },
            mode("Put a +1/+1 counter on each other Hero you control") {
                effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Hero"), excludeSelf = true), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
            },
            mode("Destroy target enchantment") {
                val t = target(TargetFilter.Enchantment)
                effect = Effects.Destroy(t)
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "590"
        artist = "Eglė Mosakaitė"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e91d0b2-b67b-473e-b028-0bcf2ca55971.jpg?1783903088"
    }
}
