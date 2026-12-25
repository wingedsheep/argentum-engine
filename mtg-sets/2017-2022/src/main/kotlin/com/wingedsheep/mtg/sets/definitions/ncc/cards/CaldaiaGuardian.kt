package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val CaldaiaGuardian = card("Caldaia Guardian") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Soldier"
    power = 4
    toughness = 3
    oracleText = "Whenever this creature or another creature you control with mana value 4 or greater dies, create " +
        "two 1/1 green and white Citizen creature tokens.\n" +
        "Blitz {2}{G} (If you cast this spell for its blitz cost, it gains haste and \"When this creature " +
        "dies, draw a card.\" Sacrifice it at the beginning of the next end step.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().manaValueAtLeast(4)).dies()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Citizen"),
            colors = setOf(Color.GREEN, Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/f/8/f801903a-5db6-4566-ad33-2c1de8ac4287.jpg?1793363573"
        )
    }

    keywordAbility(KeywordAbility.blitz("{2}{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Aaron J. Riley"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f20015ad-8fda-498f-ac28-1ffb824ab480.jpg?1783923357"
        ruling("2022-04-29", "You don't have to attack with the creature with blitz unless another ability says you do.")
        ruling("2022-04-29", "The triggered ability that lets its controller draw a card triggers when it dies for any reason, not just when you sacrifice it during the end step.")
        ruling("2022-04-29", "If you choose to pay the blitz cost rather than the mana cost, you're still casting the spell. It goes on the stack and can be responded to and countered. You can cast a creature spell for its blitz cost only if you could cast that creature spell. Most of the time, this means during your main phase when the stack is empty.")
        ruling("2022-04-29", "If you pay the blitz cost to cast a creature spell, that permanent will be sacrificed only if it's still on the battlefield when that triggered ability resolves. If it dies or goes to another zone before then, it will stay where it is.")
        ruling("2022-04-29", "If a creature enters the battlefield as a copy of or becomes a copy of a creature whose blitz cost was paid, the copy won't have haste, won't be sacrificed, and its controller won't draw a card when it dies.")
    }
}
