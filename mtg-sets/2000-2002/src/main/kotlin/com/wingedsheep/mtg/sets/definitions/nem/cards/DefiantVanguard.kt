package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Defiant Vanguard — Nemesis #7
 * {2}{W} · Creature — Human Rebel · 2/2
 *
 * When this creature blocks, at end of combat, destroy it and all creatures it blocked this turn.
 * {5}, {T}: Search your library for a Rebel permanent card with mana value 4 or less, put it onto the
 * battlefield, then shuffle.
 *
 * The block trigger schedules one end-of-combat trigger that destroys everything in a single event.
 * The blocked creatures come from the turn's block history ([GameObjectFilter.wasBlockedByThisTurn]),
 * so they are destroyed even if Defiant Vanguard has already died, and creatures it blocked in an
 * earlier combat this turn are included. [GameObjectFilter.sourceItself] only matches the object that
 * blocked: a Defiant Vanguard that left and came back is left alone.
 */
val DefiantVanguard = card("Defiant Vanguard") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel"
    power = 2
    toughness = 2
    oracleText = "When this creature blocks, at end of combat, destroy it and all creatures it blocked this turn.\n" +
        "{5}, {T}: Search your library for a Rebel permanent card with mana value 4 or less, put it onto " +
        "the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.DestroyAll(
                GameObjectFilter.Creature.wasBlockedByThisTurn(EffectTarget.Self) or
                    GameObjectFilter.Permanent.sourceItself()
            ),
        )
        description = "When this creature blocks, at end of combat, destroy it and all creatures it blocked this turn."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Permanent.withSubtype("Rebel").manaValueAtMost(4),
            destination = SearchDestination.BATTLEFIELD,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c0bd267-59ec-41df-b0b7-37f6e6d6b073.jpg?1783945844"
        ruling(
            "2004-10-04",
            "You do not have to find a Rebel card if you do not want to."
        )
    }
}
