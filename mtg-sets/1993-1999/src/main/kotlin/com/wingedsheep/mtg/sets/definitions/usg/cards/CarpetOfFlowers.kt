package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val CarpetOfFlowers = card("Carpet of Flowers") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each of your main phases, if you haven't added mana with this ability this " +
        "turn, you may add X mana of any one color, where X is the number of Islands target opponent " +
        "controls."

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.you.beginningOf(Step.PRECOMBAT_MAIN),
            Triggers.you.beginningOf(Step.POSTCOMBAT_MAIN)
        )
        effectOncePerTurn = true
        target(Targets.Opponent)
        effect = Effects.May(Effects.AddManaOfChoice(
            ManaColorSet.AnyColor,
            DynamicAmounts.battlefield(Player.TargetOpponent, GameObjectFilter.Land.withSubtype("Island")).count()
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "240"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93abb48a-85f2-432d-8602-0a1d17fbb409.jpg?1783946318"
        ruling("2004-10-04", "The ability is not a mana ability.")
        ruling("2004-10-04", "You can target a different opponent each turn.")
    }
}
