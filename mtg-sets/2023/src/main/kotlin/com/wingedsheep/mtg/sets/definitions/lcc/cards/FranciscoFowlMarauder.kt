package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FranciscoFowlMarauder = card("Francisco, Fowl Marauder") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Bird Pirate"
    power = 0
    toughness = 1
    oracleText = "Flying\n" +
        "Francisco can't block.\n" +
        "Whenever one or more Pirates you control deal damage to a player, Francisco explores.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CantBlock()
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Pirate")).dealsDamage(Recipient.AnyPlayer, batch = true)
        effect = Effects.Explore(EffectTarget.Self)
    }

    keywordAbility(KeywordAbility.partner())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Rudy Siswanto"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1ca8ed4-7a98-43c1-ae00-3641ab070825.jpg?1783913921"
        ruling("2023-11-10", "In some unusual cases, noncreature permanents may explore. For example, if the creature card returned by Defossilize is somehow not a creature once it's on the battlefield, it can still explore. You'll take all the same actions, and you may end up putting a +1/+1 counter on the permanent. (Note that some effects target a creature, and those effects would still require a legal target to have it explore.)")
        ruling("2023-11-10", "If no card is revealed, most likely because that player's library is empty, the exploring creature receives a +1/+1 counter.")
        ruling("2023-11-10", "If a resolving spell or ability instructs a specific creature to explore but that creature has left the battlefield, the creature still explores. If you reveal a nonland card this way, you won't put a +1/+1 counter on anything, but you may put the revealed card into your graveyard. Effects that trigger \"whenever a creature explores\" trigger as appropriate.")
        ruling("2023-11-10", "Some spells or abilities might cause a creature to explore multiple times in a row. If you reveal a nonland card when a creature explores and leave it on top of your library, then the creature explores again immediately afterwards, you'll reveal the same card again.")
        ruling("2023-11-10", "Once an ability that causes a creature to explore begins to resolve, no player may take any other actions until it's done. Notably, opponents can't try to remove the exploring creature after you reveal a nonland card but before it receives a counter.")
        ruling("2023-11-10", "If an ability instructs a creature to explore, its controller reveals the top card of their library. If it's a land card, they'll put it into their hand. Otherwise, they'll put a +1/+1 counter on that creature, then choose to either leave that card on top of their library or put it into their graveyard.")
        ruling("2023-11-10", "If one or more Pirates you control deal damage to multiple players at once (for example, in combat, or with an ability such as that of Lightning-Rig Crew), Francisco, Fowl Marauder's ability triggers once for each of those players.")
        ruling("2025-06-06", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2025-06-06", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2025-06-06", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2025-06-06", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2025-06-06", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Bruse Tarl and Ishai are your commanders, your deck may contain cards with red, white, and/or blue in their color identity, but not cards with green or black.")
        ruling("2025-06-06", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2025-06-06", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
    }
}
