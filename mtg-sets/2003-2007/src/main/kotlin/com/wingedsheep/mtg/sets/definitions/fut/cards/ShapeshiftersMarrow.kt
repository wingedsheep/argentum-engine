package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CopySourceRead
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Shapeshifter's Marrow — Future Sight #58
 * {2}{U}{U} · Enchantment
 *
 * At the beginning of each opponent's upkeep, that player reveals the top card of their library.
 * If it's a creature card, the player puts the card into their graveyard and this enchantment
 * becomes a copy of that card. (If it does, it loses this ability.)
 *
 * The Gate to the Aether reveal shape, with Lazav's "copy of that card" at the end: the revealed
 * card is copied where it now lies in the graveyard (`CopySourceRead.CARD`). A noncreature card is
 * left untouched on top of the library. The copy is permanent and replaces the Marrow's card
 * wholesale, so the triggered ability is gone afterwards — the reminder text's "it loses this
 * ability" — and the Marrow is no longer an enchantment.
 */
val ShapeshiftersMarrow = card("Shapeshifter's Marrow") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each opponent's upkeep, that player reveals the top card of " +
        "their library. If it's a creature card, the player puts the card into their graveyard and " +
        "this enchantment becomes a copy of that card. (If it does, it loses this ability.)"

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.TriggeringPlayer))
            reveal(top)
            val creature = filter(top, GameObjectFilter.Creature)
            ifNotEmpty(creature) {
                toGraveyard(creature, Player.TriggeringPlayer)
                run(
                    Effects.EachPermanentBecomesCopyOfTarget(
                        target = creature.asTarget,
                        affected = EffectTarget.Self,
                        sourceRead = CopySourceRead.CARD,
                        duration = Duration.Permanent,
                    )
                )
            }
        }
        description = "At the beginning of each opponent's upkeep, that player reveals the top card " +
            "of their library. If it's a creature card, the player puts the card into their " +
            "graveyard and this enchantment becomes a copy of that card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48cb3fa8-555f-4df6-994e-cf01896f7470.jpg?1783943116"
        ruling(
            "2007-05-01",
            "If the revealed card isn't a creature card, it stays on top of that player's library. " +
                "Shapeshifter's Marrow remains an enchantment."
        )
        ruling(
            "2007-05-01",
            "If the revealed card is a creature card, Shapeshifter's Marrow becomes a copy of that " +
                "card permanently. It's no longer an enchantment."
        )
        ruling(
            "2007-05-01",
            "In a Two-Headed Giant game, this ability triggers separately for each player at the " +
                "start of the opposing team's turn. If the first ability to resolve reveals a " +
                "creature card, Shapeshifter's Marrow becomes a creature. If the second ability to " +
                "resolve also reveals a creature card, the ex-Shapeshifter's Marrow then becomes a " +
                "copy of that creature."
        )
    }
}
