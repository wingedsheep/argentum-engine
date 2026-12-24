package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SidarKondoOfJamuraa = card("Sidar Kondo of Jamuraa") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Knight"
    power = 2
    toughness = 5
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets " +
        "-1/-1 until end of turn.)\n" +
        "Creatures your opponents control without flying or reach can't block creatures with power 2 or " +
        "less.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywords(Keyword.FLANKING)

    staticAbility {
        ability = CantBeBlockedBy(
            blockerFilter = GameObjectFilter.Creature.opponentControls()
                .withoutKeyword(Keyword.FLYING).withoutKeyword(Keyword.REACH),
            filter = GroupFilter(GameObjectFilter.Creature.powerAtMost(2)),
        )
    }

    keywordAbility(KeywordAbility.partner())

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "42"
        artist = "Ryan Alexander Lee"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19d2671c-39bd-4dd7-ac97-9cdf5c2cb149.jpg?1783937082"
        ruling("2020-11-10", "Once an attacking creature has been blocked by a creature without flying or reach, reducing its power to 2 or less won't change or undo that block.")
        ruling("2020-11-10", "Sidar Kondo's blocking restriction applies to creatures your opponents control even when an opponent is being attacked by a player other than you.")
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
    }
}
