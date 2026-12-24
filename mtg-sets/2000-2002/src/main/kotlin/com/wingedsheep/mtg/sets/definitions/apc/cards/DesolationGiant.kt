package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DesolationGiant = card("Desolation Giant") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "WR"
    typeLine = "Creature — Giant"
    power = 3
    toughness = 3
    oracleText = "Kicker {W}{W} (You may pay an additional {W}{W} as you cast this spell.)\n" +
        "When this creature enters, destroy all other creatures you control. If it was kicked, destroy all " +
        "other creatures instead."

    keywordAbility(KeywordAbility.kicker("{W}{W}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.If(
            Conditions.WasKicked,
            Effects.ForEachInGroup(GroupFilter.AllOtherCreatures, Effects.Destroy(EffectTarget.IterationEntity)),
            Effects.ForEachInGroup(GroupFilter.OtherCreaturesYouControl, Effects.Destroy(EffectTarget.IterationEntity))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e7291da-1d14-4763-8691-c67136ab67c7.jpg?1783945346"
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
    }
}
