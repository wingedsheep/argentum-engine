package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GogoMysteriousMime = card("Gogo, Mysterious Mime") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Wizard"
    power = 2
    toughness = 2
    oracleText = "At the beginning of combat on your turn, you may have Gogo become a copy of another target " +
        "creature you control until end of turn, except its name is Gogo, Mysterious Mime. If you do, Gogo " +
        "and that creature each get +2/+0 and gain haste until end of turn and attack this turn if able."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.May(Effects.EachPermanentBecomesCopyOfTarget(
                target = t, affected = EffectTarget.Self,
                duration = Duration.EndOfTurn,
                exceptions = CopyExceptions(
                    nameOverride = "Gogo, Mysterious Mime"
                )
            ) then
            Effects.ModifyStats(2, 0, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.HASTE, EffectTarget.Self) then
            Effects.MarkMustAttackThisTurn(EffectTarget.Self) then
            Effects.ModifyStats(2, 0, t) then
            Effects.GrantKeyword(Keyword.HASTE, t) then
            Effects.MarkMustAttackThisTurn(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Lee Woo-chul"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0db05dc8-03f8-4ab4-9ca3-2aaaa0099eb4.jpg?1783906356"
        ruling("2025-06-06", "If Gogo copies a legendary creature, Gogo will also be legendary, but because its name remains Gogo, Mysterious Mime, the \"legend rule\" won't cause either of them to be put into the graveyard.")
        ruling("2025-06-06", "If the copied creature is copying something else, then Gogo becomes a copy of whatever that creature is copying, with the listed exception.")
        ruling("2025-06-06", "If the copied creature is a token, Gogo copies the original characteristics of that token as stated by the effect that created the token, with the listed exception.")
        ruling("2025-06-06", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2025-06-06", "Gogo copies exactly what was printed on the original creature, with the listed exception (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or any Auras or Equipment attached to it, or any non-copy effects that have changed its types, color, power and toughness, and so on.")
    }
}
