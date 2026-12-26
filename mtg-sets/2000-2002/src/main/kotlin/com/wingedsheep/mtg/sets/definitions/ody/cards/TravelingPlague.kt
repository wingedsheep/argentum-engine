package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TravelingPlague = card("Traveling Plague") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of each upkeep, put a plague counter on this Aura.\n" +
        "Enchanted creature gets -1/-1 for each plague counter on this Aura.\n" +
        "When enchanted creature leaves the battlefield, that creature's controller returns this Aura from " +
        "its owner's graveyard to the battlefield."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.PLAGUE, 1, EffectTarget.Self)
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = -DynamicAmounts.countersOnSelf(CounterType.PLAGUE),
            toughnessBonus = -DynamicAmounts.countersOnSelf(CounterType.PLAGUE)
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.leaves()
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self, underYourControl = true)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "166"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4b6413d-68d3-4097-9bb3-873df4900e4c.jpg?1783945239"
        ruling("2006-05-01", "In Two-Headed Giant, triggers only once per upkeep, not once for each player.")
        ruling("2005-08-01", "When the enchanted creature leaves the battlefield, this card is placed into the graveyard as is normal for an Aura when it loses what it enchants. The triggered ability returns this card to the battlefield with no counters on it.")
        ruling("2004-10-04", "A counter is placed on every player's upkeep, not just the controller's upkeep.")
        ruling("2004-10-04", "The controller of the dead creature chooses the new creature.")
    }
}
