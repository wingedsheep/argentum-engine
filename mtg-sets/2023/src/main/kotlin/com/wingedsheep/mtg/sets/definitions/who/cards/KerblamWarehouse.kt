package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KerblamWarehouse = card("Kerblam! Warehouse") {
    colorIdentity = ""
    typeLine = "Plane — Kandoka"
    oracleText = "Whenever one or more creatures you control deal combat damage to a player, create a Treasure token.\nWhenever chaos ensues, until your next turn, noncreature artifacts you control gain \"{T}, Sacrifice this artifact: Flip a coin. If you win the flip, this artifact deals 3 damage to any target.\""

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl()).dealCombatDamageToAPlayer()
        effect = Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.GrantActivatedAbilityToGroup(
            ability = grantedActivatedAbility {
                cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
                val victim = target(Targets.Any)
                effect = Effects.FlipCoin(wonEffect = Effects.DealDamage(3, victim))
            },
            filter = GroupFilter(GameObjectFilter.Artifact.notCreature().youControl()),
            duration = Duration.UntilYourNextTurn,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "586"
        artist = "David Auden Nash"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c46b6c1-0c84-4bd3-b317-9b8191ad937e.jpg?1783914469"
        ruling("2023-10-13", "You choose a target for the activated ability before flipping a coin. Opponents will know what or who you are targeting before you flip, and can respond with spells and abilities at that point. They can't respond once the ability has begun to resolve and they see what the result of the coin flip is.")
    }
}
