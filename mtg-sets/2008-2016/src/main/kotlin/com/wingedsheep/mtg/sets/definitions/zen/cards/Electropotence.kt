package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Electropotence
 * {2}{R}
 * Enchantment
 *
 * Whenever a creature you control enters, you may pay {2}{R}. If you do, that creature deals
 * damage equal to its power to any target.
 *
 * The target is chosen as the trigger goes on the stack; the optional {2}{R} is offered as it
 * resolves (`Effects.MayPay`). The entering creature is the damage source, and its power is read
 * with last-known information if it has left the battlefield.
 */
val Electropotence = card("Electropotence") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control enters, you may pay {2}{R}. If you do, that creature deals damage equal to its power to any target."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        val any = target(Targets.Any)
        effect = Effects.MayPay(
            ManaCost.parse("{2}{R}"),
            Effects.DealDamage(
                amount = DynamicAmounts.triggeringPower(),
                target = any,
                damageSource = EffectTarget.TriggeringEntity
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122"
        artist = "Christopher Moeller"
        flavorText = "Where life and force collide."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/9830b9e9-950c-4763-9396-8194d08bf8df.jpg?1783942145"

        ruling("2009-10-01", "You target a permanent or player when the ability triggers. You decide whether or not to pay {2}{R} as the ability resolves.")
        ruling("2009-10-01", "Once you decide to pay {2}{R}, it's too late for anyone to respond (such as by activating a regeneration ability the targeted creature has).")
        ruling("2009-10-01", "If you pay {2}{R}, the creature that entered deals damage equal to its current power to the targeted permanent or player. If it's no longer on the battlefield, its last known existence on the battlefield is checked to determine its power.")
        ruling("2009-10-01", "Electropotence is the source of the ability, but the creature is the source of the damage. The ability couldn't target a creature with protection from red, for example. It could target a creature with protection from creatures, but all the damage would be prevented. Since damage is dealt by the creature, lifelink, deathtouch, and wither are taken into account, even if the creature has left the battlefield by the time it deals damage.")
    }
}
