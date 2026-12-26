package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LifeDeath = card("Life // Death") {
    colorIdentity = "BG"

    layout = CardLayout.SPLIT

    face("Life") {
        manaCost = "{G}"
        typeLine = "Sorcery"
        oracleText = "All lands you control become 1/1 creatures until end of turn. They're still lands."

        spell {
            effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Land.youControl())) { land ->
                Effects.BecomeCreature(target = land, power = 1, toughness = 1, duration = Duration.EndOfTurn)
            }
        }
    }

    face("Death") {
        manaCost = "{1}{B}"
        typeLine = "Sorcery"
        oracleText = "Return target creature card from your graveyard to the battlefield. You lose life equal to its mana value."

        spell {
            val t = target(TargetFilter.CreatureInYourGraveyard)
            effect = Effects.StoreNumber("manaValue", DynamicAmounts.manaValueOf(t)) then
                Effects.Move(t, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller, fromZone = Zone.GRAVEYARD) then
                Effects.LoseLife(DynamicAmounts.storedNumber("manaValue"), EffectTarget.Controller)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Anthony S. Waters & Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7ab75cdb-93a1-4f78-b404-37566295c321.jpg?1783945328"
        ruling("2022-12-08", "Lands that become creatures retain any other supertypes, card types, subtypes, and abilities they have.")
        ruling("2022-12-08", "A noncreature permanent that becomes a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature. Notably, if you turn a land into a creature on the turn it entered the battlefield, you won't be able to tap it for mana.")
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
    }
}
