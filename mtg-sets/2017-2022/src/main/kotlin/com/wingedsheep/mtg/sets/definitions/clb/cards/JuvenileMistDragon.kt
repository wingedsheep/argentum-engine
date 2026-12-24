package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val JuvenileMistDragon = card("Juvenile Mist Dragon") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "Confounding Clouds — When this creature enters, for each opponent, tap up to one target creature " +
        "that player controls. Each of those creatures doesn't untap during its controller's next untap step."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.CreatureOpponentControls, ownerDistribution = OwnerDistribution.UP_TO_ONE, distributeByController = true)
        effect = Effects.ForEachTarget(Effects.Tap(EffectTarget.ContextTarget(0)) then Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, EffectTarget.ContextTarget(0), Duration.UntilAfterAffectedControllersNextUntap()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Leanna Crossan"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dcc26897-4644-4af5-ac37-099e641c27d1.jpg?1783922786"
    }
}
