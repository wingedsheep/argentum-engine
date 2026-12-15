package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Treacherous Urge
 * {4}{B}
 * Instant
 * Target opponent reveals their hand. You may put a creature card from it onto the battlefield under
 * your control. That creature gains haste. Sacrifice it at the beginning of the next end step.
 *
 * Duress's reveal-and-pick over the opponent's hand, feeding Through the Breach's put / haste /
 * delayed-sacrifice tail; the put lands under the caster's control the way Sphinx Ambassador's does.
 * The haste grant is `Duration.Permanent` — the text gives no duration, and the ruling says the
 * creature keeps haste for good. The delayed sacrifice is made by the spell's controller, so a
 * creature someone else controls by then isn't sacrificed (ruling 2007-02-01).
 */
val TreacherousUrge = card("Treacherous Urge") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target opponent reveals their hand. You may put a creature card from it onto the battlefield " +
        "under your control. That creature gains haste. Sacrifice it at the beginning of the next end step."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(opponent))
            val theirHand = gather(CardSource.FromZone(Zone.HAND, opponent.asPlayer))
            val putting = chooseUpTo(
                1,
                from = theirHand,
                chooser = Chooser.Controller,
                filter = GameObjectFilter.Creature,
                prompt = "You may put a creature card from their hand onto the battlefield under your control",
                showAllCards = true
            )
            move(putting, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            ifNotEmpty(putting) {
                run(Effects.GrantKeyword(
                    keyword = Keyword.HASTE,
                    target = putting.asTarget,
                    duration = Duration.Permanent
                ))
                run(Effects.CreateDelayedTrigger(
                    step = Step.END,
                    effect = Effects.SacrificeTarget(putting.asTarget)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22563bcd-1f29-4544-ba43-173ead61e62a.jpg?1783943152"
        ruling("2007-02-01", "If you don’t control the creature when the ability resolves, the creature won’t be sacrificed. It will have haste permanently.")
        ruling("2007-02-01", "If you cast Treacherous Urge during the End step, you won’t sacrifice the creature until the end of the following turn.")
    }
}
