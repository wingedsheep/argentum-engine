package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forMirrodin
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.AttackPredicate

val GlimmerLens = card("Glimmer Lens") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "For Mirrodin! (When this Equipment enters, create a 2/2 red Rebel creature token, then attach " +
        "this to it.)\n" +
        "Whenever equipped creature and at least one other creature attack, draw a card.\n" +
        "Equip {1}{W}"

    forMirrodin()

    triggeredAbility {
        trigger = Triggers.attached.attacks(setOf(AttackPredicate.AttackerCountAtLeast(2)))
        effect = Effects.DrawCards(1)
    }

    equipAbility("{1}{W}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Sidharth Chaturvedi"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9262000-e6f3-4da1-ad1c-038f65d3bef6.jpg?1783918163"
        ruling("2023-02-04", "The Rebel enters the battlefield as a 2/2 creature, then the Equipment becomes attached to it. Abilities that trigger when a creature enters the battlefield see that a 2/2 creature entered the battlefield.")
        ruling("2023-02-04", "If the Rebel is destroyed, the Equipment stays on the battlefield. Similarly, you may pay its equip cost to move it from the Rebel token to another creature you control.")
        ruling("2023-02-04", "If the ability causes two Rebel tokens to be created (due to an effect such as that of Mondrak, Glory Dominus), the Equipment becomes attached to only one of them.")
    }
}
