package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetPlayer
import com.wingedsheep.sdk.scripting.values.ManaColorSet

/**
 * Valleymaker
 * {5}{R/G}
 * Creature — Giant Shaman
 * 5/5
 * {T}, Sacrifice a Mountain: This creature deals 3 damage to target creature.
 * {T}, Sacrifice a Forest: Choose a player. That player adds {G}{G}{G}.
 *
 * The second ability is a mana ability (ruling): "choose a player" doesn't target, so the player is
 * picked as the ability resolves, off the stack, and the {G}{G}{G} lands in that player's pool. The
 * one-color [ManaColorSet.Specific] set leaves nothing to choose, so the mana is always green.
 */
val Valleymaker = card("Valleymaker") {
    manaCost = "{5}{R/G}"
    typeLine = "Creature — Giant Shaman"
    power = 5
    toughness = 5
    oracleText = "{T}, Sacrifice a Mountain: This creature deals 3 damage to target creature.\n" +
        "{T}, Sacrifice a Forest: Choose a player. That player adds {G}{G}{G}."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN))
        )
        val victim = target(TargetFilter.Creature)
        effect = Effects.DealDamage(3, victim)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Land.withSubtype(Subtype.FOREST))
        )
        effect = Effects.Pipeline {
            val recipient = selectTarget(
                TargetPlayer(descriptionOverride = "a player"),
                nonTargeting = true,
                prompt = "Choose a player to add {G}{G}{G}"
            )
            run(
                Effects.AddManaOfChoice(
                    ManaColorSet.Specific(setOf(Color.GREEN)),
                    3,
                    recipient = recipient.asTarget
                )
            )
        }
        manaAbility = true
        timing = TimingRule.ManaAbility
        description = "{T}, Sacrifice a Forest: Choose a player. That player adds {G}{G}{G}."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "221"
        artist = "Randy Gallegos"
        flavorText = "Their home uprooted by a giant, the gang of boggarts mourned their old stomping ground."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50b4fa59-8315-4a66-b5fb-f78daa92aca7.jpg?1783942719"
        ruling(
            "2009-10-01",
            "The second ability is a mana ability. It doesn't target a player and it doesn't use the stack. " +
                "If the player who adds {G}{G}{G} can't spend all of it before the phase ends, the remaining " +
                "mana will be lost at the end of the current step (or phase)."
        )
    }
}
