package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ReyhanLastOfTheAbzan = card("Reyhan, Last of the Abzan") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 0
    toughness = 0
    oracleText = "Reyhan enters with three +1/+1 counters on it.\n" +
        "Whenever a creature you control dies or is put into the command zone, if it had one or more +1/+1 " +
        "counters on it, you may put that many +1/+1 counters on target creature.\n" +
        "Partner (You can have two commanders if both have partner.)"

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, selfOnly = true))

    triggeredAbility {
        val creature = Triggers.a(GameObjectFilter.Creature.youControl())
        trigger = Triggers.or(creature.dies(), creature.leaves(to = Zone.COMMAND))
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.lastKnownPlusOneCounters(), ComparisonOperator.GT, 0)
        val recipient = target(TargetFilter.Creature)
        optional = true
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.lastKnownPlusOneCounters(), recipient)
    }

    keywordAbility(KeywordAbility.partner())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/564e116b-4ef0-40a7-bd05-59a667373e43.jpg?1783937083"
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2020-11-10", "If enough -1/-1 counters are put on a creature at the same time to make its toughness 0 or less, the number of +1/+1 counters on it before it got any -1/-1 counters will be used to determine how many counters you put on target creature. For example, if there are three +1/+1 counters on Reyhan and it gets six -1/-1 counters, the target creature gets three +1/+1 counters.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
    }
}
