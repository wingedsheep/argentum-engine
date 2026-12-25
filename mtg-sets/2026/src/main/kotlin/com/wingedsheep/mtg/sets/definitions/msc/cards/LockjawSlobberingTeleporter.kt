package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LockjawSlobberingTeleporter = card("Lockjaw, Slobbering Teleporter") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Inhuman Dog Hero"
    power = 1
    toughness = 1
    oracleText = "Vigilance\n" +
        "At the beginning of combat on your turn, if you've cast a noncreature spell this turn, put a " +
        "+1/+1 counter on Lockjaw. When you do, Lockjaw and up to one other target creature you control " +
        "can't be blocked this turn."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Noncreature)
        effect = Effects.ReflexiveTrigger(
            action = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
            optional = false,
        ) {
            val t = target(TargetFilter.CreatureYouControl.other(), optional = true)
            effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self) then Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Thomas Chamberlain-Keen"
        flavorText = "\"Woooof!\""
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e273f4e6-4691-4cb3-89e2-9b1ab45a2bc0.jpg?1783903291"
    }
}
