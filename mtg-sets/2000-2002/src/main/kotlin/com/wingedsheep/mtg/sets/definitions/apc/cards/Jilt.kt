package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val Jilt = card("Jilt") {
    manaCost = "{1}{U}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Kicker {1}{R} (You may pay an additional {1}{R} as you cast this spell.)\n" +
        "Return target creature to its owner's hand. If this spell was kicked, it deals 2 damage to " +
        "another target creature."

    keywordAbility(KeywordAbility.kicker("{1}{R}"))

    spell {
        effect = Effects.ReturnToHand(target(TargetFilter.Creature))

        val first = kickerTarget(TargetFilter.Creature)
        val second = kickerTarget(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        kickerEffect = Effects.ReturnToHand(first) then Effects.DealDamage(2, second)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "Terese Nielsen"
        flavorText = "\"You're not my Hanna!\"\n—Gerrard, to Yawgmoth"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a010d2b1-960d-4032-a47a-61fe0998bee3.jpg?1783945352"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
