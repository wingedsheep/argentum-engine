package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ThunderscapeBattlemage = card("Thunderscape Battlemage") {
    manaCost = "{2}{R}"
    colorIdentity = "BRG"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Kicker {1}{B} and/or {G} (You may pay an additional {1}{B} and/or {G} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked with its {1}{B} kicker, target player discards two " +
        "cards.\n" +
        "When this creature enters, if it was kicked with its {G} kicker, destroy target enchantment."

    keywordAbility(KeywordAbility.kicker("{1}{B}"))
    keywordAbility(KeywordAbility.kicker("{G}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithFirstKicker
        val player = target(Targets.Player)
        effect = Effects.Discard(2, player)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithSecondKicker
        val enchantment = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(enchantment)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "75"
        artist = "Mike Ploog"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d707243e-7f11-44bc-b8b8-af635ab1dc87.jpg?1783945613"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
