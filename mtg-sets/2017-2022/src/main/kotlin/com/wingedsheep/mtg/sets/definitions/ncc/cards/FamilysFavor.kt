package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FamilysFavor = card("Family's Favor") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever you attack, put a shield counter on target attacking creature. Until end of turn, it " +
        "gains \"Whenever this creature deals combat damage to a player, remove a shield counter from it. " +
        "If you do, draw a card.\" (If a creature with a shield counter on it would be dealt damage or " +
        "destroyed, remove a shield counter from it instead.)"

    triggeredAbility {
        trigger = Triggers.you.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature.attacking()))
        effect = Effects.AddCounters(CounterType.SHIELD, 1, t) then
            Effects.GrantTriggeredAbility(
                ability = TriggeredAbility.create(
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                    effect = Effects.IfYouDo(
                        Effects.RemoveCounters(CounterType.SHIELD, 1, EffectTarget.Self),
                        Effects.DrawCards(1),
                        successCriterion = SuccessCriterion.CountersRemoved
                    )
                ),
                target = t
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afb85bc6-7799-48c6-98c0-04dd7ced4058.jpg?1783923357"
        ruling("2022-04-29", "A creature with a shield counter on it may still be destroyed by state-based actions if it has damage marked on it equal to its toughness or has been dealt unpreventable damage by a source with deathtouch.")
        ruling("2022-04-29", "“Shield” is not an ability that creatures have and shield counters are not keyword counters. If a creature with a shield counter loses its abilities, the shield counter will still protect it as normal.")
        ruling("2022-04-29", "If a permanent with a shield counter is dealt unpreventable damage, that damage will be dealt and a shield counter will still be removed.")
        ruling("2022-04-29", "Shield counters don't prevent players from sacrificing creatures.")
        ruling("2022-04-29", "If a permanent that would be dealt damage has more than one shield counter on it, that damage is prevented and only one shield counter is removed.")
        ruling("2022-04-29", "If the attacking creature loses its last shield counter at the same time it deals combat damage to a player (for example, if the attacking creature has trample and would be dealt damage by a blocker), then you will not be able to pay the cost of removing a counter when the triggered ability resolves.")
        ruling("2022-04-29", "Neither the triggered ability that puts a shield counter on a target attacking creature nor the triggered ability that removes a shield counter from it are optional.")
        ruling("2022-04-29", "Removing a shield counter in this way isn't the same as regenerating a creature.")
    }
}
