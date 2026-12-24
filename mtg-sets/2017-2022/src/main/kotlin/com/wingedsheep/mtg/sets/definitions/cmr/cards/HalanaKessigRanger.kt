package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HalanaKessigRanger = card("Halana, Kessig Ranger") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Archer Ranger"
    power = 3
    toughness = 4
    oracleText = "Reach\n" +
        "Whenever another creature you control enters, you may pay {2}. When you do, that creature deals " +
        "damage equal to its power to target creature.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.ReflexiveTrigger(action = Effects.PayMana("{2}")) {
            val creature = target(TargetFilter.Creature)
            effect = Effects.DealDamage(
                DynamicAmounts.triggeringPower(),
                target = creature,
                damageSource = EffectTarget.TriggeringEntity,
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "231"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6bee6eb2-2708-4596-86ad-40eea88dbb6b.jpg?1783928793"
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2020-11-10", "For the creature that entered the battlefield, use its power as Halana's reflexive triggered ability resolves to determine how much damage is dealt. If it's no longer on the battlefield at that time, use its power as it last existed on the battlefield.")
        ruling("2020-11-10", "Halana, Kessig Ranger's triggered ability goes on the stack without a target. While that ability is resolving, you may pay {2}. If you do, a second ability triggers and you pick a target that will be dealt damage. This is different from abilities that say \"If you do . . .\" in that players may cast spells and activate abilities after mana is paid but before damage is dealt.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
    }
}
