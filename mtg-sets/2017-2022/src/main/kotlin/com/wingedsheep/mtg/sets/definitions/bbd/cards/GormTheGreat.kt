package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.MustBeBlocked

val GormTheGreat = card("Gorm the Great") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Giant Warrior"
    power = 2
    toughness = 7
    oracleText = "Partner with Virtus the Veiled (When this creature enters, target player may put Virtus into their hand from their library, then shuffle.)\n" +
        "Vigilance\n" +
        "Gorm must be blocked if able, and Gorm must be blocked by two or more creatures if able."

    partnerWith("Virtus the Veiled")

    keywords(Keyword.VIGILANCE)

    staticAbility { ability = MustBeBlocked() }
    staticAbility { ability = MustBeBlocked(quota = BlockerQuota.AT_LEAST_TWO) }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Johann Bodin"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41603938-9527-42fc-a870-b662c3871ae3.jpg?1783934878"
        ruling("2018-06-08", "If a creature can't block Gorm for any reason (such as being tapped), then it doesn't block. If there's a cost associated with having it block Gorm, the player isn't forced to pay that cost, so it doesn't have to block in that case either. If this means that no creatures block Gorm, Gorm isn't blocked.")
        ruling("2018-06-08", "To have two commanders, both must have the partner ability (featured in the Magic: The Gathering—Commander™ (2016 Edition) set) or corresponding \"partner with\" abilities as the game begins. A creature with a \"partner with\" ability can't partner with any creature other than its designated partner. Losing a partner ability during the game doesn't cause either to cease to be your commander.")
        ruling("2018-06-08", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.\"")
        ruling("2018-06-08", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander. For more information on the Commander variant, please visit Wizards.com/Commander.")
        ruling("2018-06-08", "Both commanders start in the command zone, and the remaining 98 cards of your deck are shuffled to become your library.")
        ruling("2018-06-08", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Khorvath and Sylvia are your commanders, your deck may contain cards with red and/or white in their color identity, but not blue, black, or green.")
        ruling("2018-06-08", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from one of them, not from both of them combined. Command Beacon's effect puts one into your hand from the command zone, not both.")
        ruling("2018-06-08", "The triggered ability of the \"partner with\" keyword still triggers in a Commander game. If your other commander has somehow ended up in your library, you can find it. You can also target another player who might have that card in their library.")
        ruling("2018-06-08", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2018-06-08", "If only one creature can block Gorm the Great, that creature does so.")
    }
}
