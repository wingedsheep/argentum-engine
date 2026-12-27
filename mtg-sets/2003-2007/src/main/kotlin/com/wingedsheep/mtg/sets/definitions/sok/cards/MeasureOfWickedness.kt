package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MeasureOfWickedness = card("Measure of Wickedness") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, sacrifice this enchantment and you lose 8 life.\n" +
        "Whenever another card is put into your graveyard from anywhere, target opponent gains control of this enchantment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.SacrificeTarget(EffectTarget.Self) then Effects.LoseLife(8, EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Any.nontoken().ownedByYou()).changesZone(to = Zone.GRAVEYARD)
        val t = target(Targets.Opponent)
        effect = Effects.GiveControl(EffectTarget.Self, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34d6776c-f286-4b43-8f5f-d70b5585e635.jpg?1783944152"
        ruling("2005-06-01", "Once the at-end-of-turn ability triggers, it affects the player who controlled Measure of Wickedness at that time. If Measure of Wickedness is under a different player’s control as its at-end-of-turn ability resolves, however, Measure of Wickedness stays on the battlefield.")
    }
}
