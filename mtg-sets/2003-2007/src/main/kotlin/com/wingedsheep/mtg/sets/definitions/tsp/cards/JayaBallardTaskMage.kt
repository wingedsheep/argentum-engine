package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Jaya Ballard, Task Mage — Time Spiral #166
 * {1}{R}{R}
 * Legendary Creature — Human Spellshaper
 * 2/2
 *
 * The abilities are Pyroblast's destroy half, Incinerate and Inferno. As on Incinerate, "dealt
 * damage this way" reads what the damage actually reached, so fully prevented damage doesn't
 * stop regeneration.
 */
val JayaBallardTaskMage = card("Jaya Ballard, Task Mage") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Spellshaper"
    power = 2
    toughness = 2
    oracleText = "{R}, {T}, Discard a card: Destroy target blue permanent.\n" +
        "{1}{R}, {T}, Discard a card: Jaya Ballard deals 3 damage to any target. " +
        "A creature dealt damage this way can't be regenerated this turn.\n" +
        "{5}{R}{R}, {T}, Discard a card: Jaya Ballard deals 6 damage to each creature and each player."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap, Costs.DiscardCard)
        val permanent = target(TargetFilter.Permanent.withColor(Color.BLUE))
        effect = Effects.Destroy(permanent)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap, Costs.DiscardCard)
        val t = target(Targets.Any)
        effect = Effects.Pipeline {
            val damaged = runStoringCollection {
                Effects.DealDamage(3, t, storeDamagedAs = it)
            }
            val creatures = filter(damaged, GameObjectFilter.Creature)
            run(Effects.ForEachInCollection(creatures, Effects.CantBeRegenerated(EffectTarget.IterationEntity)))
        }
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}{R}{R}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.DealDamage(6, EffectTarget.IterationEntity),
        ) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(6, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "166"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1f85b2a-7836-4058-87a5-859c4311a7e4.jpg?1783943219"
    }
}
