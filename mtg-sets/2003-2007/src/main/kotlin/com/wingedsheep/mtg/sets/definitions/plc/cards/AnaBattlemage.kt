package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ana Battlemage
 * {2}{G}
 * Creature — Human Wizard
 * 2/2
 *
 * Kicker {2}{U} and/or {1}{B}
 * When this creature enters, if it was kicked with its {2}{U} kicker, target player discards three cards.
 * When this creature enters, if it was kicked with its {1}{B} kicker, tap target untapped creature and
 * that creature deals damage equal to its power to its controller.
 *
 * - "Kicker {2}{U} and/or {1}{B}" is two kicker abilities (CR 702.33b), declared in printed order, so
 *   each enters trigger's intervening "if" reads its own linked kicker slot.
 * - The tapped creature is the damage source and its power is read on resolution (Backlash's shape);
 *   if it is already tapped by then, the untapped-creature target is illegal and nothing happens.
 */
val AnaBattlemage = card("Ana Battlemage") {
    manaCost = "{2}{G}"
    colorIdentity = "GUB"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Kicker {2}{U} and/or {1}{B} (You may pay an additional {2}{U} and/or {1}{B} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked with its {2}{U} kicker, target player discards three cards.\n" +
        "When this creature enters, if it was kicked with its {1}{B} kicker, tap target untapped creature and that creature deals damage equal to its power to its controller."

    keywordAbility(KeywordAbility.kicker("{2}{U}"))
    keywordAbility(KeywordAbility.kicker("{1}{B}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithFirstKicker
        val player = target(Targets.Player)
        effect = Effects.Discard(3, player)
        description = "When this creature enters, if it was kicked with its {2}{U} kicker, target player discards three cards."
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithSecondKicker
        val creature = target(TargetFilter.UntappedCreature)
        effect = Effects.Tap(creature) then
            Effects.DealDamage(
                DynamicAmounts.powerOf(creature),
                EffectTarget.TargetController,
                damageSource = creature
            )
        description = "When this creature enters, if it was kicked with its {1}{B} kicker, tap target untapped creature and that creature deals damage equal to its power to its controller."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/dafbeae0-17e3-4a29-bd02-9f45b549b990.jpg?1783943142"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2007-02-01", "The second triggered ability targets an untapped creature. If there are no other untapped creatures when Ana Battlemage enters, it must target Ana Battlemage. If the target becomes tapped by the time the ability tries to resolve, the ability won't resolve.")
    }
}
