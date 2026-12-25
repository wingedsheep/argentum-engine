package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val GhostOfRamirezDepietro = card("Ghost of Ramirez DePietro") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spirit Pirate"
    power = 2
    toughness = 3
    oracleText = "Ghost of Ramirez DePietro can't be blocked by creatures with toughness 3 or greater.\n" +
        "Whenever Ghost of Ramirez DePietro deals combat damage to a player, choose up to one target card " +
        "in a graveyard that was discarded or put there from a library this turn. Put that card into its " +
        "owner's hand.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    staticAbility {
        ability = CantBeBlockedBy(blockerFilter = GameObjectFilter.Creature.toughnessAtLeast(3), filter = GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter(
            GameObjectFilter.Any.discardedThisTurn() or
                GameObjectFilter.Any.withStatePredicate(StatePredicate.PutIntoGraveyardFromLibraryThisTurn),
            zone = Zone.GRAVEYARD,
        ), optional = true)
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Grzegorz Rutkowski"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e4a41506-85c6-4362-b983-36df13db09d9.jpg?1783928861"
        ruling("2020-11-10", "The middle ability can't target cards that were discarded on previous turns or put into the graveyard from a library on previous turns.")
        ruling("2020-11-10", "Once a creature with toughness 2 or less has blocked this creature, changing the toughness of the blocking creature won't cause this creature to become unblocked.")
        ruling("2025-06-06", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2025-06-06", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2025-06-06", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Bruse Tarl and Ishai are your commanders, your deck may contain cards with red, white, and/or blue in their color identity, but not cards with green or black.")
        ruling("2025-06-06", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2025-06-06", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2025-06-06", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2025-06-06", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
    }
}
