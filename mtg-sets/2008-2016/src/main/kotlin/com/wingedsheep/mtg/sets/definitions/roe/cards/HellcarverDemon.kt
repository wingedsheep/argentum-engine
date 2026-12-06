package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Hellcarver Demon
 * {3}{B}{B}{B}
 * Creature — Demon
 * 6/6
 * Flying
 * Whenever this creature deals combat damage to a player, sacrifice all other permanents you
 * control and discard your hand. Exile the top six cards of your library. You may cast any number
 * of spells from among cards exiled this way without paying their mana costs.
 *
 * - "All other permanents you control" is `SacrificeAll(Permanent.youControl(), excludeTriggering)`,
 *   which spares only this Demon itself (lands included in the sacrifice — 2010-06-15 ruling). If
 *   the Demon has already left the battlefield, every permanent you control is sacrificed.
 * - The casts happen during the ability's resolution, in any order the controller picks one at a
 *   time, ignoring card-type timing (2010-06-15 ruling): `CastAnyNumberFromCollectionWithoutPayingCost`
 *   over the nonland cards exiled this way. Lands can't be cast, so they're filtered out and simply
 *   stay exiled, as do any spells the controller declines or can't cast (no legal targets).
 */
val HellcarverDemon = card("Hellcarver Demon") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, sacrifice all other permanents you " +
        "control and discard your hand. Exile the top six cards of your library. You may cast any " +
        "number of spells from among cards exiled this way without paying their mana costs."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.SacrificeAll(GameObjectFilter.Permanent.youControl(), excludeTriggering = true) then
            Patterns.Hand.discardHand() then
            Effects.Pipeline {
                val exiled = gather(CardSource.TopOfLibrary(6, Player.You))
                exile(exiled)
                val spells = filter(exiled, GameObjectFilter.Nonland)
                run(Effects.CastAnyNumberFromCollectionWithoutPayingCost(spells))
            }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "113"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/984a037b-63c0-497d-b3b1-15726ef11a60.jpg?1783941983"
        ruling(
            "2010-06-15",
            "The triggered ability is mandatory. All the permanents you control, including all lands, will be sacrificed."
        )
        ruling(
            "2010-06-15",
            "You cast nonland cards from exile as part of the resolution of Hellcarver Demon's ability. You may " +
                "cast those cards in any order. Timing restrictions based on the card's type (such as creature or " +
                "sorcery) are ignored. Other restrictions are not (such as \"Cast [this card] only before the combat " +
                "damage step\"). You cast all of the cards you like, putting them onto the stack, then Hellcarver " +
                "Demon's ability finishes resolving. The spells you cast this way will then resolve as normal, one " +
                "at a time, in the opposite order that they were put on the stack."
        )
        ruling(
            "2010-06-15",
            "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. On the " +
                "other hand, if the card has optional additional costs (such as kicker or multikicker), you may pay " +
                "those when you cast the card. If the card has mandatory additional costs (such as Momentous Fall " +
                "does), you must pay those when you cast the card."
        )
        ruling(
            "2010-06-15",
            "Any cards you can't cast (because they're lands or they have no legal targets, perhaps) or choose " +
                "not to cast simply remain exiled."
        )
        ruling(
            "2010-06-15",
            "If you control two Hellcarver Demons that deal combat damage to a player at the same time, each " +
                "Demon's ability triggers. When the first one resolves, you'll sacrifice all permanents except that " +
                "Hellcarver Demon (meaning you'll sacrifice the other one). Then you'll exile six cards from your " +
                "library and may cast nonland cards exiled that way. After those spells resolve, the other Demon's " +
                "ability resolves. You'll sacrifice all permanents you now control (including the first Demon and " +
                "any permanents put on the battlefield as a result of the spells you just cast), exile six more " +
                "cards from your library, and cast any number of them."
        )
    }
}
