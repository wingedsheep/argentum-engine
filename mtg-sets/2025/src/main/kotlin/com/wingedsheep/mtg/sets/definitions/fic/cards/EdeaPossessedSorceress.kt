package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EdeaPossessedSorceress = card("Edea, Possessed Sorceress") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Warlock"
    power = 2
    toughness = 5
    oracleText = "Ward {2}\n" +
        "At the beginning of combat on your turn, gain control of target creature an opponent controls " +
        "until end of turn. Untap that creature. It gains haste until end of turn.\n" +
        "Whenever a creature you control but don't own dies, return it to the battlefield under its " +
        "owner's control and you draw a card."

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then
            Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.HASTE, t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withControllerPredicate(
                ControllerPredicate.And(listOf(
                    ControllerPredicate.ControlledByYou,
                    ControllerPredicate.Not(ControllerPredicate.OwnedByYou)
                ))
            )).dies()
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "448"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6db60c73-5943-49da-9a8a-f4a382a1c0f0.jpg?1783904655"
    }
}
