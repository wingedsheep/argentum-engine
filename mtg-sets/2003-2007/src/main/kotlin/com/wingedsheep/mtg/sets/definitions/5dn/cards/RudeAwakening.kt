package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RudeAwakening = card("Rude Awakening") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Untap all lands you control.\n" +
        "• Until end of turn, lands you control become 2/2 creatures that are still lands.\n" +
        "Entwine {2}{G} (Choose both if you pay the entwine cost.)"

    entwine("{2}{G}")

    spell {
        entwineModal {
            mode("Untap all lands you control") {
                effect = Effects.ForEachInGroup(
                    GroupFilter(GameObjectFilter.Land.youControl()),
                    Effects.Untap(EffectTarget.IterationEntity)
                )
            }
            mode("Lands you control become 2/2 creatures until end of turn") {
                effect = Effects.MassAnimate(
                    filter = GameObjectFilter.Land.youControl(),
                    power = DynamicAmounts.fixed(2),
                    toughness = DynamicAmounts.fixed(2),
                    loseAllAbilities = false
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Ittoku"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/0164e2ed-b722-4a7d-a4fb-5401af008cbf.jpg?1783944388"
        ruling("2013-06-07", "Lands that enter the battlefield or otehrwise come under your control after Rude Awakening resolves won’t be affected.")
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
