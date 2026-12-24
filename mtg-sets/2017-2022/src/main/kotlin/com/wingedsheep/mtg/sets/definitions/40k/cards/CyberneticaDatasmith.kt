package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val CyberneticaDatasmith = card("Cybernetica Datasmith") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Artifact Creature — Human Artificer"
    power = 0
    toughness = 1
    oracleText = "Protection from Robots\n" +
        "Field Reprogramming — {U}, {T}: Target player draws a card. Another target player creates a 4/4 " +
        "colorless Robot artifact creature token with \"This token can't block.\""

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Subtype("Robot")))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val t = target(Targets.Player)
        val other = target(TargetPlayer(restriction = Conditions.Not(Conditions.candidateIs(t.asPlayer))))
        effect = Effects.DrawCards(1, t) then Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Robot"),
            artifactToken = true, controller = other,
            staticAbilities = listOf(CantBlock()),
            imageUri = "https://cards.scryfall.io/normal/front/3/1/319aaaae-1efb-412c-8839-c575a2694485.jpg?1783920655"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Marina Ortega Lorente"
        flavorText = "\"Engaging Protector protocol.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28624370-ba28-4879-bd43-0a00761e780d.jpg?1783920858"
        ruling("2022-10-07", "Both targets must be chosen when putting Cybernetica Datasmith's activated ability on the stack. Notably, this means that if you target yourself to draw a card, you don't get to see what that card is before choosing which player to give a Robot to.")
    }
}
