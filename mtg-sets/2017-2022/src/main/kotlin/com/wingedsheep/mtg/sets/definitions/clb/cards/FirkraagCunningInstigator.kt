package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FirkraagCunningInstigator = card("Firkraag, Cunning Instigator") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Dragon"
    power = 3
    toughness = 3
    oracleText = "Flying, haste\n" +
        "Whenever one or more Dragons you control attack an opponent, goad target creature that player " +
        "controls.\n" +
        "Whenever a creature deals combat damage to one of your opponents, if that creature had to attack " +
        "this combat, you put a +1/+1 counter on Firkraag and you draw a card."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer(with = GameObjectFilter.Creature.withSubtype("Dragon"))
        val t = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.Goad(t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.Opponent)
        triggerRestriction = Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Creature.goaded())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "642"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60b7b14d-c860-448e-8d7b-66ea05be281c.jpg?1783922521"
        ruling("2022-06-10", "An ability that looks for whether a creature \"had to attack\" checks to see if there were any requirements to attack that were applying to that particular creature at the time it was declared as an attacker. If an ability required that creature's controller to attack rather than the creature itself (such as that of Trove of Temptation), that creature dealing combat damage won't cause Firkraag's last ability to trigger, even if it was the only creature that player could have attacked with to meet the requirement.")
    }
}
