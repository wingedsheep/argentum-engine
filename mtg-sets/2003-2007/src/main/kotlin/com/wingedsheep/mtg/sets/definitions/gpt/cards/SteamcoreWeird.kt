package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SteamcoreWeird = card("Steamcore Weird") {
    manaCost = "{3}{U}"
    colorIdentity = "UR"
    typeLine = "Creature — Weird"
    power = 1
    toughness = 3
    oracleText = "When this creature enters, if {R} was spent to cast it, it deals 2 damage to any target."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.ManaSpentToCastIncludes(requiredRed = 1)
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(2, recipient)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "35"
        artist = "Justin Norman"
        flavorText = "Like many Izzet creations, weirds are based on wild contradictions yet somehow manage to work."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8b3992f-f874-448f-8aa4-ade71d6b3168.jpg"
    }
}
