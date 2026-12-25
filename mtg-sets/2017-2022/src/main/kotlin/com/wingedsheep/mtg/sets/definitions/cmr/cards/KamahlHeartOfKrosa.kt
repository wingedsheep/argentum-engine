package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KamahlHeartOfKrosa = card("Kamahl, Heart of Krosa") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Druid"
    power = 5
    toughness = 5
    oracleText = "At the beginning of combat on your turn, creatures you control get +3/+3 and gain trample until " +
        "end of turn.\n" +
        "{1}{G}: Until end of turn, target land you control becomes a 1/1 Elemental creature with " +
        "vigilance, indestructible, and haste. It's still a land.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Patterns.Group.modifyStatsForAll(3, 3, GroupFilter.AllCreaturesYouControl) then
            Patterns.Group.grantKeywordToAll(Keyword.TRAMPLE, GroupFilter.AllCreaturesYouControl)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        val t = target(TargetFilter(GameObjectFilter.Land.youControl()))
        effect = Effects.BecomeCreature(
            target = t, power = 1, toughness = 1,
            creatureTypes = setOf("Elemental"),
            keywords = setOf(Keyword.VIGILANCE, Keyword.INDESTRUCTIBLE, Keyword.HASTE),
            duration = Duration.EndOfTurn,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "237"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c3560ae-b1f6-4269-a9eb-1a45247b6232.jpg?1783928792"
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "A land that becomes a creature because of Kamahl's activated ability will retain any other supertypes, card types, subtypes, and abilities it had.")
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "Only creatures you control at the time Kamahl's triggered ability resolves will get +3/+3 and gain trample. Creatures that come under your control later in the turn and noncreature permanents that become creatures later in the turn won't get the bonuses.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
    }
}
