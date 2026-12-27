package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LabyrinthAdversary = card("Labyrinth Adversary") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur"
    power = 4
    toughness = 3
    oracleText = "Trample (This creature can deal excess combat damage to the player it's attacking.)\n" +
        "Whenever you attack, you may pay {1}{R}. When you do, target creature can't block this turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.ReflexiveTrigger(action = Effects.PayMana("{1}{R}")) {
            val creature = target(TargetFilter.Creature)
            effect = Effects.CantBlock(creature)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "290"
        artist = "Narendra Bintara Adi"
        flavorText = "It had claimed many lives in the Labyrinth before it met its end by Kassandra's hand."
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddc770fd-d513-420b-94f8-f2d28d8ed8d1.jpg?1783910893"
        ruling("2024-07-05", "You don’t choose a target for Labyrinth Adversary’s last ability at the time it triggers. Rather, a second “reflexive” ability triggers when you pay {1}{R} this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
    }
}
