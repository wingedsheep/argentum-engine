package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Arcanum Wings
 * {1}{U}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature has flying.
 * Aura swap {2}{U} ({2}{U}: Exchange this Aura with an Aura card in your hand.)
 *
 * Aura swap (CR 702.65a) means "[Cost]: You may exchange this permanent with an Aura card in your
 * hand", and if either half of the exchange can't be completed the ability has no effect
 * (CR 702.65b, 701.12a). Composed, Academy Researchers' shape pointed at the enchanted object:
 *
 * - The exchange only runs while this Aura is still on the battlefield and owned by the
 *   activating player (cards can be exchanged between zones only when one player owns them all,
 *   CR 701.12d — CR 702.65b's own example: an Aura you control but don't own does nothing).
 * - The pool is the hand's Aura cards that `couldAttachTo` the permanent this Aura enchants, and
 *   choosing none is the "may". An Aura that can't legally enchant it is never offered.
 * - The chosen Aura enters attached to that permanent first (CR 701.12e — the other card becomes
 *   attached to the object); only if it actually landed does this Aura return to its owner's hand,
 *   so a swap whose incoming half fails leaves this Aura in place.
 */
val ArcanumWings = card("Arcanum Wings") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has flying.\n" +
        "Aura swap {2}{U} ({2}{U}: Exchange this Aura with an Aura card in your hand.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        description = "Aura swap {2}{U}: Exchange this Aura with an Aura card in your hand."
        effect = Effects.If(
            Conditions.All(
                Conditions.SourceInZone(Zone.BATTLEFIELD),
                Conditions.SourceMatches(GameObjectFilter.Any.ownedByYou())
            ),
            Effects.Pipeline {
                val auras = gather(
                    CardSource.FromZone(
                        Zone.HAND,
                        Player.You,
                        GameObjectFilter.Enchantment.withSubtype("Aura")
                            .couldAttachTo(EffectTarget.EnchantedPermanent)
                    )
                )
                val chosen = chooseUpTo(
                    1,
                    from = auras,
                    prompt = "Exchange Arcanum Wings with an Aura card from your hand"
                )
                val swappedIn = moveTracked(
                    chosen,
                    CardDestination.ToZone(Zone.BATTLEFIELD, Player.You),
                    attachTo = EffectTarget.EnchantedPermanent
                )
                ifNotEmpty(swappedIn) {
                    run(Effects.ReturnToHand(EffectTarget.Self))
                }
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Carl Frank"
        flavorText = "Nobles don wings to reach the sky villas of their peers, exchanging them for more " +
            "fashionable attire upon arrival."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47e6e715-abd8-4ff9-a8aa-8f4b929b0283.jpg?1783943118"
        ruling("2007-05-01", "The exchange is simultaneous, and happens on resolution.")
        ruling(
            "2007-05-01",
            "If on resolution, half the exchange can't be completed (such as if the only Aura in your hand " +
                "can't enchant the permanent), nothing happens."
        )
    }
}
