package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Maelstrom Archangel
 * {W}{U}{B}{R}{G}
 * Creature — Angel
 * 5/5
 *
 * Flying
 * Whenever this creature deals combat damage to a player, you may cast a spell from your hand
 * without paying its mana cost.
 *
 * Combat-damage trigger as Wrexial, the Risen Deep; the free cast is Oracle of Bones' shape — an
 * optional [chooseSpell] over your hand (lands aren't spells, hence [GameObjectFilter.Nonland])
 * feeding [Effects.CastFromCollectionWithoutPayingCost] during resolution.
 *
 * Canonical printing: Conflux #115.
 */
val MaelstromArchangel = card("Maelstrom Archangel") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Angel"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, you may cast a spell from your hand " +
        "without paying its mana cost."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val spellToCast = chooseSpell(
                from = hand,
                filter = GameObjectFilter.Nonland,
                showAllCards = true,
                prompt = "You may cast a spell from your hand without paying its mana cost",
                selectedLabel = "Cast for free"
            )
            run(Effects.CastFromCollectionWithoutPayingCost(spellToCast))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "115"
        artist = "Cyril Van Der Haegen"
        flavorText = "There is no world where angels fear to tread."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a92ecfaa-2d8e-4352-b8ec-287da7ba0b78.jpg?1783942468"
        ruling("2009-02-01", "If you want to cast a card this way, you cast it as part of the resolution of Maelstrom Angel's triggered ability. Timing restrictions based on the card's type (such as creature or sorcery) are ignored. Other casting restrictions are not (such as \"Cast [this card] only before attackers are declared\").")
        ruling("2009-02-01", "If you cast a card this way, you're casting it as a spell. It can be countered.")
        ruling("2009-02-01", "If you cast a card with X in its cost this way, X must be 0.")
        ruling("2009-02-01", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs, such as evoke or the alternative cost provided by the morph ability. However, you can pay optional additional costs, such as conspire, and you must still pay mandatory additional costs, such as the one on Goldmeadow Stalwart.")
    }
}
