package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TeferisVeil = card("Teferi's Veil") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control attacks, it phases out at end of combat. (While it's phased out, " +
        "it's treated as though it doesn't exist. It phases in before you untap during your next untap step.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.PhaseOut(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Brom"
        flavorText = "\"I don't like to speak ill of 'walkers . . . but just what did Teferi think he was doing?\"\n—Ertai, wizard adept"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cbf39b80-d972-4f79-902f-cc613c32e446.jpg?1783946737"
        ruling("2008-04-01", "The “at end of combat” ability triggers after combat damage resolves. Creatures dealt lethal damage in combat won’t be saved this way.")
    }
}
