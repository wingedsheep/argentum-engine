package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val KolothTribbleHunter = card("Koloth, Tribble Hunter") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Klingon Warrior Officer"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your end step, each player creates two 1/1 white Tribble creature tokens with " +
        "\"This token can't block.\"\n" +
        "All Tribbles get +1/+0 and are goaded. (They attack each combat if able and attack a player other " +
        "than you if able.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ForEachPlayer(Player.Each, Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Tribble"),
            colors = setOf(Color.WHITE),
            staticAbilities = listOf(CantBlock()),
            imageUri = "https://cards.scryfall.io/normal/front/8/1/81d2498f-ee5e-4d8d-80f8-eb71c3755faa.jpg?1793363514"
        ))
    }

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter(GameObjectFilter.Creature.withSubtype("Tribble")))
    }

    staticAbility {
        ability = Goaded(GroupFilter(GameObjectFilter.Creature.withSubtype("Tribble")))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Eric Wilkerson"
        flavorText = "\"A sharp knife is nothing without a sharp eye.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33bfbd68-fc0f-41ce-b033-975fe9ba960a.jpg?1792507974"
        ruling("2026-10-07", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
        ruling("2026-10-07", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2026-10-07", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2026-10-07", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent protects, or the player that goaded it.")
        ruling("2026-10-07", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
    }
}
