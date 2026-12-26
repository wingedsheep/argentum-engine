package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SilentAssassin = card("Silent Assassin") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Mercenary Assassin"
    power = 2
    toughness = 1
    oracleText = "{3}{B}: Destroy target blocking creature at end of combat."

    activatedAbility {
        cost = Costs.Mana("{3}{B}")
        val t = target(TargetFilter.BlockingCreature)
        effect = Effects.CreateDelayedTrigger(step = Step.END_COMBAT, effect = Effects.Destroy(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "160"
        artist = "rk post"
        flavorText = "She feels no need to disturb her victim's slumber."
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba34034a-1150-41c8-a340-543f529ae07f.jpg?1783945947"
        ruling("2013-04-15", "If you activate the ability during the end of combat step, the creature will be destroyed at the beginning of the next end of combat step, even if that step occurs during a different turn.")
    }
}
