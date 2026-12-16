package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Linessa, Zephyr Mage — Future Sight #51
 * {3}{U} · Legendary Creature — Human Wizard · 3/3
 *
 * {X}{U}{U}, {T}: Return target creature with mana value X to its owner's hand.
 * Grandeur — Discard another card named Linessa, Zephyr Mage: Target player returns a creature they
 * control to its owner's hand, then repeats this process for an artifact, an enchantment, and a land.
 *
 * X is bound on activation and `manaValueEqualsX()` reads it off the ability (same shape as Hearth
 * Kami). Grandeur's discard draws from hand, so the Linessa on the battlefield is never a candidate
 * and "another" holds automatically (same shape as Oriss, Samite Guardian).
 *
 * The grandeur returns are made one at a time, in order, by the targeted player as it resolves
 * (ruling 2007-05-01). Each step gathers the player's permanents only after the previous one has
 * left, so an artifact creature returned as the creature can't also count as the artifact; a step
 * with nothing to choose simply returns nothing.
 */
val LinessaZephyrMage = card("Linessa, Zephyr Mage") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "{X}{U}{U}, {T}: Return target creature with mana value X to its owner's hand.\n" +
        "Grandeur — Discard another card named Linessa, Zephyr Mage: Target player returns a creature " +
        "they control to its owner's hand, then repeats this process for an artifact, an enchantment, " +
        "and a land."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{U}{U}"), Costs.Tap)
        val creature = target(TargetFilter(GameObjectFilter.Creature.manaValueEqualsX()))
        effect = Effects.ReturnToHand(creature)
    }

    activatedAbility {
        cost = Costs.Discard(GameObjectFilter.Any.named("Linessa, Zephyr Mage"))
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            listOf(
                GameObjectFilter.Creature to "creature",
                GameObjectFilter.Artifact to "artifact",
                GameObjectFilter.Enchantment to "enchantment",
                GameObjectFilter.Land to "land",
            ).forEach { (filter, label) ->
                val permanents = gather(CardSource.ControlledPermanents(player.asPlayer, filter))
                val returned = chooseExactly(
                    1,
                    from = permanents,
                    chooser = Chooser.TargetPlayer,
                    prompt = "Return a $label you control to its owner's hand",
                    useTargetingUI = true,
                )
                toHand(returned, player.asPlayer)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/799538af-e497-457b-b096-ee6f342f51b5.jpg?1783943118"
        ruling(
            "2007-05-01",
            "Linessa's grandeur ability targets only a player. That player chooses which permanents to " +
                "return as the ability resolves. The permanents are returned one at a time, in a specific " +
                "sequence. The player can't return an artifact creature and have that count as both the " +
                "artifact and the creature, for example."
        )
    }
}
