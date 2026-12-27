package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val BogDown = card("Bog Down") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Kicker—Sacrifice two lands. (You may sacrifice two lands in addition to any other costs as you " +
        "cast this spell.)\n" +
        "Target player discards two cards. If this spell was kicked, that player discards three cards " +
        "instead."

    keywordAbility(KeywordAbility.kicker(Costs.additional.SacrificePermanent(GameObjectFilter.Land, count = 2)))

    spell {
        val player = target(Targets.Player)
        effect = Effects.Discard(2, player)
        kickerEffect = Effects.Discard(3, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "39"
        artist = "Andrew Goldhawk"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/8752a605-38f8-4d75-b122-063a788dff6e.jpg?1783945622"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2004-10-04", "The player discards 2 cards or 3 cards, not 5 cards.")
    }
}
