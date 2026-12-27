package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DesolationAngel = card("Desolation Angel") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Angel"
    power = 5
    toughness = 4
    oracleText = "Kicker {W}{W} (You may pay an additional {W}{W} as you cast this spell.)\n" +
        "Flying\n" +
        "When this creature enters, destroy all lands you control. If it was kicked, destroy all lands " +
        "instead."

    keywordAbility(KeywordAbility.kicker("{W}{W}"))
    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val destroy = Effects.Destroy(EffectTarget.IterationEntity)
        effect = Effects.If(
            Conditions.WasKicked,
            Effects.ForEachInGroup(GroupFilter.AllLands, destroy),
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Land.youControl()), destroy)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Brom"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/445127d4-8afb-47cf-b2a1-564540b1fdae.jpg?1783945350"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
