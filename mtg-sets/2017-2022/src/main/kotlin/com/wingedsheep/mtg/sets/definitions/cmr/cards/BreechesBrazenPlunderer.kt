package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val BreechesBrazenPlunderer = card("Breeches, Brazen Plunderer") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Goblin Pirate"
    power = 3
    toughness = 3
    oracleText = "Menace\n" +
        "Whenever one or more Pirates you control deal damage to your opponents, exile the top card of " +
        "each of those opponents' libraries. You may play those cards this turn, and you may spend mana as " +
        "though it were mana of any color to cast those spells.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Pirate").youControl()).dealsDamage(Recipient.Opponent, batch = true)
        effect = Effects.Pipeline {
            val hit = Player.InCollection(IterationSpace.TRIGGER_DAMAGED_PLAYERS)
            val top = gather(CardSource.TopOfLibrary(1, player = hit))
            val exiled = moveTracked(top, CardDestination.ToZone(Zone.EXILE))
            run(Effects.GrantMayPlayFromExile(exiled, MayPlayExpiry.EndOfTurn, withAnyManaColor = true))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "165"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83e8fe2e-ec6c-47fc-85c0-6eec185ecdce.jpg?1783928819"
        ruling("2020-11-10", "If you don't play one of the exiled cards, it remains exiled. It won't be available to be played on future turns.")
        ruling("2020-11-10", "You must follow the normal timing permissions and restrictions for each exiled card. If one is a land, you can't play it unless you have land plays available.")
        ruling("2020-11-10", "You'll still pay all costs for a spell cast this way, including additional costs. You may also pay alternative costs if any are available.")
        ruling("2020-11-10", "You'll exile a card from each opponent who was dealt damage, not from all of your opponents.")
        ruling("2020-11-10", "In a multiplayer game, if a player leaves the game, all cards that player owns leave as well. If you leave the game, any spells and/or permanents you control from Breeches's brazen thievery are exiled.")
        ruling("2025-06-06", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2025-06-06", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2025-06-06", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2025-06-06", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2025-06-06", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Bruse Tarl and Ishai are your commanders, your deck may contain cards with red, white, and/or blue in their color identity, but not cards with green or black.")
        ruling("2025-06-06", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2025-06-06", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
    }
}
