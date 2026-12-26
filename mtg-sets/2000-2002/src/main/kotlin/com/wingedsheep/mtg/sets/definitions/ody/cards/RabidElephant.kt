package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RabidElephant = card("Rabid Elephant") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant"
    power = 3
    toughness = 4
    oracleText = "Whenever this creature becomes blocked, it gets +2/+2 until end of turn for each creature " +
        "blocking it."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        val bonus = DynamicAmounts.count(Player.Each, Zone.BATTLEFIELD, GameObjectFilter.Creature.blockingSource()) * 2
        effect = Effects.ModifyStats(bonus, bonus, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "263"
        artist = "Dave Dorman"
        flavorText = "When in doubt, stomp."
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe394a38-ee44-4342-adcf-8c65d14f4978.jpg?1783945212"
    }
}
