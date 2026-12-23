package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RavosSoultender = card("Ravos, Soultender") {
    manaCost = "{3}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Other creatures you control get +1/+1.\n" +
        "At the beginning of your upkeep, you may return target creature card from your graveyard to your " +
        "hand.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifyStats(powerBonus = 1, toughnessBonus = 1, filter = GroupFilter.OtherCreaturesYouControl)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        optional = true
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Move(t, Zone.HAND)
    }

    keywordAbility(KeywordAbility.partner())

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "39"
        artist = "Zezhou Chen"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2725635-8f90-4d17-9568-51218ba663c1.jpg?1783937083"
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to creatures you control may become lethal if Ravos leaves the battlefield during that turn.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
    }
}
