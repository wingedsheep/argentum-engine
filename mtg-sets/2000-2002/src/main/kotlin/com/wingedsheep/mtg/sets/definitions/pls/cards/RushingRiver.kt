package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val RushingRiver = card("Rushing River") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Kicker—Sacrifice a land. (You may sacrifice a land in addition to any other costs as you cast " +
        "this spell.)\n" +
        "Return target nonland permanent to its owner's hand. If this spell was kicked, return another " +
        "target nonland permanent to its owner's hand."

    keywordAbility(KeywordAbility.kicker(Costs.additional.SacrificePermanent(GameObjectFilter.Land)))

    spell {
        val permanent = target(TargetFilter.NonlandPermanent)
        effect = Effects.ReturnToHand(permanent)

        val first = kickerTarget(TargetFilter.NonlandPermanent)
        val second = kickerTarget(TargetOther(TargetObject(filter = TargetFilter.NonlandPermanent)))
        kickerEffect = Effects.Sentences(Effects.ReturnToHand(first), Effects.ReturnToHand(second))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52ddf7bf-de9c-4657-8d5b-79869d36fa63.jpg?1783945624"
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2004-10-04", "You can sacrifice a tapped land.")
        ruling("2004-10-04", "You choose a second target only if you choose to pay the Kicker cost.")
    }
}
