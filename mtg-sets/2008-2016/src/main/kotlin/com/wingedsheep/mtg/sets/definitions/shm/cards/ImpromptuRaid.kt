package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Impromptu Raid — Shadowmoor #209
 * {3}{R/G} · Enchantment
 *
 * {2}{R/G}: Reveal the top card of your library. If it isn't a creature card, put it into your
 * graveyard. Otherwise, put that card onto the battlefield. That creature gains haste. Sacrifice it
 * at the beginning of the next end step.
 *
 * Coiling Oracle's reveal-and-split shape, with Kami of Industry's haste + delayed sacrifice on the
 * creature half. Current Oracle text grants haste with no duration (it keeps haste as long as it's
 * on the battlefield — ruling 2008-05-01). The delayed sacrifice is made by the ability's
 * controller, so a creature someone else has gained control of by then stays (ruling 2008-05-01).
 */
val ImpromptuRaid = card("Impromptu Raid") {
    manaCost = "{3}{R/G}"
    colorIdentity = "RG"
    typeLine = "Enchantment"
    oracleText = "{2}{R/G}: Reveal the top card of your library. If it isn't a creature card, put it into " +
        "your graveyard. Otherwise, put that card onto the battlefield. That creature gains haste. " +
        "Sacrifice it at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Mana("{2}{R/G}")
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            reveal(top, fromZone = Zone.LIBRARY)
            val (creatures, others) = filterSplit(top, GameObjectFilter.Creature)
            toGraveyard(others)
            move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD))
            ifNotEmpty(creatures) {
                run(
                    Effects.GrantKeyword(
                        keyword = Keyword.HASTE,
                        target = creatures.asTarget,
                        duration = Duration.Permanent
                    ) then
                        Effects.CreateDelayedTrigger(
                            step = Step.END,
                            effect = Effects.SacrificeTarget(creatures.asTarget)
                        )
                )
            }
        }
        description = "Reveal the top card of your library. If it isn't a creature card, put it into your " +
            "graveyard. Otherwise, put that card onto the battlefield. That creature gains haste. " +
            "Sacrifice it at the beginning of the next end step."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "209"
        artist = "Randy Gallegos"
        flavorText = "For the Scuzzback gang, it's always \"raid o'clock.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2171e1c-fd36-43a6-ade3-c3aba8915139.jpg?1783942721"
        ruling("2008-05-01", "If you put a creature onto the battlefield and a different player takes control of it before the end of the turn, you can't sacrifice it at end of turn. It will remain on the battlefield. It will have haste as long as it's on the battlefield.")
        ruling("2008-05-01", "If the ability is activated after the current turn's End step has begun, the creature won't be sacrificed until the next turn's End step.")
    }
}
