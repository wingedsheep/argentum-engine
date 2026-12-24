package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val KorvoldGleefulGlutton = card("Korvold, Gleeful Glutton") {
    manaCost = "{5}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Dragon Noble"
    power = 4
    toughness = 4
    oracleText = "This spell costs {1} less to cast for each card type among permanents you've sacrificed this turn.\n" +
        "Flying, trample, haste\n" +
        "Whenever Korvold deals combat damage to a player, put X +1/+1 counters on Korvold and draw X " +
        "cards, where X is the number of permanent types among cards in your graveyard."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.permanentsSacrificedThisTurn(countDistinctCardTypes = true)))
        )
    }

    keywords(Keyword.FLYING, Keyword.TRAMPLE, Keyword.HASTE)

    val types = DynamicAmount.AggregateZone(
        Player.You, Zone.GRAVEYARD, aggregation = Aggregation.DISTINCT_PERMANENT_TYPES
    )

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, types, EffectTarget.Self) then Effects.DrawCards(types)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "26"
        artist = "Francisco Miyara"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f766370c-0b20-4999-8232-3f13534c2f7e.jpg?1783914983"
        ruling("2023-09-01", "The cost-reduction ability of Korvold, Gleeful Glutton doesn't change its mana cost or mana value, only the total cost you pay. Specifically, the mana value of Korvold, Gleeful Glutton is always 8.")
        ruling("2023-09-01", "Korvold's cost-reduction ability doesn't affect the colored mana in its mana cost. It can't reduce its cost to less than {B}{R}{G}.")
        ruling("2023-09-01", "The permanent types are artifact, battle, creature, enchantment, land, and planeswalker. Things like \"legendary\" or \"snow\" are supertypes, not types. \"Token\" is not a type.")
    }
}
