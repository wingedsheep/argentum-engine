package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dawn of the Dead — Torment #59
 * {2}{B}{B}{B} · Enchantment
 *
 * At the beginning of your upkeep, you lose 1 life.
 * At the beginning of your upkeep, you may return target creature card from your graveyard to the
 * battlefield. That creature gains haste until end of turn. Exile it at the beginning of the next
 * end step.
 *
 * The haste and the delayed exile sit inside the "you may" and follow only the permanent this
 * ability returned (`moveTracked`): declining leaves the card in the graveyard with nothing
 * scheduled, and a creature that leaves and comes back is a new object the exile no longer finds.
 */
val DawnOfTheDead = card("Dawn of the Dead") {
    manaCost = "{2}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you lose 1 life.\n" +
        "At the beginning of your upkeep, you may return target creature card from your " +
        "graveyard to the battlefield. That creature gains haste until end of turn. Exile it at " +
        "the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.LoseLife(1, EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.May(
            Effects.Pipeline {
                val chosen = gather(CardSource.ChosenTargets)
                val returned = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                ifNotEmpty(returned) {
                    run(Effects.GrantKeyword(Keyword.HASTE, returned.asTarget))
                    run(Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.Move(returned.asTarget, Zone.EXILE)))
                }
            },
            descriptionOverride = "You may return target creature card from your graveyard to the battlefield. " +
                "That creature gains haste until end of turn. Exile it at the beginning of the next end step.",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/baabadd3-3fc1-4c9a-ad3b-c79d60fb3390.jpg?1783945158"
        ruling("2008-08-01", "If the creature leaves the battlefield, but returns to the battlefield before the triggered ability resolves, you won’t exile it. This is because it is treated as a different object than the one to which the ability refers.")
        ruling("2004-10-04", "The creature is only exiled if it is still on the battlefield at the beginning of the end step.")
    }
}
