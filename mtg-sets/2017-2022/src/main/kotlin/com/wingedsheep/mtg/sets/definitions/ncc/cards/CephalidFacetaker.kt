package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CephalidFacetaker = card("Cephalid Facetaker") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Octopus Rogue"
    power = 1
    toughness = 4
    oracleText = "This creature can't be blocked.\n" +
        "At the beginning of combat on your turn, you may have this creature become a copy of another " +
        "target creature until end of turn, except it's 1/4 and has \"This creature can't be blocked.\""

    staticAbility {
        ability = CantBeBlocked()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.Creature.other())
        effect = Effects.May(Effects.EachPermanentBecomesCopyOfTarget(
            target = t,
            affected = EffectTarget.Self,
            duration = Duration.EndOfTurn,
            exceptions = CopyExceptions(
                powerOverride = 1, toughnessOverride = 4,
                addedStaticAbilities = listOf(CantBeBlocked())
            )
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Uriah Voth"
        flavorText = "Few think to look past a familiar face and a friendly smile."
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a77d91f7-f7c9-47e4-b5c5-46c921335e42.jpg?1783923372"
    }
}
