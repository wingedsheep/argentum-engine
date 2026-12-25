package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val FerraforYoungYew = card("Ferrafor, Young Yew") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Treefolk Druid"
    power = 4
    toughness = 7
    oracleText = "When Ferrafor enters, create a number of 1/1 green Saproling creature tokens equal to the number " +
        "of counters among creatures target player controls.\n" +
        "{T}: Double the number of each kind of counter on target creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(Targets.Player)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.battlefield(Player.TargetPlayer, GameObjectFilter.Creature).totalCounters(),
            creatureTypes = setOf("Saproling"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/3/4/34032448-fe31-44c7-845c-37fea0b8e762.jpg?1783904330"
        )
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.DoubleAllCounters(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6313ef4-c1a0-4315-8db9-a3666e49daa8.jpg?1783904601"
        ruling("2025-11-17", "To double the number of each kind of counter on a creature, put another counter on it for each counter it already has. Effects that interact with counters being put onto creatures apply as appropriate.")
        ruling("2025-11-17", "Use the number of counters among creatures the target player controls when Ferrafor's first ability resolves to determine how many Saprolings are created.")
    }
}
