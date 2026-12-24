package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SigilOfMyrkul = card("Sigil of Myrkul") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of combat on your turn, mill a card. When you do, if there are four or more " +
        "creature cards in your graveyard, put a +1/+1 counter on target creature you control and it gains " +
        "deathtouch until end of turn. (To mill a card, put the top card of your library into your " +
        "graveyard.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ReflexiveTrigger(
            action = Patterns.Library.mill(1), optional = false,
            reflexiveEffect = Effects.If(Conditions.CreatureCardsInGraveyardAtLeast(4), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0)) then Effects.GrantKeyword(Keyword.DEATHTOUCH, EffectTarget.ContextTarget(0))),
            reflexiveTargetRequirements = listOf(TargetObject(filter = TargetFilter.CreatureYouControl))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "David Astruga"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24fdf8bd-1893-4599-936a-fe0d6a87545f.jpg?1783922752"
        ruling("2022-06-10", "Sigil of Myrkul's triggered ability triggers and goes on the stack without a target. After you mill a card, if there are four or more creature cards in your graveyard, the reflexive triggered ability will trigger. You choose the target for that ability at that time.")
    }
}
