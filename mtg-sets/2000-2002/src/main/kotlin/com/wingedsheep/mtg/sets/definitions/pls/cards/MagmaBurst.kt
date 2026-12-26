package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.TargetOther

val MagmaBurst = card("Magma Burst") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Kicker—Sacrifice two lands. (You may sacrifice two lands in addition to any other costs as you " +
        "cast this spell.)\n" +
        "Magma Burst deals 3 damage to any target. If this spell was kicked, it deals 3 damage to another " +
        "target."

    keywordAbility(KeywordAbility.kicker(Costs.additional.SacrificePermanent(GameObjectFilter.Land, count = 2)))

    spell {
        val any = target(Targets.Any)
        effect = Effects.DealDamage(3, any)

        val first = kickerTarget(Targets.Any)
        val second = kickerTarget(TargetOther(Targets.Any))
        kickerEffect = Effects.Sentences(
            Effects.DealDamage(3, first),
            Effects.DealDamage(3, second)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9752bc3-0bdf-4657-8750-73c8cbc8e83f.jpg?1783945616"
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2004-10-04", "You choose a second target only if you choose to pay the Kicker cost.")
        ruling("2004-10-04", "The second target must be different from the first one.")
    }
}
