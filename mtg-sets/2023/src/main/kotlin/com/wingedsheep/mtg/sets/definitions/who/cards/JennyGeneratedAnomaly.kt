package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JennyGeneratedAnomaly = card("Jenny, Generated Anomaly") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Time Lord Soldier"
    power = 2
    toughness = 3
    oracleText = "Double strike\n" +
        "Whenever Jenny deals combat damage to a player, it explores. (Reveal the top card of your " +
        "library. Put that card into your hand if it's a land. Otherwise, put a +1/+1 counter on this " +
        "creature, then put the card back or put it into your graveyard.)"

    keywords(Keyword.DOUBLE_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Explore(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Mandy Jurgens"
        flavorText = "\"Time to run again. Love the running.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abedc7b1-b6a4-48ab-a336-c0b8edb426a2.jpg?1783914631"
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "If no card is revealed, most likely because that player's library is empty, the exploring creature receives a +1/+1 counter.")
        ruling("2023-10-13", "Once an ability that causes a creature to explore begins to resolve, no player may take any other actions until it's done. Notably, opponents can't try to remove the exploring creature after you reveal a nonland card but before it receives a counter.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If a resolving spell or ability instructs a specific creature to explore but that creature has left the battlefield, the creature still explores. If you reveal a nonland card this way, you won't put a +1/+1 counter on anything, but you may put the revealed card into your graveyard. Effects that trigger \"whenever a creature you control explores\" trigger if appropriate.")
    }
}
