package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Postmortem Lunge
 * {X}{B/P}
 * Sorcery
 * ({B/P} can be paid with either {B} or 2 life.)
 * Return target creature card with mana value X from your graveyard to the battlefield. It gains
 * haste. Exile it at the beginning of the next end step.
 *
 * "It gains haste" has no duration, and both the haste and the delayed exile follow only the
 * permanent this spell returned (`moveTracked`), not the card through a later zone change.
 */
val PostmortemLunge = card("Postmortem Lunge") {
    manaCost = "{X}{B/P}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "({B/P} can be paid with either {B} or 2 life.)\n" +
        "Return target creature card with mana value X from your graveyard to the battlefield. " +
        "It gains haste. Exile it at the beginning of the next end step."

    spell {
        target(
            TargetFilter(GameObjectFilter.Creature.ownedByYou().manaValueEqualsX(), zone = Zone.GRAVEYARD)
        )
        effect = Effects.Pipeline(
            descriptionOverride = "Return target creature card with mana value X from your graveyard to the " +
                "battlefield. It gains haste. Exile it at the beginning of the next end step."
        ) {
            val chosen = gather(CardSource.ChosenTargets)
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            ifNotEmpty(returned) {
                run(Effects.GrantKeyword(Keyword.HASTE, returned.asTarget, Duration.Permanent))
                run(Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.Move(returned.asTarget, Zone.EXILE)))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5f8b46e-1ad3-4c6e-aa63-376f2d222d46.jpg?1783941311"
        ruling(
            "2011-06-01",
            "If the creature card has {X} in its mana cost, that X is 0. Remember that the value of X chosen for " +
                "Postmortem Lunge is independent of the value of X on other cards."
        )
        ruling(
            "2011-06-01",
            "If the creature is no longer on the battlefield at the beginning of the next end step, it won't be exiled."
        )
    }
}
