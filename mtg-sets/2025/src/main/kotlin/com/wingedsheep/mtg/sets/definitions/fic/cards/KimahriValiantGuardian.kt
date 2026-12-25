package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KimahriValiantGuardian = card("Kimahri, Valiant Guardian") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Cat Warrior"
    power = 3
    toughness = 3
    oracleText = "Vigilance\n" +
        "Ronso Rage — At the beginning of combat on your turn, put a +1/+1 counter on Kimahri and tap " +
        "target creature an opponent controls. Then you may have Kimahri become a copy of that creature, " +
        "except its name is Kimahri, Valiant Guardian and it has vigilance and this ability."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.Tap(t) then
            Effects.May(Effects.EachPermanentBecomesCopyOfTarget(
                target = t, affected = EffectTarget.Self,
                exceptions = CopyExceptions(
                    nameOverride = "Kimahri, Valiant Guardian",
                    addedKeywords = setOf(Keyword.VIGILANCE),
                    retainResolvingTriggeredAbility = true
                )
            ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Christian Angel"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42006bd4-f6f0-4638-a50e-46d9d7a54b6e.jpg?1783906346"
        ruling("2025-06-06", "If the copied creature is copying something else, then Kimahri becomes a copy of whatever that creature is copying, with the listed exceptions.")
        ruling("2025-06-06", "If the target creature is an illegal target as Kimahri's last ability tries to resolve, it won't resolve and none of its effects will happen. You won't put a counter on Kimahri, and Kimahri won't become a copy of anything.")
        ruling("2025-06-06", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2025-06-06", "If the copied creature is a token, Kimahri copies the original characteristics of that token as stated by the effect that created the token, with the listed exceptions.")
        ruling("2025-06-06", "Kimahri copies exactly what was printed on the original creature, with the listed exceptions (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or any Auras or Equipment attached to it, or any non-copy effects that have changed its types, color, power and toughness, and so on.")
    }
}
