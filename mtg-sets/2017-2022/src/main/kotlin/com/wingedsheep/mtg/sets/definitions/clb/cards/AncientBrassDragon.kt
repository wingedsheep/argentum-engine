package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TotalCap
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val AncientBrassDragon = card("Ancient Brass Dragon") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elder Dragon"
    power = 7
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, roll a d20. When you do, put any number " +
        "of target creature cards with total mana value X or less from graveyards onto the battlefield " +
        "under your control, where X is the result."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.ReflexiveTrigger(
            action = Effects.RollDice(sides = 20, storeTotalAs = "rolled"),
            optional = false,
            reflexiveTargetRequirements = listOf(TargetObject(filter = TargetFilter.CreatureInGraveyard, unlimited = true, totalAtMost = TotalCap(CardNumericProperty.MANA_VALUE, DynamicAmounts.storedNumber("rolled")))),
            reflexiveEffect = Effects.ForEachTarget(Effects.Move(EffectTarget.ContextTarget(0), Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller, fromZone = Zone.GRAVEYARD))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "111"
        artist = "Johan Grenier"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/6430c61b-407d-471d-9012-07f1ddef28aa.jpg?1783922772"
    }
}
